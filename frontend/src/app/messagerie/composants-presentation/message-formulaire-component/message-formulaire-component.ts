import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-message-formulaire-component',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './message-formulaire-component.html',
  styleUrl: './message-formulaire-component.css',
})
export class MessageFormulaireComponent {
  @Output() messageEnvoye = new EventEmitter<string>();

  contenu = '';
  enCours = false;
  messageErreur = '';

  envoyerMessage(): void {
    this.messageErreur = '';

    const texte = this.contenu.trim();

    if (!texte) {
      this.messageErreur = 'Veuillez écrire un message.';
      return;
    }

    this.enCours = true;
    this.messageEnvoye.emit(texte);
    this.contenu = '';
    this.enCours = false;
  }
}