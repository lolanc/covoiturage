import { Component } from '@angular/core';
import { AuthentificationFormulaireComponent } from "../../composants-presentation/authentification-formulaire-component/authentification-formulaire-component";
import { AuthentificationService } from '../../services/authentification.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-authentification-page-component',
  imports: [AuthentificationFormulaireComponent],
  templateUrl: './authentification-page-component.html',
  styleUrl: './authentification-page-component.css',
})
export class AuthentificationPageComponent {

  constructor(private router: Router, private authService: AuthentificationService) {
  }
  onLogin(identifiant: string, motDePasse: string) {
    this.authService.connecterUtilisateur(identifiant, motDePasse).subscribe(
      () => {
        // Handle successful login
      }
    );
  }

}
