import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ReservationService } from '../../reservation/service/reservation-service';
import {
  AuthentificationService,
  Utilisateur,
} from '../../authentification/services/authentification.service';

@Component({
  selector: 'app-conducteur-messages',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './conducteur-messages.html',
  styleUrl: './conducteur-messages.css',
})
export class ConducteurMessagesComponent implements OnInit {
  conversations: any[] = [];
  conversationSelectionnee: any = null;
  nouveauMessage = '';
  conducteurId: number | null = null;

  constructor(
    private readonly reservationService: ReservationService,
    private readonly authentificationService: AuthentificationService,
  ) {}

  ngOnInit(): void {
    this.chargerUtilisateurConnecte();
  }

  chargerUtilisateurConnecte(): void {
    this.authentificationService.getUserDetails().subscribe({
      next: (utilisateur: Utilisateur) => {
        this.conducteurId = utilisateur.id;
        this.chargerReservationsAcceptees();
      },
      error: (error) => {
        console.error(
          "Erreur lors du chargement de l'utilisateur connecté",
          error,
        );
      },
    });
  }

  chargerReservationsAcceptees(): void {
    if (this.conducteurId === null) {
      return;
    }

    this.reservationService
      .obtenirReservationsAccepteesConducteur(this.conducteurId)
      .subscribe({
        next: (reservations: any[]) => {
          this.conversations = reservations.map((reservation: any) => ({
            id: reservation.idReservation,
            passagerNom: this.getNomPassager(reservation),
            trajet: this.getTrajet(reservation),
            nonLus: 0,
            messages: this.getMessages(reservation),
          }));

          if (this.conversations.length > 0) {
            this.conversationSelectionnee = this.conversations[0];
          } else {
            this.conversationSelectionnee = null;
          }
        },
        error: (error) => {
          console.error(
            'Erreur lors du chargement des réservations acceptées',
            error,
          );
        },
      });
  }

  selectionnerConversation(conversation: any): void {
    this.conversationSelectionnee = conversation;
    conversation.nonLus = 0;
  }

  envoyerMessage(): void {
    if (!this.nouveauMessage.trim() || !this.conversationSelectionnee) {
      return;
    }

    this.conversationSelectionnee.messages.push({
      auteur: 'conducteur',
      contenu: this.nouveauMessage.trim(),
      heure: new Date().toLocaleTimeString([], {
        hour: '2-digit',
        minute: '2-digit',
      }),
    });

    this.nouveauMessage = '';
  }

  private getNomPassager(reservation: any): string {
    if (reservation.passager) {
      const prenom = reservation.passager.prenom ?? '';
      const nom = reservation.passager.nom ?? '';

      if (prenom || nom) {
        return `${prenom} ${nom}`.trim();
      }

      if (reservation.passager.nomUtilisateur) {
        return reservation.passager.nomUtilisateur;
      }
    }

    return 'Passager';
  }

  private getTrajet(reservation: any): string {
    if (reservation.annonce) {
      const depart = reservation.annonce.lieuDepart ?? 'Départ';
      const arrivee = reservation.annonce.lieuArrivee ?? 'Arrivée';
      return `${depart} → ${arrivee}`;
    }

    return 'Trajet';
  }

  private getMessages(reservation: any): any[] {
    if (
      reservation.messagerie &&
      Array.isArray(reservation.messagerie.messages)
    ) {
      return reservation.messagerie.messages.map((message: any) => ({
        auteur:
          message.expediteur?.id === this.conducteurId
            ? 'conducteur'
            : 'passager',
        contenu: message.contenu,
        heure: message.dateHeureEnvoi ?? '',
      }));
    }

    return [];
  }
}