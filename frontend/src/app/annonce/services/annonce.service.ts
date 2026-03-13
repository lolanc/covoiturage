import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environnement } from '../../../environnements/environnements';
import { PublicationAnnonce } from '../models/annonce.model';

export interface Utilisateur {
  id: number;
  nom: string;
  prenom: string;
  email: string;
}

export interface Annonce {
  id: number;
  conducteur: Utilisateur;
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: string;
  nombrePlacesTotal: number;
  nombrePlacesRestantes: number;
  prixParPlace: number;
  description?: string;
}

@Injectable({
  providedIn: 'root',
})
export class AnnonceService {
  private readonly apiUrl = environnement.backendUrl + '/api';

  constructor(private readonly http: HttpClient) {}

  // Récupérer les annonces du conducteur
  getAnnoncesDuConducteur(conducteurId: number): Observable<Annonce[]> {
    return this.http.get<Annonce[]>(
      `${this.apiUrl}/annonces/conducteurs/${conducteurId}`,
    );
  }

  publierAnnonce(
    annonceFormee: PublicationAnnonce,
  ): Observable<HttpResponse<void>> {
    const params = new HttpParams()
      .set('prenom', annonceFormee.prenomConducteur)
      .set('nom', annonceFormee.nomConducteur);

    return this.http.post<void>(
      `${this.apiUrl}/annonces/annoncer`,
      annonceFormee.annonce,
      {
        params,
        observe: 'response',
      },
    );
  }
}
