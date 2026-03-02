import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AnnonceService } from '../annonce.service';
import { HeaderComponent } from "../../header-component/header-component";
import { AnnonceCarteComponent } from '../annonce-carte-component/annonce-carte-component';

@Component({
  selector: 'app-annonce-recherche',
  standalone: true,
  imports: [CommonModule, FormsModule, HeaderComponent, AnnonceCarteComponent],
  templateUrl: './annonce-recherche-component.html',
  styleUrls: ['./annonce-recherche-component.css']
})
export class AnnonceRechercheComponent {

  villes = ['Montréal', 'Québec', 'Laval', 'Longueuil', 'Sherbrooke'];

  depart = '';
  arrivee = '';
  date = '';

  trajets: any[] = [];
  annonces: any[] = []; 
  rechercheEffectuee = false;

  constructor(private annonceService: AnnonceService) {}

  ngOnInit(): void {
    this.chargerAnnonces();
  }
  chargerAnnonces() {
    this.annonceService.getAll().subscribe(data => {
    this.annonces = data;
  });
}
  rechercher(): void {
  
     this.rechercheEffectuee = true;

     this.annonceService
    .rechercher(this.depart, this.arrivee, this.date)
    .subscribe({
      next: (data) => {
        this.trajets = data;
      },
      error: (err) => console.error('Erreur de recherche', err)
    });

  }
  reinitialiser() {
    this.rechercheEffectuee = false;
    this.depart = '';
    this.arrivee = '';
    this.date = '';
  }

}