import { Component, OnInit } from '@angular/core';
import { HeaderComponent } from '../../../header-component/header-component';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthentificationService, Utilisateur } from '../../../authentification/services/authentification.service';

@Component({
  selector: 'app-profil-page-component',
  imports: [CommonModule, HeaderComponent],
  templateUrl: './profil-page-component.html',
  styleUrl: './profil-page-component.css',
})
export class ProfilPageComponent implements OnInit {
  modifierProfil() {
    throw new Error('Method not implemented.');
  }
  utilisateur: Utilisateur | null = null;
  estModifiable : boolean = false;
  constructor(
    private readonly router: Router,
    private readonly authentificationService: AuthentificationService
  ) {}

  ngOnInit() {
    this.authentificationService.getUserDetails().subscribe({
      next: (user) => {
        this.utilisateur = user;
      },
      error: () => {
        alert('Utilisateur non authentifié');
        this.router.navigate(['/connexion']);
      }
    });
  }
}
