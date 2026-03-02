import { CommonModule } from '@angular/common';
import { Component, inject, OnInit} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router , ActivatedRoute , RouterLink } from '@angular/router';
import { AnnonceService } from '../../annonce/annonce.service';
import { HeaderComponent } from '../../header-component/header-component';
import { FooterComponent } from '../../footer-component/footer-component';
import { ReservationService } from '../service/reservation-service';

@Component({
  selector: 'app-reservation-confirmation',
  imports: [CommonModule, FormsModule, HeaderComponent, FooterComponent, RouterLink],
  providers: [ReservationService],
  templateUrl: './reservation-confirmation.html',
  styleUrl: './reservation-confirmation.css',
})
export class ReservationConfirmation implements OnInit {
  nombreDePassager: any;
  prixParPlace: any;
  annonce: any;
  utilisateur: any;
  private reservationService = inject(ReservationService);
 
  constructor(private readonly router: Router
      , private route: ActivatedRoute
      , private annonceService: AnnonceService) {}

    ngOnInit() {
      //--Code pour tester les données utilisateur --à implémenter au sprint 2 --
      this.utilisateur = {
        id: 1, 
        nom: 'Test', 
        prenom: 'Passager',
        email: 'test@example.com',
        telephone: '514-000-0000'
      };
      const id = this.route.snapshot.paramMap.get('id');
      this.nombreDePassager = 1;
      if (id) {
        this.annonceService.getById(+id).subscribe(data => {
          this.annonce = data;
        });
      }
    }

  
    confirmer(){

      if (!this.nombreDePassager || this.nombreDePassager < 1) {
        alert('Veuillez sélectionner au moins un passager.');
        return;
      }
      const request = {
      idAnnonce : this.annonce.id,
      utilisateurId: this.utilisateur?.id, 
      nombrePlaces: Number(this.nombreDePassager)
      
      };
    
      this.reservationService.creerReservation(this.annonce.id, request).subscribe({
        next: (response) => {
          console.log('Réservation réussie!', response);
          this.router.navigate(['/reservation-confirmation-reussie'], {
            state: {
              utilisateur : this.utilisateur,
              conducteur : this.annonce?.conducteur
            }
          
          });
        },
        error: (err) => {
          console.error('Erreur lors de la réservation', err);
          alert('Une erreur est survenue. Veuillez réessayer.');
        }
      });
    }


    get totalCAD(): number {
      return this.nombreDePassager * (this.annonce?.prixParPlace || 0);
    }

}




