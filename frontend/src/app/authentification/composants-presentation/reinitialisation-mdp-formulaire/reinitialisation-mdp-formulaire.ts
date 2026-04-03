import { Component, EventEmitter, Output } from '@angular/core';
import { ReinitialisationMdp } from '../../models/authentification.model';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { LucideAngularModule } from 'lucide-angular';

@Component({
  selector: 'app-reinitialisation-mdp-formulaire',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  templateUrl: './reinitialisation-mdp-formulaire.html',
  styleUrl: './reinitialisation-mdp-formulaire.css',
})
export class ReinitialisationMdpFormulaire {
  nouveauMotDePasse: string = '';
  confirmationMotDePasse: string = '';
  @Output() donneesReinitialisation = new EventEmitter<ReinitialisationMdp>();

  reinitialiser(evenement: Event) {
    evenement.preventDefault();
    if (
      this.nouveauMotDePasse &&
      this.confirmationMotDePasse === this.nouveauMotDePasse
    ) {
      this.donneesReinitialisation.emit({
        nouveauMotDePasse: this.nouveauMotDePasse,
        confirmationMotDePasse: this.confirmationMotDePasse,
      });
    }
    this.nouveauMotDePasse = '';
    this.confirmationMotDePasse = '';
  }
}
