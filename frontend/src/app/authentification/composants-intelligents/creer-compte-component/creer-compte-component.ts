import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CreerCompteFormulaireComponent } from '../../composants-presentation/creer-compte-formulaire-component/creer-compte-formulaire-component';
import { Inscription } from '../../models/authentification.model';
import { AuthentificationService } from '../../services/authentification.service';
import { FooterComponent } from '../../../footer-component/footer-component';

@Component({
  selector: 'app-creer-compte-component',
  standalone: true,
  imports: [CreerCompteFormulaireComponent, FooterComponent],
  templateUrl: './creer-compte-component.html',
  styleUrl: './creer-compte-component.css',
})
export class CreerCompteComponent {
  constructor(
    private readonly authentificationService: AuthentificationService,
    private readonly router: Router,
  ) {}

  onInscrire(inscription: Inscription): void {
    this.authentificationService.inscrireUtilisateur(inscription).subscribe({
      next: (response: any) => {
        alert(
          "Inscription réussie ! Vous serez redirigé vers la page d'acceuil.",
        );
        this.router.navigate(['/rechercher']);
      },
      error: (err: any) => {
        const message =
          err?.error?.message ??
          "Une erreur est survenue, veuillez réessayer s'il vous plaît.";
        alert(message);
      },
    });
  }
}
