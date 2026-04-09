import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ReservationRequest } from '../model/reservation-request.model';

@Injectable({
  providedIn: 'root',
})
export class ReservationService {
  private readonly baseUrl = 'http://localhost:8080/api';

  constructor(private readonly http: HttpClient) {}

  creerReservation(
    idAnnonce: number,
    request: ReservationRequest,
  ): Observable<any> {
    const url = `${this.baseUrl}/reservations/${idAnnonce}/reserver`;
    return this.http.post(url, request);
  }

  obtenirReservationDetails(idReservation: number): Observable<any> {
    const url = `${this.baseUrl}/reservations/${idReservation}`;
    return this.http.get(url);
  }

  obtenirReservationsAccepteesConducteur(
    conducteurId: number
  ): Observable<any[]> {
    const url = 
        `${this.baseUrl}/reservations/conducteurs/${
          conducteurId}/acceptees`;
    return this.http.get<any[]>(url);
  }
}