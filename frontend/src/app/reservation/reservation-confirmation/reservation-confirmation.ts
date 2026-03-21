import { CommonModule } from '@angular/common';
import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute, RouterLink } from '@angular/router';
import { AnnonceService } from '../../annonce/annonce.service';
import { HeaderComponent } from '../../header-component/header-component';
import { FooterComponent } from '../../footer-component/footer-component';
import { ReservationService } from '../service/reservation-service';
import { AuthentificationService, Utilisateur } from '../../authentification/services/authentification.service';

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
  prixParPlace: any;
  annonce: any;
  utilisateur:  Utilisateur | null = null;
  estProprietaire: boolean = false;
  private reservationService = inject(ReservationService);

  constructor(
    private readonly router: Router,
    private route: ActivatedRoute,
    private annonceService: AnnonceService,
    private authentificationService: AuthentificationService
  ) {}

  ngOnInit() {

    this.authentificationService.getUserDetails().subscribe({
      next: (user) => {
        this.utilisateur = user;
      },
      error: () => {
        alert('Utilisateur non authentifié');
        this.router.navigate(['/connexion']);
      }
    });
    //Chargement de l'annonce

    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.annonceService.getById(+id).subscribe((data) => {
        this.annonce = data;
      });
    }
  }
  private verifierProprietaire(): void {
    if (this.utilisateur && this.annonce) {
      if (this.utilisateur.id === this.annonce.conducteur?.id) {
        this.estProprietaire = true;
      }
    }
  }

  confirmer() {
    if (this.estProprietaire) {
      alert("Erreur: vous ne pouvez réserver votre propre trajet")
      return;
    }
    if (!this.nombreDePassager || this.nombreDePassager < 1) {
      alert('Veuillez sélectionner au moins un passager.');
      return;
    }

    if (!this.utilisateur) {                       
      this.router.navigate(['/connexion']);
      return;
    }
    const request = {
      idAnnonce: this.annonce.id,
      utilisateurId: this.utilisateur?.id,
      nombrePlaces: Number(this.nombreDePassager),
    };

    this.reservationService
      .creerReservation(this.annonce.id, request)
      .subscribe({
        next: (response) => {
          console.log('Réservation réussie!', response);
          this.router.navigate(['/reservation-confirmation-reussie'], {
            state: {
              utilisateur: this.utilisateur,
              conducteur: this.annonce?.conducteur,
            },
          });
        },
        error: (err) => {
          console.error('Erreur lors de la réservation', err);
          alert('Une erreur est survenue. Veuillez réessayer.');
        },
      });
  }

  get totalCAD(): number {
    return this.nombreDePassager * (this.annonce?.prixParPlace || 0);
  }
}
