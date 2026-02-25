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
    providedIn: 'root'
})
export class ReservationService {
    private apiUrl = 'http://localhost:8080/api/reservations';

    constructor(private http: HttpClient) { }

    getReservationsEnAttentePassager(passagerId: number): Observable<Reservation[]> {
        return this.http.get<Reservation[]>(`${this.apiUrl}/passagers/${passagerId}/en-attente`);
    }

    getReservationsAccepteesPassager(passagerId: number): Observable<Reservation[]> {
        return this.http.get<Reservation[]>(`${this.apiUrl}/passagers/${passagerId}/acceptees`);
    }

    getReservationsEnAttenteConducteur(conducteurId: number): Observable<Reservation[]> {
        return this.http.get<Reservation[]>(`${this.apiUrl}/conducteurs/${conducteurId}/en-attente`);
    }

    getReservationsAccepteesConducteur(conducteurId: number): Observable<Reservation[]> {
        return this.http.get<Reservation[]>(`${this.apiUrl}/conducteurs/${conducteurId}/acceptees`);
    }

    countReservationsEnAttente(conducteurId: number): Observable<{ count: number }> {
        return this.http.get<{ count: number }>(`${this.apiUrl}/conducteurs/${conducteurId}/count`);
    }

    accepterReservation(reservationId: number, conducteurId: number): Observable<Reservation> {
        return this.http.put<Reservation>(`${this.apiUrl}/${reservationId}/accepter`, null, {
            params: { conducteurId: conducteurId.toString() }
        });
    }

    refuserReservation(reservationId: number, conducteurId: number): Observable<Reservation> {
        return this.http.put<Reservation>(`${this.apiUrl}/${reservationId}/refuser`, null, {
            params: { conducteurId: conducteurId.toString() }
        });
    }

    // Annuler une réservation
    annulerReservation(reservationId: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/${reservationId}`);
    }
}