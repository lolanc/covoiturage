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
    const params = new HttpParams()
      .set('depart', depart)
      .set('arrivee', arrivee)
      .set('date', date);

    return this.http.get<any[]>(`${this.apiUrl}/recherche`, { params });
  }
}