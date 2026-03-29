import { Component, OnInit } from '@angular/core';
import {
  POINTS_RENCONTRE_CANADA,
  PointRencontre,
} from '../../data/points-rencontre.data';
import {
  FormBuilder,
  FormGroup,
  Validators,
  ReactiveFormsModule,
} from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';

import { AnnonceService } from '../../services/annonce.service';
import { LocalisationService } from '../../services/localisation.service';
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

  suggestionsDepart: PointRencontre[] = [];
  suggestionsArrivee: PointRencontre[] = [];

  departSelectionne = false;
  arriveeSelectionnee = false;
  formulaireSoumis = false;

  dateMinimum!: string;

  constructor(
    private readonly fb: FormBuilder,
    private readonly annonceService: AnnonceService,
    private readonly localisationService: LocalisationService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
  ) {}

  formaterPointRencontre(point: PointRencontre): string {
    return `${point.lieu},${point.ville}`;
  }
  ngOnInit(): void {
    this.dateMinimum = this.obtenirDateAujourdhui();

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

        this.departSelectionne = true;
        this.arriveeSelectionnee = true;
      },
      error: (err) => {
        console.error('Erreur chargement annonce', err);
      },
    });
  }

  rechercherLieuDepart(): void {
    const texte = (this.annonceForm.get('lieuDepart')?.value || '')
      .trim()
      .toLowerCase();

    this.departSelectionne = false;
    this.annonceForm.get('lieuDepart')?.setErrors(null);

    if (texte.length < 2) {
      this.suggestionsDepart = [];
      return;
    }

    this.suggestionsDepart = POINTS_RENCONTRE_CANADA.filter((point) => {
      const recherche = ` ${point.lieu},${point.ville}`.toLowerCase();

      const estGatineau = texte.includes('gatineau');
      const estOttawa = texte.includes('ottawa');

      if (estGatineau) {
        return (
          point.ville.toLowerCase() === 'gatineau' ||
          point.ville.toLowerCase() === 'ottawa'
        );
      }

      if (estOttawa) {
        return (
          point.ville.toLowerCase() === 'ottawa' ||
          point.ville.toLowerCase() === 'gatineau'
        );
      }

      return recherche.includes(texte);
    }).slice(0, 8);
  }

  rechercherLieuArrivee(): void {
    const texte = (this.annonceForm.get('lieuArrivee')?.value || '')
      .trim()
      .toLowerCase();

    this.arriveeSelectionnee = false;
    this.annonceForm.get('lieuArrivee')?.setErrors(null);

    if (texte.length < 2) {
      this.suggestionsArrivee = [];
      return;
    }

    this.suggestionsArrivee = POINTS_RENCONTRE_CANADA.filter((point) => {
      const recherche = `${point.lieu},${point.ville}`.toLowerCase();

      const estGatineau = texte.includes('gatineau');
      const estOttawa = texte.includes('ottawa');

      if (estGatineau) {
        return (
          point.ville.toLowerCase() === 'gatineau' ||
          point.ville.toLowerCase() === 'ottawa'
        );
      }

      if (estOttawa) {
        return (
          point.ville.toLowerCase() === 'ottawa' ||
          point.ville.toLowerCase() === 'gatineau'
        );
      }

      return recherche.includes(texte);
    }).slice(0, 8);
  }
  selectionnerLieuDepart(): void {
    const valeur = this.annonceForm.get('lieuDepart')?.value?.trim();
    const point = this.suggestionsDepart.find(
      (p) => this.formaterPointRencontre(p) === valeur,
    );
    if (point) {
      this.choisirLieuDepart(point);
    }
  }

  selectionnerLieuArrivee(): void {
    const valeur = this.annonceForm.get('lieuArrivee')?.value?.trim();
    const point = this.suggestionsArrivee.find(
      (p) => this.formaterPointRencontre(p) === valeur,
    );
    if (point) {
      this.choisirLieuArrivee(point);
    }
  }

  choisirLieuDepart(point: PointRencontre): void {
    this.annonceForm.patchValue({
      lieuDepart: this.formaterPointRencontre(point),
    });

    this.departSelectionne = true;
    this.suggestionsDepart = [];
  }

  choisirLieuArrivee(point: PointRencontre): void {
    this.annonceForm.patchValue({
      lieuArrivee: this.formaterPointRencontre(point),
    });

    this.arriveeSelectionnee = true;
    this.suggestionsArrivee = [];
  }

  modifierAnnonce(): void {
    this.formulaireSoumis = true;

    const lieuDepartControl = this.annonceForm.get('lieuDepart');
    const lieuArriveeControl = this.annonceForm.get('lieuArrivee');
    const dateDepartControl = this.annonceForm.get('dateDepart');
    const heureDepartControl = this.annonceForm.get('heureDepart');
    const prixParPlaceControl = this.annonceForm.get('prixParPlace');

    const lieuDepartValeur = lieuDepartControl?.value?.trim() ?? '';
    const lieuArriveeValeur = lieuArriveeControl?.value?.trim() ?? '';
    const dateDepartValeur = dateDepartControl?.value ?? '';
    const heureDepartValeur = heureDepartControl?.value ?? '';

    let formulaireInvalide = false;

    lieuDepartControl?.setErrors(null);
    lieuArriveeControl?.setErrors(null);
    dateDepartControl?.setErrors(null);
    heureDepartControl?.setErrors(null);
    prixParPlaceControl?.setErrors(null);

    if (lieuDepartValeur === '') {
      lieuDepartControl?.setErrors({ required: true });
      formulaireInvalide = true;
    }

    if (lieuArriveeValeur === '') {
      lieuArriveeControl?.setErrors({ required: true });
      formulaireInvalide = true;
    }

    if (!dateDepartValeur) {
      dateDepartControl?.setErrors({ required: true });
      formulaireInvalide = true;
    }

    if (!heureDepartValeur) {
      heureDepartControl?.setErrors({ required: true });
      formulaireInvalide = true;
    }

    if (
      prixParPlaceControl?.value === null ||
      prixParPlaceControl?.value === undefined ||
      prixParPlaceControl?.value === ''
    ) {
      prixParPlaceControl?.setErrors({ required: true });
      formulaireInvalide = true;
    }

    if (lieuDepartValeur !== '' && !this.departSelectionne) {
      lieuDepartControl?.setErrors({
        ...lieuDepartControl.errors,
        selectionInvalide: true,
      });
      formulaireInvalide = true;
    }

    if (lieuArriveeValeur !== '' && !this.arriveeSelectionnee) {
      lieuArriveeControl?.setErrors({
        ...lieuArriveeControl.errors,
        selectionInvalide: true,
      });
      formulaireInvalide = true;
    }

    if (
      lieuDepartValeur !== '' &&
      lieuArriveeValeur !== '' &&
      lieuDepartValeur.toLowerCase() === lieuArriveeValeur.toLowerCase()
    ) {
      lieuArriveeControl?.setErrors({
        ...lieuArriveeControl.errors,
        lieuxIdentiques: true,
      });
      formulaireInvalide = true;
    }

    if (formulaireInvalide) {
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
        this.router.navigate(['annonces']);
      },
      error: (err) => {
        console.error('Erreur modification :', err);
        alert(
          err?.error?.message ||
            err?.error ||
            err?.message ||
            'Impossible de modifier l’annonce',
        );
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

  extraireNomLieu(lieu: any): string {
    const nom = lieu?.properties?.name ?? '';
    const ville = lieu?.properties?.city ?? '';
    const province = lieu?.properties?.state ?? '';

    if (ville && province && ville !== nom) {
      return `${ville}, ${province}`;
    }

    if (nom && province) {
      return `${nom}, ${province}`;
    }

    return nom || ville || '';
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

  private obtenirDateAujourdhui(): string {
    const maintenant = new Date();
    const annee = maintenant.getFullYear();
    const mois = String(maintenant.getMonth() + 1).padStart(2, '0');
    const jour = String(maintenant.getDate()).padStart(2, '0');

    return `${annee}-${mois}-${jour}`;
  }
}
