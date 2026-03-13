import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Trajet } from '../models/trajet.model';
import { AnnonceHistoriqueDTO } from '../models/trajet.model';

@Injectable({
  providedIn: 'root',
})
export class TrajetService {
  private readonly apiUrl = 'http://localhost:8080/api/trajets';

  constructor(private readonly http: HttpClient) {}

  getHistoriqueConducteur(conducteurId: number): Observable<Trajet[]> {
    return this.http.get<Trajet[]>(
      `${this.apiUrl}/conducteur/${conducteurId}/termines`,
    );
  }

  getHistoriquePassager(passagerId: number): Observable<Trajet[]> {
    return this.http.get<Trajet[]>(
      `${this.apiUrl}/passager/${passagerId}/termines`,
    );
  }

  /**
   * Récupère l'historique des annonces terminées d'un conducteur.
   * Chaque annonce contient la liste de tous ses passagers.
   */
  getAnnoncesHistoriqueConducteur(
    conducteurId: number,
  ): Observable<AnnonceHistoriqueDTO[]> {
    return this.http.get<AnnonceHistoriqueDTO[]>(
      `${this.apiUrl}/conducteur/${conducteurId}/annonces-terminees`,
    );
  }
  evaluerConducteur(
    trajetId: number,
    note: number,
    commentaire: string,
  ): Observable<Trajet> {
    return this.http.post<Trajet>(
      `${this.apiUrl}/${trajetId}/evaluer-conducteur`,
      { note, commentaire },
    );
  }

  evaluerPassager(
    trajetId: number,
    note: number,
    commentaire: string,
  ): Observable<Trajet> {
    return this.http.post<Trajet>(
      `${this.apiUrl}/${trajetId}/evaluer-passager`,
      { note, commentaire },
    );
  }
}
