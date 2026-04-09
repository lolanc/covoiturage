import { Component, Input } from '@angular/core';
import { MdpOublieFormulaire } from '../../composants-presentation/mdp-oublie-formulaire/mdp-oublie-formulaire';
import { AuthentificationService } from '../../services/authentification.service';
import { Reinitialisation } from '../../models/authentification.model';

@Component({
  selector: 'app-mdp-oublie-page-component',
  imports: [MdpOublieFormulaire],
  templateUrl: './mdp-oublie-page-component.html',
  styleUrl: './mdp-oublie-page-component.css',
})
export class MdpOubliePageComponent {
  constructor(
    private readonly authentificationService: AuthentificationService,
  ) {}

  @Input() recuperation: Reinitialisation = { courriel: '' };

  recupererMotDePasse(reinitialisation: Reinitialisation) {
    this.authentificationService
      .demanderLienRecuperation(reinitialisation)
      .subscribe();
  }
}
