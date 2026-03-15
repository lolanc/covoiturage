import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AnnonceService {
  constructor(private readonly http: HttpClient) {}

  private readonly apiUrl = 'http://localhost:8080/api/annonces';
  getById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }

  getAll(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }
  rechercher(depart: string, arrivee: string, date: string): Observable<any[]> {
    const dateTime = date + 'T00:00:00'; // ← convertit la date en datetime

    const params = new HttpParams()
      .set('lieuDepart', depart) // ← nom corrigé
      .set('lieuArrivee', arrivee) // ← nom corrigé
      .set('date', dateTime); // ← format corrigé

    return this.http.get<any[]>(
      'http://localhost:8080/api/annonces/recherche',
      { params },
    );
  }
}
