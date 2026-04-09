import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environnement } from 
  '../../../environnements/environnement';
import { Messagerie } from '../model/messagerie-model';
import { Message } from '../model/message-model';

@Injectable({
  providedIn: 'root',
})
export class MessageService {
  private readonly apiUrl =
    environnement.backendUrl + '/api/messageries';

  constructor(private readonly http: HttpClient) {}

  obtenirMessagerieParReservation(
    reservationId: number
  ): Observable<Messagerie> {
    return this.http.get<Messagerie>(
      `${this.apiUrl}/reservation/${reservationId}`,
      { withCredentials: true }
    );
  }

  obtenirMessagerieParId(
    messagerieId: number
  ): Observable<Messagerie> {
    return this.http.get<Messagerie>(
      `${this.apiUrl}/${messagerieId}`,
      { withCredentials: true }
    );
  }

  obtenirMessagesParMessagerie(
    messagerieId: number
  ): Observable<Message[]> {
    return this.http.get<Message[]>(
      `${this.apiUrl}/${messagerieId}/messages`,
      { withCredentials: true }
    );
  }

  envoyerMessage(
    messagerieId: number,
    utilisateurId: number,
    contenu: string
  ): Observable<Message> {
    return this.http.post<Message>(
      `${this.apiUrl}/${messagerieId}/messages`,
      { 
        utilisateurId: utilisateurId.toString(),
        contenu,
      },
      { withCredentials: true }
    );
  }
}