import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ReservationService, Reservation } from '../reservation-module';

@Component({
  selector: 'app-reservation-component',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reservation-component.html',
  styleUrl: './reservation-component.css',
})
export class ReservationComponent implements OnInit {
  ongletActif = signal<'EN_ATTENTE' | 'ACCEPTEES'>('EN_ATTENTE');
  reservationsEnAttente = signal<Reservation[]>([]);
  reservationsAcceptees = signal<Reservation[]>([]);
  loading = signal(false);

  // ID du passager (à remplacer par l'authentification réelle)
  passagerId = 2; // Ramatoulaye pour les tests

  openedDetails = new Set<number>();


  constructor(private readonly reservationService: ReservationService) { }

  ngOnInit() {
    this.chargerReservations();
  }

  chargerReservations() {
    this.loading.set(true);

    this.reservationService.getReservationsEnAttentePassager(this.passagerId)
      .subscribe({
        next: (data) => {
          this.reservationsEnAttente.set(data);
          this.loading.set(false);
        },
        error: (err) => {
          console.error('Erreur lors du chargement des réservations en attente', err);
          this.loading.set(false);
        }
      });

    this.reservationService.getReservationsAccepteesPassager(this.passagerId)
      .subscribe({
        next: (data) => {
          this.reservationsAcceptees.set(data);
        },
        error: (err) => {
          console.error('Erreur lors du chargement des réservations acceptées', err);
        }
      });
  }

  changerOnglet(onglet: 'EN_ATTENTE' | 'ACCEPTEES') {
    this.ongletActif.set(onglet);
  }

  formatDate(dateStr: string): string {
    const date = new Date(dateStr);
    return date.toLocaleDateString('fr-CA', {
      day: 'numeric',
      month: 'short',
      year: 'numeric'
    });
  }

  formatHeure(dateStr: string): string {
    const date = new Date(dateStr);
    return date.toLocaleTimeString('fr-CA', {
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  annulerReservation(reservationId: number) {
    if (confirm('Êtes-vous sûr de vouloir annuler cette réservation ?')) {
      this.reservationService.annulerReservation(reservationId).subscribe({
        next: () => {
          // Recharger les réservations après annulation
          this.chargerReservations();
        },
        error: (err) => {
          console.error('Erreur lors de l\'annulation', err);
          alert('Impossible d\'annuler la réservation');
        }
      });
    }
  }

  toggleDetails(reservationId: number) {
    if (this.openedDetails.has(reservationId)) {
      this.openedDetails.delete(reservationId);
    } else {
      this.openedDetails.add(reservationId);
    }
  }

  isDetailsOpen(reservationId: number) {
    return this.openedDetails.has(reservationId);
  }

}