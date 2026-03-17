import { Component } from '@angular/core';
import { AuthentificationFormulaireComponent, UserCredentials } from "../../composants-presentation/authentification-formulaire-component/authentification-formulaire-component";
import { AuthentificationService } from '../../services/authentification.service';
import { Router } from '@angular/router';
import { FooterComponent } from "../../../footer-component/footer-component";
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-authentification-page-component',
  imports: [AuthentificationFormulaireComponent, FooterComponent],
  templateUrl: './authentification-page-component.html',
  styleUrl: './authentification-page-component.css',
})
export class AuthentificationPageComponent {

  constructor(private router: Router, private authService: AuthentificationService) {
  }
  messageErreur: string = '';
  
  async onLogin(userCredentials: UserCredentials) {
      try{ 
      this.messageErreur = '';
      await this.authService.connecterUtilisateur(userCredentials.identifiant, userCredentials.motDePasse).toPromise();
      this.router.navigate(['/rechercher']);
    }catch (e : unknown){
      if(e instanceof HttpErrorResponse){
        this.messageErreur= 
        "Nom d'utilisateur ou mot de passe invalide";
      }else{ 
        this.messageErreur= "Problème de connexion"; 
      }
    }
  }
}
