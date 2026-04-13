import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ReservationService } from '../../reservation/service/reservation-service';
import { MessageService } from '../../messagerie/service/message-service';
import {
  AuthentificationService,
  Utilisateur,
} from '../../authentification/services/authentification.service';
import { MessageNotificationService } from '../../messagerie/service/message-notification-service';

import { ViewChild, ElementRef } from '@angular/core';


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


  @ViewChild('zoneMessages')
    zoneMessages?: ElementRef<HTMLDivElement>;


  constructor(
    private readonly reservationService: ReservationService,
    private readonly authentificationService: AuthentificationService,
    private readonly messageService: MessageService,
    private readonly messageNotificationService: MessageNotificationService,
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
            this.messageNotificationService.setUnreadMessagesCount(0);
            this.conversations.forEach((conversation) => {
              this.chargerMessagerieEtMessages(conversation);
            });
          } else {
            this.conversationSelectionnee = null;
            this.mettreAJourCompteurGlobal();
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
    this.chargerMessagerieEtMessages(conversation, true);
  }

  chargerMessagerieEtMessages(
    conversation: any,
    marquerCommeLue: boolean = false,
  ): void {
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

                const derniereLecture = this.recupererDerniereLecture(
                  conversation.id,
                );

                conversation.nonLus = conversation.messages.filter(
                  (message: any) =>
                    message.auteur === 'passager' &&
                    message.heure &&
                    (!derniereLecture || message.heure > derniereLecture),
                ).length;

                if (marquerCommeLue) {
                  const messagesPassager = conversation.messages.filter(
                    (message: any) =>
                      message.auteur === 'passager' && message.heure,
                  );

                  if (messagesPassager.length > 0) {
                    const dernierMessagePassager =
                      messagesPassager[messagesPassager.length - 1];

                    this.enregistrerDerniereLecture(
                      conversation.id,
                      dernierMessagePassager.heure,
                    );
                  }

                  conversation.nonLus = 0;
                }

                if (this.conversationSelectionnee?.id === conversation.id) {
                  this.conversationSelectionnee = { ...conversation };

                  this.defilerEnBas();

                }

                this.mettreAJourCompteurGlobal();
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
          this.chargerMessagerieEtMessages(this.conversationSelectionnee, true);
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

  mettreAJourCompteurGlobal(): void {
    const total = this.conversations.reduce(
      (somme, conversation) => somme + (conversation.nonLus || 0),
      0,
    );

    this.messageNotificationService.setUnreadMessagesCount(total);
  }

  private getCleLecture(conversationId: number): string {
    return `conversation_lue_${conversationId}`;
  }

  private recupererDerniereLecture(conversationId: number): string | null {
    return localStorage.getItem(this.getCleLecture(conversationId));
  }

  private enregistrerDerniereLecture(
    conversationId: number,
    dateMessage: string,
  ): void {
    localStorage.setItem(this.getCleLecture(conversationId), dateMessage);
  }

  formatterDateMessage(date: string): string {
    const d = new Date(date);
    const maintenant = new Date();

    const memeJour =
    d.getDate() === maintenant.getDate() &&
    d.getMonth() === maintenant.getMonth() &&
    d.getFullYear() === maintenant.getFullYear();

    const hier = new Date();
    hier.setDate(maintenant.getDate() - 1);

    const estHier =
    d.getDate() === hier.getDate() &&
    d.getMonth() === hier.getMonth() &&
    d.getFullYear() === hier.getFullYear();

    const heure = d.toLocaleTimeString('fr-FR', {
      hour: '2-digit',
      minute: '2-digit',
      hour12: false,
    });

    if (memeJour) {
      return heure;
    }

    if (estHier) {
      return `Hier ${heure}`;
    }

    return d.toLocaleDateString('fr-FR', {
      day: '2-digit',
      month: 'short',
    }) + ' ' + heure;
  }

  private defilerEnBas(): void {
    setTimeout(() => {
      if (this.zoneMessages?.nativeElement) {
        const element = this.zoneMessages.nativeElement;
        element.scrollTop = element.scrollHeight;
      }
    }, 50);
  }

}