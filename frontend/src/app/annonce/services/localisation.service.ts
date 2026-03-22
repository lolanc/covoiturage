import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class LocalisationService {
  private readonly apiUrl = 'https://photon.komoot.io/api/';

  constructor(private readonly http: HttpClient) {}

  rechercherLieu(query: string): Observable<any> {
    const url =
      `${this.apiUrl}?q=${encodeURIComponent(query)}` +
      `&lang=fr&limit=10&bbox=-141.0,41.7,-52.6,83.1`;
    return this.http.get<any>(url);
  }
}
