import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AnnonceService } from '../annonce.service';
import { HeaderComponent } from "../../header-component/header-component";

@Component({
  selector: 'app-annonce-recherche',
  standalone: true,
  imports: [CommonModule, FormsModule, HeaderComponent],
  templateUrl: './annonce-recherche-component.html',
  styleUrls: ['./annonce-recherche-component.css']
})
export class AnnonceRechercheComponent {

  villes = ['Montréal', 'Québec', 'Laval', 'Longueuil', 'Sherbrooke'];

  depart = '';
  arrivee = '';
  date = '';

  trajets: any[] = [];

  constructor(private annonceService: AnnonceService) {}

  rechercher(): void {
    this.annonceService
      .rechercher(this.depart, this.arrivee, this.date)
      .subscribe({
        next: (data) => this.trajets = data,
        error: (err) => console.error('Erreur de recherche', err)
      });
  }
}