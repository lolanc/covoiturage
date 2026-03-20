import { Component, ViewChild, OnInit } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { AnnonceService } from '../../services/annonce.service';
import { AnnonceFormulaireComponent } from '../../composants-presentation/annonce-formulaire-component/annonce-formulaire-component';
import { FooterComponent } from '../../../footer-component/footer-component';
import { HeaderComponent } from '../../../header-component/header-component';
import { Router } from '@angular/router';
import { Subject, of } from 'rxjs';
import {
  debounceTime,
  distinctUntilChanged,
  switchMap,
  map,
} from 'rxjs/operators';
import { LocalisationService } from '../../services/localisation.service';
import { Annonce } from '../../models/annonce.model';

@Component({
  selector: 'app-page-annonce',
  standalone: true,
  imports: [AnnonceFormulaireComponent, FooterComponent, HeaderComponent],
  templateUrl: './page-annonce-component.html',
  styleUrls: ['./page-annonce-component.css'],
})
export class PageAnnonceComponent implements OnInit {
  @ViewChild(AnnonceFormulaireComponent)
  private readonly formulaireComponent?: AnnonceFormulaireComponent;
  private readonly recherche = new Subject<{ type: string; requete: string }>();

  suggestionsLieux: any = { type: '', donnees: [] };

  constructor(
    private readonly annonceService: AnnonceService,
    private readonly localisationService: LocalisationService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    this.recherche
      .pipe(
        debounceTime(300),
        distinctUntilChanged(
          (precedent, actuel) => precedent.requete === actuel.requete,
        ),
        switchMap((req) => {
          if (!req.requete || req.requete.length < 3)
            return of({ type: req.type, donnees: [] });

          return this.localisationService
            .chercherLieux(req.requete)
            .pipe(map((resultats) => ({ type: req.type, donnees: resultats })));
        }),
      )
      .subscribe((res) => {
        this.suggestionsLieux = res;
      });
  }

  onSaisieVille(event: { type: string; requete: string }): void {
    this.recherche.next(event);
  }

  onPublierAnnonce(annonce: Annonce): void {
    this.annonceService.publierAnnonce(annonce).subscribe({
      next: () => {
        alert('Votre annonce a été publiée avec succès !');
        this.formulaireComponent?.reinitialiserFormulaire();
        this.router.navigate(['/annonces']);
      },
      error: (err: HttpErrorResponse) => {
        const message =
          err?.error?.message ??
          "Une erreur est survenue, veuillez réessayer s'il vous plaît.";
        alert(message);
      },
    });
  }
}
