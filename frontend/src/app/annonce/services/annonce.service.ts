import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environnement } from '../../../environnements/environnements';
import { PublicationAnnonce, Annonce } from '../models/annonce.model';

export interface Utilisateur {
  id: number;
  nom: string;
  prenom: string;
  email: string;
}

@Injectable({
  providedIn: 'root',
})
export class AnnonceService {
  private readonly apiUrl = environnement.backendUrl + '/api/annonces';

  constructor(private readonly http: HttpClient) {}

  getAnnoncesDuConducteur(conducteurId: number): Observable<Annonce[]> {
    return this.http.get<Annonce[]>(
      `${this.apiUrl}/conducteurs/${conducteurId}`,
      
    );
  }

  getById(idAnnonce: number): Observable<Annonce> {
    return this.http.get<Annonce>(`${this.apiUrl}/${idAnnonce}`);
  }

  publierAnnonce(
    annonceFormee: PublicationAnnonce,
  ): Observable<HttpResponse<void>> {
    const params = new HttpParams()
      .set('prenom', annonceFormee.prenomConducteur)
      .set('nom', annonceFormee.nomConducteur);

    return this.http.post<void>(
      `${this.apiUrl}/annoncer`,
      annonceFormee.annonce,
      {
        params,
        observe: 'response',
      },
    );
  }

  modifierAnnonce(idAnnonce: number, annonce: Annonce): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${idAnnonce}`, annonce);
  }

  supprimerAnnonce(idAnnonce: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${idAnnonce}`);
  }
}
