import { Component, OnInit } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  Validators,
  ReactiveFormsModule,
} from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';

import { AnnonceService } from '../../services/annonce.service';
import { Annonce } from '../../models/annonce.model';

@Component({
  selector: 'app-annonce-modification-component',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './annonce-modification-component.html',
  styleUrls: ['./annonce-modification-component.css'],
})
export class AnnonceModificationComponent implements OnInit {
  annonceForm!: FormGroup;
  idAnnonce!: number;

  constructor(
    private readonly fb: FormBuilder,
    private readonly annonceService: AnnonceService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    this.annonceForm = this.fb.group({
      lieuDepart: ['', Validators.required],
      lieuArrivee: ['', Validators.required],
      dateDepart: ['', Validators.required],
      heureDepart: ['', Validators.required],
      nombrePlacesTotal: [1, [Validators.required, Validators.min(1)]],
      prixParPlace: [0, [Validators.required, Validators.min(0)]],
      description: [''],
    });

    this.idAnnonce = Number(this.route.snapshot.paramMap.get('id'));
    this.chargerAnnonce();
  }

  chargerAnnonce(): void {
    this.annonceService.getById(this.idAnnonce).subscribe({
      next: (annonce: Annonce) => {
        const dateHeure = new Date(annonce.dateHeureDepart);

        const dateDepart = this.formatDate(dateHeure);
        const heureDepart = this.formatHeure(dateHeure);

        this.annonceForm.patchValue({
          lieuDepart: annonce.lieuDepart,
          lieuArrivee: annonce.lieuArrivee,
          dateDepart,
          heureDepart,
          nombrePlacesTotal: annonce.nombrePlacesTotal,
          prixParPlace: annonce.prixParPlace,
          description: annonce.description ?? '',
        });
      },
      error: (err) => {
        console.error('Erreur chargement annonce', err);
      },
    });
  }

  modifierAnnonce(): void {
    if (this.annonceForm.invalid) {
      this.annonceForm.markAllAsTouched();
      return;
    }

    const valeurFormulaire = this.annonceForm.value;

    const annonce: Annonce = {
      lieuDepart: valeurFormulaire.lieuDepart,
      lieuArrivee: valeurFormulaire.lieuArrivee,
      dateHeureDepart: this.construireDateHeureDepart(
        valeurFormulaire.dateDepart,
        valeurFormulaire.heureDepart,
      ),
      nombrePlacesTotal: valeurFormulaire.nombrePlacesTotal,
      prixParPlace: valeurFormulaire.prixParPlace,
      description: valeurFormulaire.description,
    };

    this.annonceService.modifierAnnonce(this.idAnnonce, annonce).subscribe({
      next: () => {
        alert('Annonce modifiée avec succès');
        this.router.navigate(['/']);
      },
      error: (err) => {
        console.error(err);
        alert('Impossible de modifier l’annonce (moins de 72h avant départ)');
      },
    });
  }

  annuler(): void {
    this.router.navigate(['/']);
  }

  incrementerPlaces(): void {
    const valeurActuelle =
      this.annonceForm.get('nombrePlacesTotal')?.value ?? 1;
    this.annonceForm.patchValue({
      nombrePlacesTotal: valeurActuelle + 1,
    });
  }

  decrementerPlaces(): void {
    const valeurActuelle =
      this.annonceForm.get('nombrePlacesTotal')?.value ?? 1;

    if (valeurActuelle > 1) {
      this.annonceForm.patchValue({
        nombrePlacesTotal: valeurActuelle - 1,
      });
    }
  }

  private construireDateHeureDepart(date: string, heure: string): string {
    return `${date}T${heure}:00`;
  }

  private formatDate(date: Date): string {
    const annee = date.getFullYear();
    const mois = String(date.getMonth() + 1).padStart(2, '0');
    const jour = String(date.getDate()).padStart(2, '0');

    return `${annee}-${mois}-${jour}`;
  }

  private formatHeure(date: Date): string {
    const heures = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');

    return `${heures}:${minutes}`;
  }
  supprimerAnnonce(): void {
    if (!confirm('Voulez-vous vraiment supprimer cette annonce ?')) {
      return;
    }

    this.annonceService.supprimerAnnonce(this.idAnnonce).subscribe({
      next: () => {
        alert('Annonce supprimée avec succès');
        this.router.navigate(['/mes-annonces']);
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
}
