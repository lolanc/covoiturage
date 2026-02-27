import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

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
  private readonly apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // 🔥 Récupérer les annonces du conducteur
  getAnnoncesDuConducteur(conducteurId: number): Observable<Annonce[]> {
    return this.http.get<Annonce[]>(`${this.apiUrl}/annonces/conducteurs/${conducteurId}`);
  }
}
