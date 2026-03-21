import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject, of } from 'rxjs';
import {
  debounceTime,
  distinctUntilChanged,
  switchMap,
  map,
} from 'rxjs/operators';

import { AnnonceService } from '../annonce.service';
import { HeaderComponent } from '../../header-component/header-component';
import { AnnonceCarteComponent } from '../composants-presentation/annonce-carte-component/annonce-carte-component';
import { Router } from '@angular/router';
import { ReservationService } from '../../reservation/service/reservation-service';
import { LocalisationService } from '../../services/localisation';
import { AuthentificationService, Utilisateur } from '../../authentification/services/authentification.service';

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

  private readonly recherche$ = new Subject<{
    type: string;
    requete: string;
  }>();

  suggestions: any = { type: '', donnees: [] };

  constructor(
    private readonly annonceService: AnnonceService,
    private readonly router: Router,
    private readonly reservationService: ReservationService,
    private readonly localisationService: LocalisationService,
    private readonly authentificationService: AuthentificationService
  ) {}

  ngOnInit(): void {
    this.chargerAnnonces();
    //Chargement de l'utilisateur
      this.authentificationService.getUserDetails().subscribe({
      next: (user) => this.utilisateurConnecte = user,
      error: () => this.utilisateurConnecte = null
    });

    this.recherche$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(
          (a, b) => a.requete === b.requete && a.type === b.type,
        ),
        switchMap((req) => {
          if (!req.requete || req.requete.length < 3) {
            return of({ type: req.type, donnees: [] });
          }
          return this.localisationService
            .chercherLieux(req.requete)
            .pipe(map((res) => ({ type: req.type, donnees: res })));
        }),
      )
      .subscribe((res) => {
        this.suggestions = res;
      });
  }

  chargerAnnonces(): void {
    this.annonceService.getAll().subscribe((data) => {
      this.annonces = data;
    });
  }

  onSaisieVille(type: string, value: string): void {
    if (type === 'depart') {
      this.villeDepart = '';
      this.departSelectionne = false;
    } else {
      this.villeArrivee = '';
      this.arriveeSelectionnee = false;
    }
    this.recherche$.next({ type, requete: value });
  }

  selectionner(type: string, valeur: string, ville: string): void {
    if (type === 'depart') {
      this.depart = valeur;
      this.villeDepart = ville;
      this.departSelectionne = true;
    } else {
      this.arrivee = valeur;
      this.villeArrivee = ville;
      this.arriveeSelectionnee = true;
    }
    this.suggestions.donnees = [];
  }

  rechercher(): void {
    if (!this.depart.trim() || !this.arrivee.trim() || !this.date) {
      alert('Tous les champs sont obligatoires');
      return;
    }

    if (!this.departSelectionne) {
      alert('Séléctionner une bonne adresse de départ');
      return;
    }

    if (!this.arriveeSelectionnee) {
      alert("Séléctionner une bonne adresse d'arrivée");
      return;
    }

    this.rechercheEffectuee = true;
    this.loading = true;
    this.trajets = [];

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
}
