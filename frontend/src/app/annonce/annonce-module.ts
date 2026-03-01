import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AnnonceComponent } from './annonce-recherche/annonce-recherche-component';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    AnnonceComponent
  ]
})
export class AnnonceModule {}