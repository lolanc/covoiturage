import { CommonModule } from '@angular/common';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Message } from '../../model/message-model';
import { MessageService } from '../../service/message-service';

@Component({
  selector: 'app-message-formulaire-component',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './message-formulaire-component.html',
  styleUrl: './message-formulaire-component.css',
})
export class MessageFormulaireComponent {
  enCours = false;
  messageSucces = '';
  messageErreur = '';

  message: Message = {
    destinataireId: 0,
    sujet: '',
    contenu: '',
  };

  constructor(private readonly messageService: MessageService) {}

  envoyerMessage(): void {
    this.messageSucces = '';
    this.messageErreur = '';

    if (
      !this.message.destinataireId ||
      !this.message.sujet.trim() ||
      !this.message.contenu.trim()
    ) {
      this.messageErreur = 'Veuillez remplir tous les champs.';
      return;
    }

    this.enCours = true;

    this.messageService.envoyerMessage(this.message).subscribe({
      next: () => {
        this.enCours = false;
        this.messageSucces = 'Message envoyé avec succès.';
        this.message = {
          destinataireId: 0,
          sujet: '',
          contenu: '',
        };
      },
      error: (err) => {
        this.enCours = false;
        console.error(err);
        this.messageErreur = 'Erreur lors de l’envoi du message.';
      },
    });
  }
}
