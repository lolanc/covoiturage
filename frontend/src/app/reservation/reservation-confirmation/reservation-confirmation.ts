import { CommonModule } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { AnnonceService } from '../../annonce/services/annonce.service';
import { HeaderComponent } from '../../header-component/header-component';
import { FooterComponent } from '../../footer-component/footer-component';
import { ReservationService } from '../service/reservation-service';
import {
  AuthentificationService,
  Utilisateur,
} from '../../authentification/services/authentification.service';
import { Annonce } from '../../annonce/models/annonce.model';

interface AnnonceConducteur {
  id: number;
  prenom: string;
  nom: string;
  note?: number | null;
  avis?: number;
}

interface AnnonceDetails extends Annonce {
  id: number;
  nombrePlacesRestantes: number;
  conducteur?: AnnonceConducteur;
}

@Component({
  selector: 'app-reservation-confirmation',
  imports: [
    CommonModule,
    FormsModule,
    HeaderComponent,
    FooterComponent,
    RouterLink,
  ],
  providers: [ReservationService],
  templateUrl: './reservation-confirmation.html',
  styleUrl: './reservation-confirmation.css',
})
export class ReservationConfirmation implements OnInit {
  nombreDePassager: number = 1;
  annonce: AnnonceDetails | null = null;
  utilisateur: Utilisateur | null = null;
  estProprietaire: boolean = false;
  private readonly reservationService = inject(ReservationService);

  constructor(
    private readonly router: Router,
    private readonly route: ActivatedRoute,
    private readonly annonceService: AnnonceService,
    private readonly authentificationService: AuthentificationService,
  ) {}

  ngOnInit(): void {
    this.authentificationService.getUserDetails().subscribe({
      next: (user) => {
        this.utilisateur = user;
        this.verifierProprietaire();
      },
      error: () => {
        alert('Utilisateur non authentifié');
        this.router.navigate(['/connexion']);
      },
    });

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.annonceService.getById(+id).subscribe((data) => {
        this.annonce = data as AnnonceDetails;
        this.verifierProprietaire();
      });
    }
  }

  private verifierProprietaire(): void {
    if (this.utilisateur && this.annonce) {
      this.estProprietaire =
        this.utilisateur.id === this.annonce.conducteur?.id;
    }
  }

  confirmer(): void {
    if (this.estProprietaire) {
      alert('Erreur: vous ne pouvez réserver votre propre trajet');
      return;
    }
    if (!this.nombreDePassager || this.nombreDePassager < 1) {
      alert('Veuillez sélectionner au moins un passager.');
      return;
    }
    if (!this.utilisateur || !this.annonce) {
      this.router.navigate(['/connexion']);
      return;
    }

    const request = {
      idAnnonce: this.annonce.id,
      utilisateurId: this.utilisateur.id,
      nombrePlaces: Number(this.nombreDePassager),
    };

    this.reservationService
      .creerReservation(this.annonce.id, request)
      .subscribe({
        next: () => {
          this.router.navigate(['/reservation-confirmation-reussie'], {
            state: {
              utilisateur: this.utilisateur,
              conducteur: this.annonce?.conducteur,
            },
          });
        },
        error: () => {
          alert('Une erreur est survenue. Veuillez réessayer.');
        },
      });
  }
}
