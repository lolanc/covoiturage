import { Component, OnInit, inject } from '@angular/core';
import { HeaderComponent } from '../../../header-component/header-component';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthentificationService, Utilisateur } from '../../../authentification/services/authentification.service';

interface Notification {
  type: 'succes' | 'erreur';
  message: string;
}

interface Erreurs {
  nomUtilisateur?: string;
  prenom?: string;
  nom?: string;
  courriel?: string;
}

@Component({
  selector: 'app-profil-page-component',
  imports: [CommonModule, FormsModule, HeaderComponent],
  templateUrl: './profil-page-component.html',
  styleUrl: './profil-page-component.css',
})
export class ProfilPageComponent implements OnInit {
  private readonly router = inject(Router);
  private readonly authentificationService = inject(AuthentificationService);

  utilisateur: Utilisateur | null = null;
  utilisateurModifie: Partial<Utilisateur> = {};
  estModifiable = false;
  notification: Notification | null = null;
  erreurs: Erreurs = {};

  private readonly REGEX_COURRIEL = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  private timeoutNotification: ReturnType<typeof setTimeout> | null = null;

  /** Inserted by Angular inject() migration for backwards compatibility */
  constructor(...args: unknown[]);

  constructor() {}

  ngOnInit() {
    this.authentificationService.getUserDetails().subscribe({
      next: (user) => {
        this.utilisateur = user;
        this.utilisateurModifie = { ...user };
      },
      error: () => {
        alert('Utilisateur non authentifié');
        this.router.navigate(['/connexion']);
      }
    });
  }

  private valider(): boolean {
    this.erreurs = {};
    let valide = true;

    if (!this.utilisateurModifie.nomUtilisateur?.trim()) {
      this.erreurs.nomUtilisateur = 'Le nom d\'utilisateur est requis.';
      valide = false;
    }

    if (!this.utilisateurModifie.prenom?.trim()) {
      this.erreurs.prenom = 'Le prénom est requis.';
      valide = false;
    }

    if (!this.utilisateurModifie.nom?.trim()) {
      this.erreurs.nom = 'Le nom est requis.';
      valide = false;
    }

    if (!this.utilisateurModifie.courriel?.trim()) {
      this.erreurs.courriel = 'L\'adresse courriel est requise.';
      valide = false;
    } else if (!this.REGEX_COURRIEL.test(this.utilisateurModifie.courriel)) {
      this.erreurs.courriel = 'L\'adresse courriel n\'est pas valide.';
      valide = false;
    }

    return valide;
  }

  private afficherNotification(type: 'succes' | 'erreur', message: string) {
    if (this.timeoutNotification) clearTimeout(this.timeoutNotification);
    this.notification = { type, message };
    this.timeoutNotification = setTimeout(() => {
      this.notification = null;
    }, 4000);
  }

  modifierProfil() {
    if (this.estModifiable) {
      if (!this.valider()) {
        this.afficherNotification('erreur',
          'Veuillez corriger les champs en erreur.');
        return;
      }

      this.authentificationService.updateProfil(this.utilisateurModifie)
        .subscribe({
          next: (userMisAJour: Utilisateur) => {
            this.utilisateur = userMisAJour;
            this.utilisateurModifie = { ...userMisAJour };
            this.estModifiable = false;
            this.erreurs = {};
            this.afficherNotification('succes',
              'Profil mis à jour avec succès.');
          },
          error: (err) => {
            if (err.status === 409) {
              const message = err.error?.message ||
                    'Ce courriel ou nom d\'utilisateur est déjà utilisé.';
              this.afficherNotification('erreur', message);
            } else if (err.status === 400) {
              const message = err.error?.message || 
                    'Les données envoyées sont invalides.';
              this.afficherNotification('erreur', message);
            } else if (err.status === 401) {
              this.afficherNotification('erreur', 
                'Session expirée, veuillez vous reconnecter.');
              this.router.navigate(['/connexion']);
            } else {
              this.afficherNotification('erreur', 
                'Erreur serveur, veuillez réessayer plus tard.');
            }
          }
        });
    } else {
      this.estModifiable = true;
      this.notification = null;
      this.erreurs = {};
    }
  }

  annuler() {
    this.utilisateurModifie = { ...this.utilisateur };
    this.estModifiable = false;
    this.erreurs = {};
    this.notification = null;
  }
}