import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReservationService, Reservation } from '../reservation-module';
import { HeaderComponent } from '../../header-component/header-component';
import { AuthentificationService, Utilisateur } from '../../authentification/services/authentification.service';

/**
 * Composant responsable de l'affichage et de la gestion
 * des réservations d’un passager.
 *
 * Il permet :
 * - d'afficher les réservations en attente et acceptées
 * - de changer d’onglet
 * - d’annuler une réservation
 * - d’afficher/masquer les détails d’une réservation
 */
@Component({
  selector: 'app-reservation-component',
  standalone: true,
  imports: [CommonModule, FormsModule, HeaderComponent],
  templateUrl: './reservation-component.html',
  styleUrl: './reservation-component.css',
})
export class ReservationComponent implements OnInit {
  /** Onglet actuellement actif */
  ongletActif = signal<'EN_ATTENTE' | 'ACCEPTEES'>('EN_ATTENTE');

  /** Liste des réservations en attente */
  reservationsEnAttente = signal<Reservation[]>([]);

  /** Liste des réservations acceptées */
  reservationsAcceptees = signal<Reservation[]>([]);

  /** Indique si les données sont en cours de chargement */
  loading = signal(false);

  /**
   * Identifiant du passager courant.
   * À remplacer par une authentification réelle.
   */
  passagerId = 2;

  /** Ensemble des IDs dont les détails sont actuellement ouverts */
  openedDetails = new Set<number>();

  constructor(private readonly reservationService: ReservationService,
     private readonly authentificationService: AuthentificationService 
  ) {}
  //chargement de l'utilisateur: 

  utilisateur: Utilisateur | null = null;
  /**
   * Méthode appelée à l'initialisation du composant.
   * Charge les réservations du passager.
   */
  ngOnInit() {
    this.authentificationService.getUserDetails().subscribe({
      next: (user) => {
        this.utilisateur = user;
        this.chargerReservations();
      },
      error: () => {
        console.error('Utilisateur non authentifié');
      }
    });
   
  }

  /**
   * Charge les réservations en attente et acceptées
   * depuis le service backend.
   */
  chargerReservations() {
    if (!this.utilisateur) return;

    this.loading.set(true);
    const maintenant = new Date();

    this.reservationService
      .getReservationsEnAttentePassager(this.utilisateur.id)
      .subscribe({
        next: (data) => {
          const reservationsFiltrees = data.filter((reservation) => {
            const dateDepart = new Date(reservation.annonce.dateHeureDepart);
            return dateDepart > maintenant;
          });
          this.reservationsEnAttente.set(reservationsFiltrees);
          this.loading.set(false);
        },
        error: (err) => {
          console.error(
            'Erreur lors du chargement des réservations en attente',
            err,
          );
          this.loading.set(false);
        },
      });

    this.reservationService
      .getReservationsAccepteesPassager(this.utilisateur.id)
      .subscribe({
        next: (data) => {
          const reservationsFiltrees = data.filter((reservation) => {
            const dateDepart = new Date(reservation.annonce.dateHeureDepart);
            return dateDepart > maintenant;
          });
          this.reservationsAcceptees.set(reservationsFiltrees);
        },
        error: (err) => {
          console.error(
            'Erreur lors du chargement des réservations acceptées',
            err,
          );
        },
      });
  }

  /**
   * Change l’onglet actif (EN_ATTENTE ou ACCEPTEES).
   */
  changerOnglet(onglet: 'EN_ATTENTE' | 'ACCEPTEES') {
    this.ongletActif.set(onglet);
  }

  /**
   * Formate une date au format local français canadien.
   */
  formatDate(dateStr: string): string {
    const date = new Date(dateStr);
    return date.toLocaleDateString('fr-CA', {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
    });
  }

  /**
   * Formate l'heure au format local français canadien.
   */
  formatHeure(dateStr: string): string {
    const date = new Date(dateStr);
    return date.toLocaleTimeString('fr-CA', {
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  /**
   * Annule une réservation après confirmation utilisateur.
   * Recharge la liste après succès.
   */
  annulerReservation(reservationId: number) {
    if (confirm('Êtes-vous sûr de vouloir annuler cette réservation ?')) {
      this.reservationService.annulerReservation(reservationId).subscribe({
        next: () => {
          this.chargerReservations();
        },
        error: (err) => {
          console.error("Erreur lors de l'annulation", err);
          alert("Impossible d'annuler la réservation");
        },
      });
    }
  }

  /**
   * Ouvre ou ferme l’affichage des détails d’une réservation.
   */
  toggleDetails(reservationId: number) {
    if (this.openedDetails.has(reservationId)) {
      this.openedDetails.delete(reservationId);
    } else {
      this.openedDetails.add(reservationId);
    }
  }

  /**
   * Indique si les détails d’une réservation sont affichés.
   */
  isDetailsOpen(reservationId: number) {
    return this.openedDetails.has(reservationId);
  }
}
