import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';

import { AnnonceService } from '../../services/annonce.service';
import { Annonce } from '../../models/annonce.model';

@Component({
  selector: 'app-gerer-annonce-component',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './gerer-annonce-component.html',
  styleUrls: ['./gerer-annonce-component.css'],
})
export class GererAnnonceComponent implements OnInit {
  annonce!: Annonce;
  idAnnonce!: number;

  peutModifier = false;
  peutSupprimer = false;
  chargement = true;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly annonceService: AnnonceService,
  ) {}

  ngOnInit(): void {
    this.idAnnonce = Number(this.route.snapshot.paramMap.get('id'));
    this.chargerAnnonce();
  }

  chargerAnnonce(): void {
    this.annonceService.getById(this.idAnnonce).subscribe({
      next: (annonce: Annonce) => {
        this.annonce = annonce;
        this.calculerAutorisations();
        this.chargement = false;
      },
      error: (err) => {
        console.error('Erreur chargement annonce :', err);
        this.chargement = false;
      },
    });
  }

  calculerAutorisations(): void {
    const maintenant = new Date();
    const dateDepart = new Date(this.annonce.dateHeureDepart);

    const differenceMillisecondes = dateDepart.getTime() - maintenant.getTime();

    const differenceHeures = differenceMillisecondes / (1000 * 60 * 60);

    this.peutModifier = differenceHeures >= 72;
    this.peutSupprimer = differenceHeures >= 2;
  }

  allerModifierAnnonce(): void {
    if (!this.peutModifier) {
      return;
    }

    this.router.navigate(['/modifier-annonce', this.idAnnonce]);
  }

  supprimerAnnonce(): void {
    if (!this.peutSupprimer) {
      return;
    }

    const confirmation = confirm(
      'Voulez-vous vraiment supprimer cette annonce ?',
    );

    if (!confirmation) {
      return;
    }

    this.annonceService.supprimerAnnonce(this.idAnnonce).subscribe({
      next: () => {
        alert('Annonce supprimée avec succès');
        this.router.navigate(['/annonces']);
      },
      error: (err) => {
        console.error('Erreur suppression :', err);
        alert(
          err?.error?.message ||
            err?.error ||
            err?.message ||
            'Impossible de supprimer l’annonce',
        );
      },
    });
  }

  retour(): void {
    this.router.navigate(['annonces']);
  }

  formatDateHeure(dateHeure: string): string {
    const date = new Date(dateHeure);

    return date.toLocaleString('fr-CA', {
      day: '2-digit',
      month: 'long',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  }
}
