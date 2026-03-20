import { HttpClient, HttpStatusCode } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Inscription } from '../models/authentification.model';
import { environnement } from '../../../environnements/environnements';

@Injectable({
  providedIn: 'root',
})
export class AuthentificationService {
  private readonly TOKEN_KEY = 'auth_token';

  constructor(private readonly http: HttpClient) {}

  private nettoyerTokenLocal(): void {
    if (typeof localStorage === 'undefined') {
      return;
    }

    localStorage.removeItem(this.TOKEN_KEY);
  }

  inscrireUtilisateur(inscription: Inscription): any {
    return this.http.post<HttpStatusCode>(
      `${environnement.backendUrl}/api/auth/inscrire`,
      inscription,
    );
  }
  connecterUtilisateur(courriel: string, motDePasse: string): any {
    return this.http.post<{ message: string; token: string }>(
      `${environnement.backendUrl}/api/auth/connexion`,
      { courriel, motDePasse },
      { withCredentials: true },
    );
  }
  deconnecterUtilisateur(): any {
    this.nettoyerTokenLocal();

    return this.http.post<HttpStatusCode>(
      `${environnement.backendUrl}/api/auth/deconnexion`,
      {},
      { withCredentials: true },
    );
  }
}
