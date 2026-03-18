import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TrajetService } from '../../services/trajet.service';
import {
  Trajet,
  TrajetUI,
  AnnonceHistoriqueUI,
} from '../../models/trajet.model';
import { AffichageHistoriqueComponent } from '../../composants-presentation/affichage-historique-component/affichage-historique-component';
import { HeaderComponent } from '../../../header-component/header-component';

@Component({
  selector: 'app-page-historique',
  standalone: true,
  imports: [CommonModule, AffichageHistoriqueComponent, HeaderComponent],
  templateUrl: './page-historique-component.html',
  styleUrls: ['./page-historique-component.css'],
})
export class PageHistoriqueComponent implements OnInit {
  trajets: TrajetUI[] = [];
  annonces: AnnonceHistoriqueUI[] = [];
  loading = false;
  errorMessage: string | null = null;
  ongletActif: 'conducteur' | 'passager' = 'conducteur';
  utilisateurId = 1;

  constructor(private readonly trajetService: TrajetService) {}

  ngOnInit(): void {
    this.chargerHistorique();
  }

  onChangerOnglet(onglet: 'conducteur' | 'passager'): void {
    this.ongletActif = onglet;
    this.chargerHistorique();
  }

  onChangerUtilisateur(utilisateurId: number): void {
    this.utilisateurId = utilisateurId;
    this.chargerHistorique();
  }

  onEvaluer(event: {
    trajetId: number;
    note: number;
    commentaire: string;
  }): void {
    const observable =
      this.ongletActif === 'conducteur'
        ? this.trajetService.evaluerPassager(
          event.trajetId,
          event.note,
          event.commentaire,
        )
        : this.trajetService.evaluerConducteur(
          event.trajetId,
          event.note,
          event.commentaire,
        );

    observable.subscribe({
      next: () => this.chargerHistorique(),
      error: () => {
        this.errorMessage = "Erreur lors de l'enregistrement de l'évaluation.";
      },
    });
  }

  chargerHistorique(): void {
    this.loading = true;
    this.errorMessage = null;

    if (this.ongletActif === 'conducteur') {
      this.chargerHistoriqueConducteur();
    } else {
      this.chargerHistoriquePassager();
    }
  }

  private chargerHistoriqueConducteur(): void {
    this.trajetService
      .getTrajetsTerminesConducteur(this.utilisateurId)
      .subscribe({
        next: (data: Trajet[]) => {
          const annoncesMap = new Map<number, AnnonceHistoriqueUI>();

          data.forEach((trajet) => {
            const annonceId = trajet.reservationAcceptee.annonce.id;

            if (!annoncesMap.has(annonceId)) {
              annoncesMap.set(annonceId, {
                annonceId,
                lieuDepart: trajet.reservationAcceptee.annonce.lieuDepart,
                lieuArrivee: trajet.reservationAcceptee.annonce.lieuArrivee,
                dateHeureDepart: new Date(
                  trajet.reservationAcceptee.annonce.dateHeureDepart,
                ),
                nombrePlacesTotal:
                  trajet.reservationAcceptee.annonce.nombrePlacesTotal,
                prixParPlace: trajet.reservationAcceptee.annonce.prixParPlace,
                description: trajet.reservationAcceptee.annonce.description,
                passagers: [],
              });
            }

            annoncesMap.get(annonceId)!.passagers.push({
              trajetId: trajet.id,
              passagerId: trajet.reservationAcceptee.passager.id,
              nom: trajet.reservationAcceptee.passager.nom,
              prenom: trajet.reservationAcceptee.passager.prenom,
              email: trajet.reservationAcceptee.passager.email,
              statutTrajet: trajet.statutTrajet,
              evaluationNote: trajet.evaluationNotePassager,
              evaluationCommentaire: trajet.evaluationCommentairePassager,
              peutEvaluer: trajet.evaluationNotePassager == null,
            });
          });

          this.annonces = Array.from(annoncesMap.values());
          this.trajets = [];
          this.loading = false;
        },
        error: () => {
          this.errorMessage = "Impossible de charger l'historique.";
          this.loading = false;
        },
      });
  }

  private chargerHistoriquePassager(): void {
    this.trajetService
      .getTrajetsTerminesPassager(this.utilisateurId)
      .subscribe({
        next: (data: Trajet[]) => {
          this.trajets = data.map((t) => ({
            id: t.id,
            lieuDepart: t.reservationAcceptee.annonce.lieuDepart,
            lieuArrivee: t.reservationAcceptee.annonce.lieuArrivee,
            dateHeureDepart: new Date(
              t.reservationAcceptee.annonce.dateHeureDepart,
            ),
            statutTrajet: t.statutTrajet,
            role: 'passager' as const,
            autrePersonne: {
              nom: t.reservationAcceptee.annonce.conducteur.nom,
              prenom: t.reservationAcceptee.annonce.conducteur.prenom,
            },
            evaluationNote: t.evaluationNoteConducteur,
            evaluationCommentaire: t.evaluationCommentaireConducteur,
            peutEvaluer: t.evaluationNoteConducteur == null,
          }));
          this.annonces = [];
          this.loading = false;
        },
        error: () => {
          this.errorMessage = "Impossible de charger l'historique.";
          this.loading = false;
        },
      });
  }
  private transformerTrajets(trajets: Trajet[]): TrajetUI[] {
    return trajets.map((t) => ({
      id: t.id,
      lieuDepart: t.reservationAcceptee.annonce.lieuDepart,
      lieuArrivee: t.reservationAcceptee.annonce.lieuArrivee,
      dateHeureDepart: new Date(t.reservationAcceptee.annonce.dateHeureDepart),
      statutTrajet: t.statutTrajet,
      role: this.ongletActif,
      autrePersonne: {
        nom: t.reservationAcceptee.annonce.conducteur.nom,
        prenom: t.reservationAcceptee.annonce.conducteur.prenom,
      },
      evaluationNote: t.evaluationNoteConducteur,
      evaluationCommentaire: t.evaluationCommentaireConducteur,
      peutEvaluer: !t.evaluationNoteConducteur,
    }));
  }

  onEvaluer(event: {
    trajetId: number;
    note: number;
    commentaire: string;
  }): void {
    const observable =
      this.ongletActif === 'conducteur'
        ? this.trajetService.evaluerPassager(
          event.trajetId,
          event.note,
          event.commentaire,
        )
        : this.trajetService.evaluerConducteur(
          event.trajetId,
          event.note,
          event.commentaire,
        );

    observable.subscribe({
      next: () => {
        this.chargerHistorique();
        alert('Évaluation enregistrée avec succès !');
      },
      error: (err: any) => {
        console.error("Erreur lors de l'évaluation", err);
        alert("Erreur lors de l'évaluation");
      },
    });
  }
}