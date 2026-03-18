import { Routes } from '@angular/router';
import { PageHistoriqueComponent } from './trajet/composants-intelligents/page-historique-component/page-historique-component';
import { AnnonceComponent } from './annonce/annonce-component/annonce-component';
import { ReservationComponent } from './reservation/reservation-component/reservation-component';
import { PageAnnonceComponent } from './annonce/composants-intelligents/page-annonce-component/page-annonce-component';
import { ReservationConfirmation } from './reservation/reservation-confirmation/reservation-confirmation';
import { PageConfirmation } from './reservation/page-confirmation/page-confirmation';
import { AnnonceRechercheComponent } from './annonce/annonce-recherche/annonce-recherche-component';
import { CreerCompteComponent } from './authentification/composants-intelligents/creer-compte-component/creer-compte-component';
import { AnnonceModificationComponent } from './annonce/composants-presentation/annonce-modification-component/annonce-modification-component';
import { AuthentificationPageComponent } from './authentification/composants-intelligents/authentification-page-component/authentification-page-component';
import { GererAnnonceComponent } from './annonce/composants-presentation/gerer-annonce-component/gerer-annonce-component';

export const routes: Routes = [
  { path: '', component: AnnonceRechercheComponent },
  { path: 'annonces', component: AnnonceComponent },
  { path: 'reservations', component: ReservationComponent },
  { path: 'annoncer', component: PageAnnonceComponent },
  { path: 'rechercher', component: AnnonceRechercheComponent },
  { path: 'modifier-annonce/:id', component: AnnonceModificationComponent },
  { path: 'reservation-confirmation/:id', component: ReservationConfirmation },
  { path: 'reservation-confirmation-reussie', component: PageConfirmation },
  { path: 'historique', component: PageHistoriqueComponent },
  { path: 'inscription', component: CreerCompteComponent },
  { path: 'connexion', component: AuthentificationPageComponent },
  {
    path: 'gerer-annonce/:id',
    component: GererAnnonceComponent,
    data: { renderMode: 'client' },
  },
  { path: '**', redirectTo: '' },
];
