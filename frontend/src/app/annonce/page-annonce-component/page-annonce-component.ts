import { Component, ViewChild } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { AnnonceService } from '../services/annonce.service';
import { AnnonceFormulaireComponent } from '../annonce-formulaire-component/annonce-formulaire-component';
import { FooterComponent } from '../../footer-component/footer-component';
import { HeaderComponent } from '../../header-component/header-component';
import { PublicationAnnonce } from '../models/annonce.model';

@Component({
  selector: 'app-page-annonce',
  standalone: true,
  imports: [AnnonceFormulaireComponent, FooterComponent, HeaderComponent],
  templateUrl: './page-annonce-component.html',
  styleUrls: ['./page-annonce-component.css'],
})
export class PageAnnonceComponent {
  @ViewChild(AnnonceFormulaireComponent)
  private readonly formulaireComponent?: AnnonceFormulaireComponent;

  constructor(private readonly annonceService: AnnonceService) {}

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
