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

export interface Reservation {
  idReservation: number;
  annonce: Annonce;
  passager: Utilisateur;
  statut: string;
  nombrePlaces: number;
  dateHeureReservation: string;
  dateHeureDecision?: string;
}

@Injectable({
  providedIn: 'root',
})
export class AnnonceService {
  private readonly apiUrl = 'http://localhost:8080/api';

  constructor(private readonly http: HttpClient) {}

  // Récupérer les annonces du conducteur
  getAnnoncesDuConducteur(conducteurId: number): Observable<Annonce[]> {
    return this.http.get<Annonce[]>(
      `${this.apiUrl}/annonces/conducteurs/${conducteurId}`,
    );
  }

  // Réservations pour une annonce (conducteur)
  getReservationsEnAttentePourAnnonce(
    conducteurId: number,
  ): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(
      `${this.apiUrl}/reservations/conducteurs/${conducteurId}/en-attente`,
    );
  }

  getReservationsAccepteesPourAnnonce(
    conducteurId: number,
  ): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(
      `${this.apiUrl}/reservations/conducteurs/${conducteurId}/acceptees`,
    );
  }

  // Récupère les annonces terminées d'un conducteur (avec trajets terminés)
  getAnnoncesTerminees(conducteurId: number): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.apiUrl}/trajets/conducteur/${conducteurId}/annonces-terminees`,
    );
  }

  /**
   * Récupère les annonces actives d'un conducteur
   * (annonces futures uniquement, sans les trajets terminés)
   */
  getAnnoncesActives(conducteurId: number): Observable<Annonce[]> {
    return this.http.get<Annonce[]>(
      `${this.apiUrl}/annonces/conducteurs/${conducteurId}/actives`,
    );
  }

  // Actions
  accepterReservation(
    reservationId: number,
    conducteurId: number,
  ): Observable<Reservation> {
    return this.http.put<Reservation>(
      `${this.apiUrl}/reservations/${reservationId}/accepter`,
      null,
      { params: { conducteurId: conducteurId.toString() } },
    );
  }

  refuserReservation(
    reservationId: number,
    conducteurId: number,
  ): Observable<Reservation> {
    return this.http.put<Reservation>(
      `${this.apiUrl}/reservations/${reservationId}/refuser`,
      null,
      { params: { conducteurId: conducteurId.toString() } },
    );
  }

  /**
   * Termine un trajet avec la liste des passagers présents.
   *
   * @param annonceId l'identifiant de l'annonce
   * @param passagersPresents liste des IDs des passagers présents
   * @returns Observable du résultat
   */
  terminerTrajetAvecPresences(
    annonceId: number,
    passagersPresents: number[],
  ): Observable<any> {
    return this.http.put(
      `${this.apiUrl}/trajets/annonce/${annonceId}/terminer`,
      { passagersPresents },
    );
  }
}
