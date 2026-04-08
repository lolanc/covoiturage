import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ReservationService } from '../../reservation/service/reservation-service';
import { MessageService } from '../../messagerie/service/message-service';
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
    private readonly messageService: MessageService,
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
            reservationId: reservation.idReservation,
            passagerNom: this.getNomPassager(reservation),
            trajet: this.getTrajet(reservation),
            nonLus: 0,
            messages: [],
            messagerieId: null,
          }));

          if (this.conversations.length > 0) {
            this.selectionnerConversation(this.conversations[0]);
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
    this.chargerMessagerieEtMessages(conversation);
  }

  chargerMessagerieEtMessages(conversation: any): void {
    this.messageService
      .obtenirMessagerieParReservation(conversation.reservationId)
      .subscribe({
        next: (messagerie) => {
          if (!messagerie.id) {
            console.error('Messagerie sans ID');
            return;
          }
          conversation.messagerieId = messagerie.id;
          this.messageService
            .obtenirMessagesParMessagerie(messagerie.id)
            .subscribe({
              next: (messages) => {
                conversation.messages = messages.map((message: any) => ({
                  auteur:
                    message.expediteur?.id === this.conducteurId
                      ? 'conducteur'
                      : 'passager',
                  contenu: message.contenu,
                  heure: message.dateHeureEnvoi ?? '',
                }));

                if (this.conversationSelectionnee?.id === conversation.id) {
                  this.conversationSelectionnee = { ...conversation };
                }
              },
              error: (error) => {
                console.error(
                  'Erreur lors du chargement des messages',
                  error,
                );
              },
            });
        },
        error: (error) => {
          console.error(
            'Erreur lors du chargement de la messagerie',
            error,
          );
        },
      });
  }

  envoyerMessage(): void {
    if (
      !this.nouveauMessage.trim() ||
      !this.conversationSelectionnee ||
      !this.conducteurId ||
      !this.conversationSelectionnee.messagerieId
    ) {
      return;
    }

    this.messageService
      .envoyerMessage(
        this.conversationSelectionnee.messagerieId,
        this.conducteurId,
        this.nouveauMessage.trim(),
      )
      .subscribe({
        next: () => {
          this.nouveauMessage = '';
          this.chargerMessagerieEtMessages(this.conversationSelectionnee);
        },
        error: (error) => {
          console.error("Erreur lors de l'envoi du message", error);
        },
      });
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
}