import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Message } from '../model/message-model';
import { Messagerie } from '../model/messagerie-model';

@Injectable({
  providedIn: 'root',
})
export class MessageService {
  private readonly apiUrl = 'http://localhost:8080/api/messageries';

  constructor(private readonly http: HttpClient) {}

  obtenirMessagerieParReservation(
    reservationId: number
  ): Observable<Messagerie> {
    return this.http.get<Messagerie>(
      `${this.apiUrl}/reservation/${reservationId}`,
    );
  }

  obtenirMessagesParMessagerie(
    messagerieId: number
  ): Observable<Message[]> {
    return this.http.get<Message[]>(
      `${this.apiUrl}/${messagerieId}/messages`,
    );
  }

  envoyerMessage(
    messagerieId: number,
    utilisateurId: number,
    contenu: string,
  ): Observable<Message> {
    return this.http.post<Message>(
      `${this.apiUrl}/${messagerieId}/messages`,
      {
        utilisateurId: utilisateurId.toString(),
        contenu,
      },
    );
  }
}