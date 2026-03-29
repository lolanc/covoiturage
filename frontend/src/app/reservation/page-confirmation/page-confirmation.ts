import { Component, OnInit } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { HeaderComponent } from '../../header-component/header-component';
import { FooterComponent } from '../../footer-component/footer-component';

interface EtatNavigation {
  utilisateur: unknown;
  conducteur: { prenom: string; nom: string };
}

@Component({
  selector: 'app-page-confirmation',
  imports: [RouterLink, HeaderComponent, FooterComponent],
  templateUrl: './page-confirmation.html',
  styleUrl: './page-confirmation.css',
})
export class PageConfirmation implements OnInit {
  nomConducteur: string = '';
  prenomConducteur: string = '';
  utilisateur: unknown;

  constructor(private readonly router: Router) {}

  ngOnInit(): void {
    const state = history.state as EtatNavigation | undefined;

    if (state?.conducteur) {
      this.utilisateur = state.utilisateur;
      this.prenomConducteur = state.conducteur.prenom;
      this.nomConducteur = state.conducteur.nom;
    } else {
      this.router.navigate(['/']);
    }
  }

  goToHome(): void {
    this.router.navigate(['/']);
  }
}
