import { Routes } from '@angular/router';
import { AnnonceComponent } from './annonce/annonce-component/annonce-component';
import { ReservationComponent } from './reservation/reservation-component/reservation-component';
import { ReservationConfirmation } from './reservation/reservation-confirmation/reservation-confirmation';
import { PageConfirmation } from './reservation/page-confirmation/page-confirmation';


export const routes: Routes = [
  { path: '', component: AnnonceComponent },
  { path: 'annonces', component: AnnonceComponent },
  { path: 'reservations', component: ReservationComponent },
  { path: 'reservation-confirmation', component: ReservationConfirmation},
  { path: 'reservation-confirmation-reussie', component: PageConfirmation},
  { path: '**', redirectTo: '' }
  
];

