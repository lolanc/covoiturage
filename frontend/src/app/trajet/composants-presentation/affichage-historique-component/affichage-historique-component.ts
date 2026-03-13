import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  TrajetUI,
  AnnonceHistoriqueUI,
  PassagerTrajetUI,
} from '../../models/trajet.model';

@Component({
  selector: 'app-affichage-historique',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './affichage-historique-component.html',
  styleUrls: ['./affichage-historique-component.css'],
})
export class AffichageHistoriqueComponent {
  @Input() trajets: TrajetUI[] = [];
  @Input() annonces: AnnonceHistoriqueUI[] = [];
  @Input() loading = false;
  @Input() errorMessage: string | null = null;
  @Input() ongletActif: 'conducteur' | 'passager' = 'conducteur';
  @Input() utilisateurId = 1;

  @Output() changerOnglet = new EventEmitter<'conducteur' | 'passager'>();
  @Output() evaluer = new EventEmitter<{
    trajetId: number;
    note: number;
    commentaire: string;
  }>();
  @Output() changerUtilisateur = new EventEmitter<number>();

  // Modal pour PASSAGER
  modalEvaluationOuverte = false;
  trajetAEvaluer: TrajetUI | null = null;

  // Modal pour CONDUCTEUR
  passagerAEvaluer: PassagerTrajetUI | null = null;

  noteEvaluation = 5;
  commentaireEvaluation = '';

  onChangerOnglet(onglet: 'conducteur' | 'passager'): void {
    this.changerOnglet.emit(onglet);
  }

  onChangerUtilisateur(): void {
    this.changerUtilisateur.emit(this.utilisateurId);
  }

  // Pour PASSAGER
  ouvrirModalEvaluationTrajet(trajet: TrajetUI): void {
    this.trajetAEvaluer = trajet;
    this.noteEvaluation = 5;
    this.commentaireEvaluation = '';
    this.modalEvaluationOuverte = true;

    setTimeout(() => {
      const modalElement = document.querySelector(
        '.modalContent',
      ) as HTMLElement;
      if (modalElement) {
        modalElement.focus();
      }
    }, 100);
  }

  // Pour CONDUCTEUR
  ouvrirModalEvaluation(passager: PassagerTrajetUI): void {
    this.passagerAEvaluer = passager;
    this.noteEvaluation = 5;
    this.commentaireEvaluation = '';
    this.modalEvaluationOuverte = true;

    setTimeout(() => {
      const modalElement = document.querySelector(
        '.modalContent',
      ) as HTMLElement;
      if (modalElement) {
        modalElement.focus();
      }
    }, 100);
  }

  fermerModalEvaluation(): void {
    this.modalEvaluationOuverte = false;
    this.trajetAEvaluer = null;
    this.passagerAEvaluer = null;
  }

  confirmerEvaluation(): void {
    const trajetId = this.trajetAEvaluer?.id || this.passagerAEvaluer?.trajetId;
    if (!trajetId) return;

    this.evaluer.emit({
      trajetId: trajetId,
      note: this.noteEvaluation,
      commentaire: this.commentaireEvaluation,
    });

    this.fermerModalEvaluation();
  }

  getStatutBadgeClass(statut: string): string {
    return statut === 'TERMINE' ? 'statutTermine' : 'statutAbsent';
  }

  getStatutLabel(statut: string): string {
    return statut === 'TERMINE' ? 'Effectué' : 'Absent';
  }

  getRoleLabel(): string {
    return this.ongletActif === 'conducteur' ? 'Passager' : 'Conducteur';
  }

  genererEtoiles(note: number): string {
    return '⭐'.repeat(note);
  }
}
