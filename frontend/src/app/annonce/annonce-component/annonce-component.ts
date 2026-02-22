import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';

type AnnonceUI = {
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: Date;
  nombrePlacesRestantes: number;
  nombrePlacesTotal: number;
  prixParPlace: number;
  description?: string;
  statut: 'Disponible' | 'Complet' | 'Annulé';
};

@Component({
  selector: 'app-annonce',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './annonce-component.html',
  styleUrls: ['./annonce-component.css'],
})
export class AnnonceComponent {
  annonces: AnnonceUI[] = [
    {
      lieuDepart: 'Montréal',
      lieuArrivee: 'Québec',
      dateHeureDepart: new Date('2026-03-01T08:00:00'),
      nombrePlacesRestantes: 3,
      nombrePlacesTotal: 4,
      prixParPlace: 25,
      statut: 'Disponible',
    },
    {
      lieuDepart: 'Laval',
      lieuArrivee: 'Trois-Rivières',
      dateHeureDepart: new Date('2026-03-02T10:00:00'),
      nombrePlacesRestantes: 2,
      nombrePlacesTotal: 3,
      prixParPlace: 25,
      statut: 'Disponible',
      description: 'Depart devant le metro. Bagages legers seulement.',
    },
  ];
  openedDesc = new Set<number>();

  toggleDesc(i: number) {
    if (this.openedDesc.has(i)) {
      this.openedDesc.delete(i);
    } else {
      this.openedDesc.add(i);
    }
  }

  isDescOpen(i: number) {
    return this.openedDesc.has(i);
  }
}
