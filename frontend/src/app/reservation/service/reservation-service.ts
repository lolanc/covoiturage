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

  getReservationDetails(idReservation: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/reservation/${idReservation}`);
  }
}
