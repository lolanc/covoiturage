import { HttpClient, HttpParams, HttpStatusCode } from '@angular/common/http';
import {
  Inscription,
  Reinitialisation,
  ReinitialisationMdp,
} from '../models/authentification.model';
import { inject, Injectable, PLATFORM_ID } from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { environnement } from '../../../environnements/environnement';
import { tap } from 'rxjs/internal/operators/tap';
import { catchError, map, Observable, of } from 'rxjs';
export interface Utilisateur {
  id: number;
  prenom: string;
  nom: string;
  courriel: string;
  nomUtilisateur: string;
}

@Injectable({
  providedIn: 'root',
})
export class AuthentificationService {
  private readonly platformId = inject(PLATFORM_ID);
  private readonly http = inject(HttpClient);

  private isBrowser(): boolean {
    return isPlatformBrowser(this.platformId);
  }

  estConnecte(): boolean {
    if (!this.isBrowser()) return false;
    return !!localStorage.getItem(this.TOKEN_KEY);
  }

  private readonly TOKEN_KEY = 'auth_token';

  constructor(...args: unknown[]);

  constructor() {}

  private nettoyerTokenLocal(): void {
    if (!this.isBrowser()) {
      return;
    }

    localStorage.removeItem(this.TOKEN_KEY);
  }

  inscrireUtilisateur(inscription: Inscription): any {
    return this.http
      .post<{
        message: string;
        token: string;
      }>(`${environnement.backendUrl}/api/auth/inscrire`, inscription)
      .pipe(
        tap((response) => {
          if (this.isBrowser()) {
            localStorage.setItem(this.TOKEN_KEY, response.token);
          }
        }),
      );
  }
  connecterUtilisateur(identifiant: string, motDePasse: string): any {
    return this.http
      .post<{
        message: string;
        token: string;
      }>(
        `${environnement.backendUrl}/api/auth/connexion`,
        { identifiant, motDePasse },
        { withCredentials: true },
      )
      .pipe(
        tap((response) => {
          if (this.isBrowser()) {
            localStorage.setItem(this.TOKEN_KEY, response.token);
          }
        }),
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
  getUserDetails(): Observable<Utilisateur> {
    return this.http.get<Utilisateur>(
      `${environnement.backendUrl}/api/auth/me`,
      { withCredentials: true },
    );
  }

  demanderLienRecuperation(reinitialisation: Reinitialisation): any {
    return this.http.post<HttpStatusCode>(
      `${environnement.backendUrl}/api/auth/recuperer-lien-reinitialisation`,
      reinitialisation,
    );
  }

  updateProfil(data: Partial<Utilisateur>): Observable<Utilisateur> {
    return this.http.put<Utilisateur>(
      `${environnement.backendUrl}/api/auth/me`,
      data,
      { withCredentials: true },
    );
  }

  reinitialiserMotDePasse(
    donneesReinitialisation: ReinitialisationMdp,
    token: string | null,
  ): any {
    const params = new HttpParams().set('token', token || '');
    return this.http.post<HttpStatusCode>(
      `${environnement.backendUrl}/api/auth/reinitialiser-mot-de-passe`,
      donneesReinitialisation,
      { params },
    );
  }

  verifierValiditeTokenReinitialisation(
    token: string | null,
  ): Observable<boolean> {
    const params = new HttpParams().set('token', token || '');

    return this.http
      .post<any>(
        `${environnement.backendUrl}/api/auth/verifier-token-reinitialisation`,
        {},
        { params },
      )
      .pipe(
        map(() => true),
        catchError(() => {
          return of(false);
        }),
      );
  }
}
