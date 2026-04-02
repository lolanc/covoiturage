import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environnement } from '../../../environnements/environnements';
import { Notification } from '../model/notification-model';

interface CountResponse {
  count: number;
}

@Injectable({
  providedIn: 'root',
})
export class NotificationService {
  private readonly apiUrl = environnement.backendUrl + '/api/notifications';

  constructor(private readonly http: HttpClient) {}

  getNotifications(utilisateurId: number): Observable<Notification[]> {
    return this.http.get<Notification[]>(
      `${this.apiUrl}/utilisateurs/${utilisateurId}`,
    );
  }

  countNotificationsNonLues(utilisateurId: number): Observable<CountResponse> {
    return this.http.get<CountResponse>(
      `${this.apiUrl}/utilisateurs/${utilisateurId}/count-non-lues`,
    );
  }

  marquerCommeLue(notificationId: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${notificationId}/lue`, {});
  }
}
