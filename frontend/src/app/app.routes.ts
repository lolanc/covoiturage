import { Routes } from '@angular/router';
import { PageHistoriqueComponent } from './trajet/composants-intelligents/page-historique-component/page-historique-component';
import { AnnonceComponent } from './annonce/annonce-component/annonce-component';
import { ReservationComponent } from './reservation/reservation-component/reservation-component';
import { PageAnnonceComponent } from './annonce/page-annonce-component/page-annonce-component';
import { ReservationConfirmation } from './reservation/reservation-confirmation/reservation-confirmation';
import { PageConfirmation } from './reservation/page-confirmation/page-confirmation';
import { AnnonceRechercheComponent } from './annonce/annonce-recherche/annonce-recherche-component';

export const routes: Routes = [
  { path: '', component: AnnonceComponent },
  { path: 'reservations', component: ReservationComponent },
  { path: 'annoncer', component: PageAnnonceComponent },
  { path: 'rechercher', component: AnnonceRechercheComponent },
  { path: 'reservation-confirmation/:id', component: ReservationConfirmation },
  { path: 'reservation-confirmation-reussie', component: PageConfirmation },
  { path: 'historique', component: PageHistoriqueComponent },
  { path: '**', redirectTo: '' },
];
