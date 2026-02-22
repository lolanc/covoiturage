import { Routes } from '@angular/router';
import { AnnonceComponent } from './annonce/annonce-component/annonce-component';

export const routes: Routes = [
  { path: '', component: AnnonceComponent },
  { path: 'annonces', component: AnnonceComponent },
  { path: '**', redirectTo: '' },
];
