import { Injectable } from '@angular/core';
import { HttpClient, HttpParams, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environnement } from '../../../environnements/environnements';
import { Annonce } from '../models/annonce.model';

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

  getAll(): Observable<Annonce[]> {
    return this.http.get<Annonce[]>(this.apiUrl);
  }

  getAnnoncesDuConducteur(conducteurId: number): Observable<Annonce[]> {
    return this.http.get<Annonce[]>(
      `${this.apiUrl}/conducteurs/${conducteurId}`,
      
    );
  }

  getAnnoncesActives(conducteurId: number): Observable<Annonce[]> {
    return this.http.get<Annonce[]>(
      `${this.apiUrl}/conducteurs/${conducteurId}/actives`,
    );
  }

  getById(idAnnonce: number): Observable<Annonce> {
    return this.http.get<Annonce>(`${this.apiUrl}/${idAnnonce}`);
  }

  publierAnnonce(annonceFormee: Annonce): Observable<HttpResponse<void>> {
    return this.http.post<void>(`${this.apiUrl}/annoncer`, annonceFormee, {
      observe: 'response',
    });
  }

  rechercher(depart: string, arrivee: string, date: string): Observable<any[]> {
    const params = new HttpParams()
      .set('depart', depart)
      .set('arrivee', arrivee)
      .set('date', date);

    return this.http.get<any[]>(`${this.apiUrl}/recherche`, { params });
  }
  modifierAnnonce(idAnnonce: number, annonce: Annonce): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${idAnnonce}`, annonce);
  }

  supprimerAnnonce(idAnnonce: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${idAnnonce}`);
  }
}