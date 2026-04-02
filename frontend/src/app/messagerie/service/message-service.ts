import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Message } from '../model/message-model';
import { environnement } from '../../../environnements/environnement';

@Injectable({
  providedIn: 'root',
})
export class MessageService {
  private readonly apiUrl = environnement.backendUrl + '/api/messagerie';

  constructor(private readonly http: HttpClient) {}

  envoyerMessage(message: Message): Observable<Message> {
    return this.http.post<Message>(this.apiUrl, message, {
      withCredentials: true,
    });
  }

  getMessagesUtilisateur(utilisateurId: number): Observable<Message[]> {
    return this.http.get<Message[]>(
      `${this.apiUrl}/utilisateur/${utilisateurId}`,
      { withCredentials: true },
    );
  }
}
