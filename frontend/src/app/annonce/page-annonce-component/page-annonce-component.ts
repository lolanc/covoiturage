import { Component, OnInit, ViewChild } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { AnnonceService } from '../services/annonce.service';
import { AnnonceFormulaireComponent } from '../composants-presentation/annonce-formulaire-component/annonce-formulaire-component';
import { FooterComponent } from '../../footer-component/footer-component';
import { HeaderComponent } from '../../header-component/header-component';
import { PublicationAnnonce } from '../models/annonce.model';
import { Subject, of } from 'rxjs';
import {
  debounceTime,
  distinctUntilChanged,
  map,
  switchMap,
} from 'rxjs/operators';
import { LocalisationService } from '../services/localisation.service';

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

  private readonly rechercheVille$ = new Subject<{
    type: string;
    requete: string;
  }>();
  suggestionsLieux: { type: string; data: any[] } = { type: '', data: [] };

  constructor(
    private readonly annonceService: AnnonceService,
    private readonly localisationService: LocalisationService,
  ) {}

  ngOnInit(): void {
    this.rechercheVille$
      .pipe(
        debounceTime(300),
        distinctUntilChanged(
          (precedent, actuel) =>
            precedent.type === actuel.type &&
            precedent.requete === actuel.requete,
        ),
        switchMap((requeteVille) => {
          if (!requeteVille.requete || requeteVille.requete.length < 3) {
            return of({ type: requeteVille.type, data: [] as any[] });
          }

          return this.localisationService
            .chercherLieux(requeteVille.requete)
            .pipe(
              map((resultats) => ({
                type: requeteVille.type,
                data: resultats,
              })),
            );
        }),
      )
      .subscribe((resultat) => {
        this.suggestionsLieux = resultat;
      });
  }

  onChercherLieu(event: { type: string; requete: string }): void {
    this.rechercheVille$.next(event);
  }

  onPublierAnnonce(annonceEtIdentite: PublicationAnnonce): void {
    this.annonceService.publierAnnonce(annonceEtIdentite).subscribe({
      next: () => {
        alert('Votre annonce a été publiée avec succès !');
        this.formulaireComponent?.reinitialiserFormulaire();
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
