import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { MessageService } from '../../service/message-service';
import { Message } from '../../model/message-model';
import { Messagerie } from '../../model/messagerie-model';
import { 
  MessageFormulaireComponent 
} from 
'../../composants-presentation/message-formulaire-component/message-formulaire-component';
import {
  AuthentificationService,
  Utilisateur,
} from '../../../authentification/services/authentification.service';

@Component({
  selector: 'app-message-page-component',
  standalone: true,
  imports: [CommonModule, MessageFormulaireComponent],
  templateUrl: './message-page-component.html',
  styleUrl: './message-page-component.css',
})
export class MessagePageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly messageService = inject(MessageService);
  private readonly authentificationService = 
    inject(AuthentificationService);

  messagerie?: Messagerie;
  messages: Message[] = [];
  messagerieId?: number;
  utilisateurConnecte?: Utilisateur;

  chargement = false;
  erreur = '';

  ngOnInit(): void {
    const reservationIdParam =
        this.route.snapshot.paramMap.get(
          'reservationId'
        );

    if (!reservationIdParam) {
      this.erreur = 'Aucune messagerie à afficher.';
      return;
    }

    this.chargement = true;

    this.authentificationService.getUserDetails().subscribe({
      next: (utilisateur: Utilisateur) => {
        this.utilisateurConnecte = utilisateur;
        this.chargerMessagerieParReservation(Number(
          reservationIdParam
        ));
      },
      error: (err) => {
        console.log('erreur utilisateur connecté :', err);
        this.chargement = false;
        this.erreur =
             "Impossible de récupérer l'utilisateur connecté.";
      },
    });
  }

  chargerMessagerieParReservation(reservationId: number): void {
    this.erreur = '';

    this.messageService.obtenirMessagerieParReservation(
      reservationId
    ).subscribe({
      next: (messagerie: Messagerie) => {
        this.messagerie = messagerie;
        this.messagerieId = messagerie.id;
        this.chargerMessages();
      },
      error: (err) => {
        console.log('erreur reçue du backend :', err);
        this.chargement = false;
        this.erreur = 'Impossible de charger la messagerie.';
      },
    });
  }

  chargerMessages(): void {
    if (!this.messagerieId) {
      this.chargement = false;
      this.erreur = 'Messagerie introuvable.';
      return;
    }

    this.messageService.obtenirMessagesParMessagerie(
      this.messagerieId
    ).subscribe({
      next: (messages: Message[]) => {
        this.messages = messages;
        this.chargement = false;
      },
      error: (err) => {
        console.log('erreur reçue du backend :', err);
        this.chargement = false;
        this.erreur = 'Impossible de charger les messages.';
      },
    });
  }

  envoyerDepuisFormulaire(contenu: string): void {
    if (!this.messagerieId || !this.utilisateurConnecte) {
      this.erreur = 'Utilisateur ou messagerie introuvable.';
      return;
    }

    this.messageService
      .envoyerMessage(
        this.messagerieId,
        this.utilisateurConnecte.id,
        contenu
      )
      .subscribe({
        next: (message: Message) => {
          this.messages.push(message);
          this.erreur = '';
        },
        error: (err) => {
          console.log('erreur envoi message :', err);
          this.erreur = 'Impossible d’envoyer le message.';
        },
      });
  }
}