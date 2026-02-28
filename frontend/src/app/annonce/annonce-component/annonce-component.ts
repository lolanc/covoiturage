import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AnnonceService } from '../services/annonce.service';
import { Annonce } from '../annonce-module';

type AnnonceUI = {
  id: number;
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: Date;
  nombrePlacesRestantes: number;
  nombrePlacesTotal: number;
  prixParPlace: number;
  description?: string;
  statut: 'Disponible' | 'Complet';
};

@Component({
  selector: 'app-annonce',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './annonce-component.html',
  styleUrls: ['./annonce-component.css'],
})
export class AnnonceComponent implements OnInit {
  annonces: AnnonceUI[] = [];
  openedDesc = new Set<number>();

  loading = false;
  errorMessage: string | null = null;

  conducteurId = 1;

  constructor(private readonly annonceService: AnnonceService) {}

  ngOnInit(): void {
    this.chargerAnnonces();
  }

  chargerAnnonces(): void {
    this.loading = true;
    this.errorMessage = null;

    this.annonceService.getAnnoncesDuConducteur(this.conducteurId).subscribe({
      next: (data: Annonce[]) => {
        this.annonces = data.map((a) => ({
          id: a.id,
          lieuDepart: a.lieuDepart,
          lieuArrivee: a.lieuArrivee,
          dateHeureDepart: new Date(a.dateHeureDepart),
          nombrePlacesRestantes: a.nombrePlacesRestantes,
          nombrePlacesTotal: a.nombrePlacesTotal,
          prixParPlace: a.prixParPlace,
          description: a.description,
          statut: a.nombrePlacesRestantes === 0 ? 'Complet' : 'Disponible',
        }));
        this.loading = false;
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'Impossible de charger les annonces.';
        this.loading = false;
      },
    });
  }

  toggleDesc(index: number) {
    if (this.openedDesc.has(index)) {
      this.openedDesc.delete(index);
    } else {
      this.openedDesc.add(index);
    }
  }

  isDescOpen(index: number): boolean {
    return this.openedDesc.has(index);
  }
}
