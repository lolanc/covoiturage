import { Component, Input } from '@angular/core';
import { ReinitialisationMdpFormulaire } from '../../composants-presentation/reinitialisation-mdp-formulaire/reinitialisation-mdp-formulaire';
import { ReinitialisationMdp } from '../../models/authentification.model';
import { AuthentificationService } from '../../services/authentification.service';
import { ActivatedRoute, Router } from '@angular/router';
@Component({
  selector: 'app-reinitialisation-mdp-page-component',
  standalone: true,
  imports: [ReinitialisationMdpFormulaire],
  templateUrl: './reinitialisation-mdp-page-component.html',
  styleUrl: './reinitialisation-mdp-page-component.css',
})
export class ReinitialisationMdpPageComponent {
  @Input() donneesReinitialisation: ReinitialisationMdp = {
    nouveauMotDePasse: '',
    confirmationMotDePasse: '',
  };

  constructor(
    private readonly authentificationService: AuthentificationService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
  ) {}

  reinitialiserMotDePasse(donneesReinitialisation: ReinitialisationMdp) {
    const token = this.route.snapshot.queryParamMap.get('token');
    console.log('Token de réinitialisation:', token);
    this.authentificationService
      .reinitialiserMotDePasse(donneesReinitialisation, token)
      .subscribe({
        next: () => {
          alert(
            'Votre mot de passe a été réinitialisé avec succès,' +
              ' vous pouvez maintenant vous connecter.',
          );
          this.router.navigate(['/connexion']);
        },
        error: (error: any) => {
          alert(error.error.message);
        },
      });
  }
}
