import { HttpClient, HttpStatusCode } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Inscription } from '../models/authentification.model';
import { environnement } from '../../../environnements/environnements';

@Injectable({
  providedIn: 'root',
})
export class AuthentificationService {
  constructor(private readonly http: HttpClient) {}

  inscrireUtilisateur(inscription: Inscription): any {
    return this.http.post<HttpStatusCode>(
      `${environnement.backendUrl}/api/auth/inscrire`,
      inscription,
    );
  }
  connecterUtilisateur(identifiant: string, motDePasse: string): any {
    return this.http.post<{ token: string }>(
    `${environnement.backendUrl}/api/auth/connexion`,
    { identifiant, motDePasse }
  );
  }
  deconnecterUtilisateur(): any {
    return this.http.post<HttpStatusCode>(
      `${environnement.backendUrl}/api/auth/deconnexion`,
      {},
    );
  }
}
