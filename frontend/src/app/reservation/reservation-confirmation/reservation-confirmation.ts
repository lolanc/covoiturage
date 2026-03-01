import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-reservation-confirmation',
  imports: [CommonModule, FormsModule],
  templateUrl: './reservation-confirmation.html',
  styleUrl: './reservation-confirmation.css',
})
export class ReservationConfirmation {
  nombreDePassager: any;
  prixParPlace: any;
  annonceSelectionnee : any;

  constructor(private readonly router: Router) {
    
      const navigation = this.router.getCurrentNavigation();
      this.annonceSelectionnee = navigation?.extras.state?.['data'];
    }

    ngOnInit() {

      if (!this.annonceSelectionnee) {
        //temporaire --> nécessite la page recherche trajet
        this.annonceSelectionnee = {
          conducteur: { nom: 'Dubois', prenom: 'Marie' },
          prixParPlace: 25,
          lieuDepart: 'Montréal, Berri-UQAM',
          lieuArrivee: 'Québec, Université de Laval'
        };
      }
    }
    confirmer(){
      this.router.navigate(['/reservation-confirmation-reussie']);
    }

    get totalCAD(): number {
      return this.nombreDePassager * (this.annonceSelectionnee?.prixParPlace || 0);
    }

}




