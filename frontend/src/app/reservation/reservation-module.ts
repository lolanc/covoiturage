import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

/**
 * Représente un utilisateur de la plateforme.
 */
export interface Utilisateur {
  id: number;
  nom: string;
  prenom: string;
  email: string;
}

/**
 * Représente une annonce de covoiturage.
 */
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

/**
 * Représente une réservation effectuée par un passager.
 */
export interface Reservation {
  idReservation: number;
  annonce: Annonce;
  passager: Utilisateur;
  statut: string;
  nombrePlaces: number;
  dateHeureReservation: string;
  dateHeureDecision?: string;
}

/**
 * Service responsable des appels HTTP liés aux réservations.
 *
 * Il permet :
 * - de récupérer les réservations (passager ou conducteur)
 * - d’accepter ou refuser une réservation
 * - d’annuler une réservation
 * - de compter les réservations en attente
 */
@Injectable({
  providedIn: 'root',
})
export class ReservationService {
  /** URL de base de l’API backend */
  private readonly apiUrl = 'http://localhost:8080/api/reservations';

  constructor(private readonly http: HttpClient) {}

  /**
   * Récupère les réservations en attente d’un passager.
   */
  getReservationsEnAttentePassager(
    passagerId: number,
  ): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(
      `${this.apiUrl}/passagers/${passagerId}/en-attente`,
    );
  }

  /**
   * Récupère les réservations acceptées d’un passager.
   */
  getReservationsAccepteesPassager(
    passagerId: number,
  ): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(
      `${this.apiUrl}/passagers/${passagerId}/acceptees`,
    );
  }

  /**
   * Récupère les réservations en attente d’un conducteur.
   */
  getReservationsEnAttenteConducteur(
    conducteurId: number,
  ): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(
      `${this.apiUrl}/conducteurs/${conducteurId}/en-attente`,
    );
  }

  /**
   * Récupère les réservations acceptées d’un conducteur.
   */
  getReservationsAccepteesConducteur(
    conducteurId: number,
  ): Observable<Reservation[]> {
    return this.http.get<Reservation[]>(
      `${this.apiUrl}/conducteurs/${conducteurId}/acceptees`,
    );
  }

  /**
   * Retourne le nombre de réservations en attente pour un conducteur.
   */
  countReservationsEnAttente(
    conducteurId: number,
  ): Observable<{ count: number }> {
    return this.http.get<{ count: number }>(
      `${this.apiUrl}/conducteurs/${conducteurId}/count`,
    );
  }

  /**
   * Accepte une réservation.
   *
   * @param reservationId Identifiant de la réservation
   * @param conducteurId Identifiant du conducteur effectuant l’action
   */
  accepterReservation(
    reservationId: number,
    conducteurId: number,
  ): Observable<Reservation> {
    return this.http.put<Reservation>(
      `${this.apiUrl}/${reservationId}/accepter`,
      null,
      {
        params: { conducteurId: conducteurId.toString() },
      },
    );
  }

  /**
   * Refuse une réservation.
   *
   * @param reservationId Identifiant de la réservation
   * @param conducteurId Identifiant du conducteur effectuant l’action
   */
  refuserReservation(
    reservationId: number,
    conducteurId: number,
  ): Observable<Reservation> {
    return this.http.put<Reservation>(
      `${this.apiUrl}/${reservationId}/refuser`,
      null,
      {
        params: { conducteurId: conducteurId.toString() },
      },
    );
  }

  /**
   * Annule une réservation existante.
   *
   * @param reservationId Identifiant de la réservation à supprimer
   */
  annulerReservation(reservationId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${reservationId}`);
  }
}
