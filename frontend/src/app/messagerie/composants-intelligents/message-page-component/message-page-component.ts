import { CommonModule } from '@angular/common';
import {
  Component,
  OnInit,
  AfterViewInit,
  inject,
  ViewChildren,
  QueryList,
  ElementRef,
} from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { MessageService } from '../../service/message-service';
import { Message } from '../../model/message-model';
import { Messagerie } from '../../model/messagerie-model';
import {
  MessageFormulaireComponent,
} from '../../composants-presentation/message-formulaire-component/message-formulaire-component';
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
export class MessagePageComponent implements OnInit, AfterViewInit {
  private readonly route = inject(ActivatedRoute);
  private readonly messageService = inject(MessageService);
  private readonly authentificationService =
    inject(AuthentificationService);

  @ViewChildren('messageItem')
    messageItems!: QueryList<ElementRef>;

  messagerie?: Messagerie;
  messages: (Message & { estMoi?: boolean; expediteurId?: number })[] = [];
  messagerieId?: number;
  utilisateurConnecte?: Utilisateur;

  chargement = false;
  erreur = '';

  ngOnInit(): void {
    const reservationIdParam =
      this.route.snapshot.paramMap.get('reservationId');

    if (!reservationIdParam) {
      this.erreur = 'Aucune messagerie à afficher.';
      return;
    }

    this.chargement = true;

    this.authentificationService.getUserDetails().subscribe({
      next: (utilisateur: Utilisateur) => {
        this.utilisateurConnecte = utilisateur;
        this.chargerMessagerieParReservation(Number(reservationIdParam));
      },
      error: (err) => {
        console.log('erreur utilisateur connecté :', err);
        this.chargement = false;
        this.erreur =
          "Impossible de récupérer l'utilisateur connecté.";
      },
    });
  }

  ngAfterViewInit(): void {
    this.messageItems.changes.subscribe(() => {
      this.defilerVersDernierMessage();
    });
  }

  chargerMessagerieParReservation(reservationId: number): void {
    this.erreur = '';

    this.messageService.obtenirMessagerieParReservation(
      reservationId,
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
      this.messagerieId,
    ).subscribe({
      next: (messages: Message[]) => {
        this.messages = messages.map((message: any) => ({
          ...message,
          expediteurId: message.expediteurId ?? message.expediteur?.id,
          estMoi:
            (message.expediteurId ?? message.expediteur?.id) ===
            this.utilisateurConnecte?.id,
        }));

        this.chargement = false;
        this.defilerVersDernierMessage();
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
        contenu,
      )
      .subscribe({
        next: (message: Message) => {
          this.messages.push({
            ...message,
            expediteurId:
              (message as any).expediteurId ??
              (message as any).expediteur?.id,
            estMoi: true,
          });

          this.erreur = '';
          this.defilerVersDernierMessage();
        },
        error: (err) => {
          console.log('erreur envoi message :', err);
          this.erreur = 'Impossible d’envoyer le message.';
        },
      });
  }

  formatterDateMessage(date?: string): string {
    if (!date) {
      return '';
    }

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
    }).replace(' h ', ':');

    if (memeJour) {
      return heure;
    }

    if (estHier) {
      return `Hier ${heure}`;
    }

    return (
      d.toLocaleDateString('fr-FR', {
        day: '2-digit',
        month: 'short',
      }) + ' ' + heure
    );
  }

  private defilerVersDernierMessage(): void {
    setTimeout(() => {
      const dernierMessage = this.messageItems?.last;
      if (dernierMessage) {
        dernierMessage.nativeElement.scrollIntoView({
          behavior: 'smooth',
          block: 'end',
        });
      }
    }, 50);
  }
}