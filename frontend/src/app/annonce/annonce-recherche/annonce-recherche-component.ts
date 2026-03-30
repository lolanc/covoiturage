import { Component, inject, OnInit, PLATFORM_ID } from '@angular/core';
import { CommonModule, isPlatformBrowser } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject, of } from 'rxjs';
import {
  debounceTime,
  distinctUntilChanged,
  switchMap,
  map,
  catchError,
} from 'rxjs/operators';

import { AnnonceService } from '../services/annonce.service';
import { HeaderComponent } from '../../header-component/header-component';
import { AnnonceCarteComponent } from '../composants-presentation/annonce-carte-component/annonce-carte-component';
import { Router } from '@angular/router';
import { ReservationService } from '../../reservation/service/reservation-service';
import { LocalisationService } from '../services/localisation.service';
import {
  AuthentificationService,
  Utilisateur,
} from '../../authentification/services/authentification.service';

@Component({
  selector: 'app-annonce-recherche',
  standalone: true,
  imports: [CommonModule, FormsModule, HeaderComponent, AnnonceCarteComponent],
  templateUrl: './annonce-recherche-component.html',
  styleUrls: ['./annonce-recherche-component.css'],
})
export class AnnonceRechercheComponent implements OnInit {
  depart: string = '';
  arrivee: string = '';
  date: string = '';

  villeDepart: string = '';
  villeArrivee: string = '';

  departSelectionne = false;
  arriveeSelectionnee = false;

  trajets: any[] = [];
  annonces: any[] = [];

  rechercheEffectuee = false;
  loading = false;

  utilisateurConnecte: Utilisateur | null = null;
  afficherPopupProprietaire: boolean = false;
  get estVisiteur(): boolean {
    if (!isPlatformBrowser(this.platformId)) return false;
    return !this.authentificationService.estConnecte();
  }

  private readonly recherche$ = new Subject<{
    type: string;
    requete: string;
  }>();

  suggestions: any = { type: '', donnees: [] };

  private readonly platformId = inject(PLATFORM_ID);

  constructor(
    private readonly annonceService: AnnonceService,
    private readonly router: Router,
    private readonly reservationService: ReservationService,
    private readonly localisationService: LocalisationService,
    private readonly authentificationService: AuthentificationService,
  ) {}

  ngOnInit(): void {
    this.chargerAnnonces();
    //Chargement de l'utilisateur
    this.authentificationService.getUserDetails().subscribe({
      next: (user) => (this.utilisateurConnecte = user),
      error: () => (this.utilisateurConnecte = null),
    });

    this.recherche$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(
          (ancienne, nouvelle) =>
            ancienne.requete === nouvelle.requete &&
            ancienne.type === nouvelle.type,
        ),
        switchMap((recherche) => {
          if (!recherche.requete || recherche.requete.length < 3) {
            return of({ type: recherche.type, donnees: [] });
          }
          return this.localisationService
            .rechercherLieu(recherche.requete)
            .pipe(
              map((resultat: any) =>
                this.construireSuggestions(resultat, recherche.type),
              ),
              catchError(() => of({ type: recherche.type, donnees: [] })),
            );
        }),
      )
      .subscribe((res) => {
        this.suggestions = res;
      });
  }

  onSaisieVille(type: string, requete: string): void {
    this.recherche$.next({ type, requete });
  }

  private extraireNomVille(props: any): string {
    return (
      props?.name ||
      props?.city ||
      props?.town ||
      props?.village ||
      props?.municipality ||
      props?.locality ||
      ''
    ).trim();
  }

  selectionnerSuggestion(suggestion: any, type: string): void {
    if (type === 'depart') {
      this.depart = suggestion.nomVille;
      this.villeDepart = suggestion.nomVille;
      this.departSelectionne = true;
    } else {
      this.arrivee = suggestion.nomVille;
      this.villeArrivee = suggestion.nomVille;
      this.arriveeSelectionnee = true;
    }
    this.suggestions.donnees = [];
  }

  private construireSuggestions(resultat: any, type: string) {
    const typesVilleAcceptes = new Set([
      'city',
      'town',
      'village',
      'municipality',
      'locality',
    ]);

    const features: any[] = Array.isArray(resultat?.features)
      ? resultat.features
      : [];

    const suggestions = features
      .filter((f: any) => {
        const p = f.properties || {};
        const estCanada =
          p.country_code?.toLowerCase() === 'ca' ||
          p.country?.toLowerCase() === 'canada';
        if (!estCanada) return false;

        if (p.street || p.housenumber || p.address) return false;

        return (
          typesVilleAcceptes.has(p.type) || typesVilleAcceptes.has(p.osm_value)
        );
      })
      .map((f: any) => {
        const p = f.properties || {};
        const ville = this.extraireNomVille(p);
        const province = (p.state || p.province || '').trim();

        return {
          ...f,
          affichage: province ? `${ville}, ${province}` : ville,
          nomVille: ville,
        };
      });

    return { type, donnees: suggestions };
  }

  rechercher(): void {
    if (!this.depart.trim() || !this.arrivee.trim() || !this.date) {
      alert('Tous les champs sont obligatoires');
      return;
    }

    if (!this.departSelectionne || !this.arriveeSelectionnee) {
      this.departSelectionne = true;
      this.arriveeSelectionnee = true;
    }

    this.rechercheEffectuee = true;
    this.loading = true;

    const departEnvoye = this.villeDepart || this.depart.trim();
    const arriveeEnvoyee = this.villeArrivee || this.arrivee.trim();

    this.annonceService
      .rechercher(departEnvoye, arriveeEnvoyee, this.date)
      .subscribe({
        next: (data) => {
          this.trajets = data;
          this.loading = false;
        },
        error: (err) => {
          console.error('Erreur de recherche', err);
          this.loading = false;
        },
      });
  }

  reinitialiser(): void {
    this.rechercheEffectuee = false;
    this.depart = '';
    this.arrivee = '';
    this.date = '';
    this.villeDepart = '';
    this.villeArrivee = '';
    this.departSelectionne = false;
    this.arriveeSelectionnee = false;
    this.trajets = [];
  }

  dropdownVisible: string = '';

  showDropdown(type: string): void {
    this.dropdownVisible = type;
    const valeur = type === 'depart' ? this.depart : this.arrivee;
    if (valeur.length >= 3) {
      this.onSaisieVille(type, valeur);
    }
  }

  hideDropdown(): void {
    setTimeout(() => {
      this.dropdownVisible = '';
    }, 200);
  }

  reserver(annonce: any): void {
    if (this.utilisateurConnecte?.id === annonce.conducteur?.id) {
      this.afficherPopupProprietaire = true;
      return;
    }
    this.router.navigate(['/reservation-confirmation', annonce.id]);
  }
  fermerPopup(): void {
    this.afficherPopupProprietaire = false;
  }

  chargerAnnonces(): void {
    this.annonceService.getAll().subscribe((data) => {
      this.annonces = data;
    });
  }
}
