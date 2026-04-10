import { Component } from '@angular/core';
import {
  AuthentificationFormulaireComponent,
  UserCredentials,
} from '../../composants-presentation/authentification-formulaire-component/authentification-formulaire-component';
import { AuthentificationService } from '../../services/authentification.service';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-authentification-page-component',
  imports: [AuthentificationFormulaireComponent],
  templateUrl: './authentification-page-component.html',
  styleUrl: './authentification-page-component.css',
})
export class AuthentificationPageComponent {
  constructor(
    private readonly router: Router,
    private readonly authService: AuthentificationService,
  ) {}
  messageErreur: string = '';

  async onLogin(userCredentials: UserCredentials) {
    try {
      this.messageErreur = '';
      const reponse = await this.authService
        .connecterUtilisateur(
          userCredentials.identifiant,
          userCredentials.motDePasse,
        )
        .toPromise();
      console.log('Login successful, token received:', reponse?.token);
      this.router.navigate(['/']);
      console.log('Tentative de connexion avec:', userCredentials);
    } catch (e: unknown) {
      if (e instanceof HttpErrorResponse) {
        this.messageErreur = 'Identifiant ou mot de passe invalide';
      } else {
        this.messageErreur = 'Problème de connexion';
      }
    }
  }
}
