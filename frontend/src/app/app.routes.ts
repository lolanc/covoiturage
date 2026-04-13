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
import { authentificationGuard } from './guards/authentification-guard';
import { inviteGuard } from './guards/invite-guard';
import { ProfilPageComponent } from './utilisateur/composants-intelligents/profil-page-component/profil-page-component';
import { MdpOubliePageComponent } from './authentification/composants-intelligents/mdp-oublie-page-component/mdp-oublie-page-component';
import { ReinitialisationMdpPageComponent } from './authentification/composants-intelligents/reinitialisation-mdp-page-component/reinitialisation-mdp-page-component';
import { NotificationPageComponent } from './notification/composants-intelligents/notification-page-component/notification-page-component';
import { MessagePageComponent } from './messagerie/composants-intelligents/message-page-component/message-page-component';
import { LienInvalideComponent } from './authentification/composants-presentation/lien-invalide-component/lien-invalide-component';
import { provenanceGuard } from './guards/provenance-guard';
import { reinitialisationGuard } from './guards/reinitialisation-guard';

import { PolitiqueConfidentialite } from './politiques/composants-presentation/politique-confidentialite/politique-confidentialite';



export const routes: Routes = [
  { path: '', component: AnnonceRechercheComponent },
  { path: 'rechercher', component: AnnonceRechercheComponent },

  {
    path: 'inscription',
    component: CreerCompteComponent,
    canActivate: [inviteGuard],
  },
  {
    path: 'connexion',
    component: AuthentificationPageComponent,
    canActivate: [inviteGuard],
  },

  {
    path: 'mot-de-passe-oublie',
    component: MdpOubliePageComponent,
    canActivate: [inviteGuard],
  },
  {
    path: 'reinitialiser-mot-de-passe',
    component: ReinitialisationMdpPageComponent,
    canActivate: [inviteGuard, reinitialisationGuard],
  },
  {
    path: 'lien-invalide',
    component: LienInvalideComponent,
    canActivate: [inviteGuard, provenanceGuard],
  },
  {
    path: 'annonces',
    component: AnnonceComponent,
    canActivate: [authentificationGuard],
  },
  {
    path: 'reservations',
    component: ReservationComponent,
    canActivate: [authentificationGuard],
  },
  {
    path: 'notifications',
    component: NotificationPageComponent,
    canActivate: [authentificationGuard],
  },
  {
    path: 'annoncer',
    component: PageAnnonceComponent,
    canActivate: [authentificationGuard],
  },
  {
    path: 'modifier-annonce/:id',
    component: AnnonceModificationComponent,
    canActivate: [authentificationGuard],
  },
  {
    path: 'reservation-confirmation/:id',
    component: ReservationConfirmation,
    canActivate: [authentificationGuard],
  },
  {
    path: 'reservation-confirmation-reussie',
    component: PageConfirmation,
    canActivate: [authentificationGuard],
  },
  {
    path: 'historique',
    component: PageHistoriqueComponent,
    canActivate: [authentificationGuard],
  },

  {
    path: 'gerer-annonce/:id',
    component: GererAnnonceComponent,
    data: { renderMode: 'client' },
    canActivate: [authentificationGuard],
  },
  {
    path: 'mon-profil',
    component: ProfilPageComponent,
    canActivate: [authentificationGuard],
  },
  {
    path: 'messagerie/reservation/:reservationId',
    component: MessagePageComponent,
    canActivate: [authentificationGuard],
  },

  { path: 'politique-confidentialite', 
    component: PolitiqueConfidentialite },

  {
    path: 'conducteur/messages',
    loadComponent: () =>
      import('./pages/conducteur-messages/conducteur-messages')

        .then(m => m.ConducteurMessagesComponent),
    canActivate: [authentificationGuard],    

  },
  { path: '**', redirectTo: '' },
];
