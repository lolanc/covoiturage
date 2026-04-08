import { Component, EventEmitter, Output } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { ModaleConfirmationEnvoi } from '../modale-confirmation-envoi/modale-confirmation-envoi';
import { LucideAngularModule } from 'lucide-angular';
import { FormsModule } from '@angular/forms';
import { Reinitialisation } from '../../models/authentification.model';

@Component({
  selector: 'app-mdp-oublie-formulaire',
  imports: [LucideAngularModule, FormsModule],
  templateUrl: './mdp-oublie-formulaire.html',
  styleUrl: './mdp-oublie-formulaire.css',
})
export class MdpOublieFormulaire {
  courriel: string = '';
  @Output() recupererMotDePasse = new EventEmitter<Reinitialisation>();

  constructor(private readonly modale: MatDialog) {}

  soumettreDemande(evenement: Event) {
    evenement.preventDefault();
    if (this.courriel) {
      const recuperation: Reinitialisation = {
        courriel: this.courriel,
      };
      this.recupererMotDePasse.emit(recuperation);
      this.afficherConfirmation();
    }
  }

  private afficherConfirmation() {
    this.modale.open(ModaleConfirmationEnvoi, {
      data: { courriel: this.courriel },
      width: '500px',
      panelClass: 'modale-panneau',
    });
  }
}
