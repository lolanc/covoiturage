import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AnnonceService } from '../annonce.service';
import { HeaderComponent } from '../../header-component/header-component';
import { AnnonceCarteComponent } from '../composants-presentation/annonce-carte-component/annonce-carte-component';
import { Router, RouterLink } from '@angular/router';
import { ReservationService } from '../../reservation/service/reservation-service';
import { AuthentificationService } from '../../authentification/services/authentification.service';

@Component({
  selector: 'app-annonce-recherche',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    HeaderComponent,
    AnnonceCarteComponent,
    RouterLink,
  ],
  templateUrl: './annonce-recherche-component.html',
  styleUrls: ['./annonce-recherche-component.css'],
})
export class AnnonceRechercheComponent implements OnInit {
  villes = ['Montréal', 'Québec', 'Laval', 'Longueuil', 'Sherbrooke'];

  depart = '';
  arrivee = '';
  date = '';

  trajets: any[] = [];
  annonces: any[] = [];
  rechercheEffectuee = false;

  afficherLoginPopup: boolean = false;

  constructor(
    private readonly annonceService: AnnonceService,
    private readonly router: Router,
    private readonly reservationService: ReservationService,
    private readonly authentificationService: AuthentificationService,
  ) {}

  reserver(idAnnonce: number) {
    if (this.authentificationService.estConnecte()) {
      this.router.navigate(['/reservation-confirmation', idAnnonce]);
    } else {
      this.afficherLoginPopup = true;
    }
  }
  ngOnInit(): void {
    this.chargerAnnonces();
  }
  chargerAnnonces() {
    this.annonceService.getAll().subscribe((data) => {
      this.annonces = data;
    });
  }
  rechercher(): void {
    this.rechercheEffectuee = true;

    this.annonceService
      .rechercher(this.depart, this.arrivee, this.date)
      .subscribe({
        next: (data) => {
          this.trajets = data;
        },
        error: (err) => console.error('Erreur de recherche', err),
      });
  }
  reinitialiser() {
    this.rechercheEffectuee = false;
    this.depart = '';
    this.arrivee = '';
    this.date = '';
  }

  goToLogin() {
    this.afficherLoginPopup = false;
    this.router.navigate(['/connexion']);
  }
}
