import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AnnonceRechercheComponent } from './annonce-recherche/annonce-recherche-component';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    AnnonceRechercheComponent
  ]
})
export class AnnonceModule {}