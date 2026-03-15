import { Routes } from '@angular/router';
import { AnnonceComponent } from './annonce/annonce-component/annonce-component';
import { ReservationComponent } from './reservation/reservation-component/reservation-component';
import { PageAnnonceComponent } from './annonce/composants-intelligents/page-annonce-component/page-annonce-component';
import { ReservationConfirmation } from './reservation/reservation-confirmation/reservation-confirmation';
import { PageConfirmation } from './reservation/page-confirmation/page-confirmation';
import { AnnonceRechercheComponent } from './annonce/annonce-recherche/annonce-recherche-component';
import { CreerCompteComponent } from './authentification/composants-intelligents/creer-compte-component/creer-compte-component';

export const routes: Routes = [
  { path: '', component: AnnonceComponent },
  { path: 'reservations', component: ReservationComponent },
  { path: 'annoncer', component: PageAnnonceComponent },
  { path: 'rechercher', component: AnnonceRechercheComponent },
  { path: 'reservation-confirmation/:id', component: ReservationConfirmation },
  { path: 'reservation-confirmation-reussie', component: PageConfirmation },
  { path: 'inscription', component: CreerCompteComponent },
  { path: '**', redirectTo: '' },
];
