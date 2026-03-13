import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TrajetService } from '../../services/trajet.service';
import {
  Trajet,
  TrajetUI,
  AnnonceHistoriqueDTO,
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
  // Pour mode PASSAGER
  trajets: TrajetUI[] = [];

  // Pour mode CONDUCTEUR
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

  chargerHistorique(): void {
    this.loading = true;
    this.errorMessage = null;

    console.log('🔍 Chargement historique:', {
      utilisateurId: this.utilisateurId,
      ongletActif: this.ongletActif,
    });

    if (this.ongletActif === 'conducteur') {
      this.chargerHistoriqueConducteur();
    } else {
      this.chargerHistoriquePassager();
    }
  }

  private chargerHistoriqueConducteur(): void {
    this.trajetService
      .getAnnoncesHistoriqueConducteur(this.utilisateurId)
      .subscribe({
        next: (data: AnnonceHistoriqueDTO[]) => {
          console.log('✅ Annonces reçues:', data);
          this.annonces = this.transformerAnnonces(data);
          this.trajets = []; // Vider les trajets
          console.log('✅ Annonces transformées:', this.annonces);
          this.loading = false;
        },
        error: (err) => {
          console.error('❌ Erreur chargement historique conducteur', err);
          this.errorMessage = "Impossible de charger l'historique.";
          this.loading = false;
        },
      });
  }

  private chargerHistoriquePassager(): void {
    this.trajetService.getHistoriquePassager(this.utilisateurId).subscribe({
      next: (data: Trajet[]) => {
        console.log('✅ Trajets reçus:', data);
        this.trajets = this.transformerTrajets(data);
        this.annonces = []; // Vider les annonces
        console.log('✅ Trajets transformés:', this.trajets);
        this.loading = false;
      },
      error: (err) => {
        console.error('❌ Erreur chargement historique passager', err);
        this.errorMessage = "Impossible de charger l'historique.";
        this.loading = false;
      },
    });
  }

  private transformerAnnonces(
    annonces: AnnonceHistoriqueDTO[],
  ): AnnonceHistoriqueUI[] {
    return annonces.map((a) => ({
      annonceId: a.annonceId,
      lieuDepart: a.lieuDepart,
      lieuArrivee: a.lieuArrivee,
      dateHeureDepart: new Date(a.dateHeureDepart),
      nombrePlacesTotal: a.nombrePlacesTotal,
      prixParPlace: a.prixParPlace,
      description: a.description,
      passagers: a.passagers.map((p) => ({
        trajetId: p.trajetId,
        passagerId: p.passagerId,
        nom: p.nom,
        prenom: p.prenom,
        email: p.email,
        statutTrajet: p.statutTrajet,
        evaluationNote: p.evaluationNote,
        evaluationCommentaire: p.evaluationCommentaire,
        peutEvaluer: !p.evaluationNote,
      })),
    }));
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
