import { Component, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { HeaderComponent } from '../../header-component/header-component';

@Component({
  selector: 'app-page-confirmation',
  imports: [RouterLink, HeaderComponent],
  templateUrl: './page-confirmation.html',
  styleUrl: './page-confirmation.css',
})
export class PageConfirmation implements OnInit {
  nomConducteur: any;
  prenomConducteur: any;
  utilisateur: any;
  constructor(private readonly router: Router) {
    const navigation = this.router.getCurrentNavigation();
    const state = navigation?.extras.state as {
      utilisateur: any;
      conducteur: any;
    };

    if (state) {
      this.utilisateur = state.utilisateur;
      this.prenomConducteur = state.conducteur.prenom;
      this.nomConducteur = state.conducteur.nom;
    }
  }
  ngOnInit() {
    if (!this.utilisateur) {
      console.warn(
        "Pas de données de réservation trouvées, retour à l'accueil.",
      );
    }
  }

  goToHome() {
    this.router.navigate(['/']);
  }
}
