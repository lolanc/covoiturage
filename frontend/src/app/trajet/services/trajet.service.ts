import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Trajet } from '../models/trajet.model';

@Injectable({
  providedIn: 'root',
})
export class TrajetService {
  private readonly apiUrl = 'http://localhost:8080/api/trajets';

  constructor(private readonly http: HttpClient) {}

  /**
   * Récupère les trajets terminés d'un conducteur.
   */
  getTrajetsTerminesConducteur(conducteurId: number): Observable<Trajet[]> {
    return this.http.get<Trajet[]>(
      `${this.apiUrl}/conducteur/${conducteurId}/termines`,
    );
  }

  /**
   * Récupère les trajets terminés d'un passager.
   */
  getTrajetsTerminesPassager(passagerId: number): Observable<Trajet[]> {
    return this.http.get<Trajet[]>(
      `${this.apiUrl}/passager/${passagerId}/termines`,
    );
  }

  evaluerConducteur(
    trajetId: number,
    note: number,
    commentaire: string,
  ): Observable<Trajet> {
    const params = new HttpParams()
      .set('note', note.toString())
      .set('commentaire', commentaire || '');

    return this.http.post<Trajet>(
      `${this.apiUrl}/${trajetId}/evaluer-conducteur`,
      null,
      { params },
    );
  }

  evaluerPassager(
    trajetId: number,
    note: number,
    commentaire: string,
  ): Observable<Trajet> {
    const params = new HttpParams()
      .set('note', note.toString())
      .set('commentaire', commentaire || '');

    return this.http.post<Trajet>(
      `${this.apiUrl}/${trajetId}/evaluer-passager`,
      null,
      { params },
    );
  }
}
