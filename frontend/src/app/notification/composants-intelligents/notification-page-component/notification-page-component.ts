import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { Notification } from '../../model/notification-model';
import { NotificationService } from '../../service/notification-service';

@Component({
  selector: 'app-notification-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './notification-page-component.html',
  styleUrl: './notification-page-component.css',
})
export class NotificationPageComponent implements OnInit {
  notifications: Notification[] = [];
  nombreNonLues = 0;

  // À remplacer plus tard par l'utilisateur connecté
  utilisateurId = 1;

  constructor(private readonly notificationService: NotificationService) {}

  ngOnInit(): void {
    this.chargerNotifications();
    this.chargerNombreNonLues();
  }

  chargerNotifications(): void {
    this.notificationService
      .getNotifications(this.utilisateurId)
      .subscribe((notifications) => {
        this.notifications = notifications;
      });
  }

  chargerNombreNonLues(): void {
    this.notificationService
      .countNotificationsNonLues(this.utilisateurId)
      .subscribe((response) => {
        this.nombreNonLues = response.count;
      });
  }

  marquerCommeLue(notificationId: number): void {
    this.notificationService.marquerCommeLue(notificationId).subscribe(() => {
      this.chargerNotifications();
      this.chargerNombreNonLues();
    });
  }
}
