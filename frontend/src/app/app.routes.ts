import { Routes } from '@angular/router';
import { AnnonceComponent } from './annonce/annonce-component/annonce-component';
import { ReservationComponent } from './reservation/reservation-component/reservation-component';

export const routes: Routes = [
  { path: '', component: AnnonceComponent },
  { path: 'annonces', component: AnnonceComponent },
  { path: 'reservations', component: ReservationComponent },
  { path: '**', redirectTo: '' },
];