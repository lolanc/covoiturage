import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AnnonceService, Reservation, Annonce } from '../annonce-module';
import { HeaderComponent } from '../../header-component/header-component';
import { RouterModule } from '@angular/router';

type AnnonceUI = {
  id: number;
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: Date;
  nombrePlacesRestantes: number;
  nombrePlacesTotal: number;
  prixParPlace: number;
  description?: string;
  statut: 'Disponible' | 'Complet' | 'Annulé';
};

@Component({
  selector: 'app-annonce',
  standalone: true,
  imports: [CommonModule, HeaderComponent, RouterModule],
  templateUrl: './annonce-component.html',
  styleUrls: ['./annonce-component.css'],
})
export class AnnonceComponent implements OnInit {
  annonces: AnnonceUI[] = [];
  loading = false;
  errorMessage: string | null = null;

  openedDesc = new Set<number>();
  openedReservations = new Set<number>();
  reservationsParAnnonce = new Map<
    number,
    { enAttente: Reservation[]; acceptees: Reservation[] }
  >();
  reservationsCountParAnnonce = new Map<number, number>();
  detailsCharges = new Set<number>();
  loadingReservations = new Set<number>();

  conducteurId = 1; // Olivier - à rendre dynamique plus tard

  constructor(private readonly annonceService: AnnonceService) {}

  extraireVille(lieuComplet: string): string {
    if (!lieuComplet) return '';

    const partieVille = lieuComplet.split('—')[0]?.trim() || '';
    return partieVille.toUpperCase();
  }

  extrairePointRencontre(lieuComplet: string): string {
    if (!lieuComplet) return '';

    const parties = lieuComplet.split('—');

    if (parties.length > 1) {
      return parties[1].trim();
    }

    return lieuComplet;
  }

  ngOnInit(): void {
    this.chargerAnnonces();
  }

  chargerAnnonces(): void {
    this.loading = true;
    this.errorMessage = null;

    this.annonceService.getAnnoncesDuConducteur(this.conducteurId).subscribe({
      next: (data: Annonce[]) => {
        this.annonces = data.map((a) => ({
          id: a.id,
          lieuDepart: a.lieuDepart,
          lieuArrivee: a.lieuArrivee,
          dateHeureDepart: new Date(a.dateHeureDepart),
          nombrePlacesRestantes: a.nombrePlacesRestantes,
          nombrePlacesTotal: a.nombrePlacesTotal,
          prixParPlace: a.prixParPlace,
          description: a.description,
          statut: a.nombrePlacesRestantes === 0 ? 'Complet' : 'Disponible',
        }));

        // Charger le count des réservations pour chaque annonce
        this.annonces.forEach((annonce, index) => {
          this.chargerCountReservations(index);
        });

        this.loading = false;
      },
      error: (err) => {
        console.error('Erreur chargement annonces', err);
        this.errorMessage = 'Impossible de charger les annonces.';
        this.loading = false;
      },
    });
  }

  chargerCountReservations(annonceIndex: number) {
    const annonceId = this.annonces[annonceIndex].id;

    this.annonceService
      .getReservationsEnAttentePourAnnonce(this.conducteurId)
      .subscribe({
        next: (toutesEnAttente) => {
          const countEnAttente = toutesEnAttente.filter(
            (r) => r.annonce.id === annonceId,
          ).length;

          this.annonceService
            .getReservationsAccepteesPourAnnonce(this.conducteurId)
            .subscribe({
              next: (toutesAcceptees) => {
                const countAcceptees = toutesAcceptees.filter(
                  (r) => r.annonce.id === annonceId,
                ).length;
                this.reservationsCountParAnnonce.set(
                  annonceId,
                  countEnAttente + countAcceptees,
                );
              },
            });
        },
      });
  }

  toggleDesc(i: number) {
    if (this.openedDesc.has(i)) {
      this.openedDesc.delete(i);
    } else {
      this.openedDesc.add(i);
    }
  }

  isDescOpen(i: number) {
    return this.openedDesc.has(i);
  }

  toggleReservations(annonceIndex: number) {
    const annonceId = this.annonces[annonceIndex].id;

    if (this.openedReservations.has(annonceIndex)) {
      this.openedReservations.delete(annonceIndex);
    } else {
      this.openedReservations.add(annonceIndex);
      if (!this.detailsCharges.has(annonceId)) {
        this.chargerReservations(annonceIndex);
      }
    }
  }

  isReservationsOpen(i: number) {
    return this.openedReservations.has(i);
  }

  chargerReservations(annonceIndex: number) {
    const annonceId = this.annonces[annonceIndex].id;

    this.loadingReservations.add(annonceId);

    this.annonceService
      .getReservationsEnAttentePourAnnonce(this.conducteurId)
      .subscribe({
        next: (toutesEnAttente) => {
          const enAttente = toutesEnAttente.filter(
            (r) => r.annonce.id === annonceId,
          );

          this.annonceService
            .getReservationsAccepteesPourAnnonce(this.conducteurId)
            .subscribe({
              next: (toutesAcceptees) => {
                const acceptees = toutesAcceptees.filter(
                  (r) => r.annonce.id === annonceId,
                );

                this.reservationsParAnnonce.set(annonceId, {
                  enAttente,
                  acceptees,
                });
                this.detailsCharges.add(annonceId);
                this.loadingReservations.delete(annonceId);
              },
              error: (err) => {
                console.error('Erreur chargement réservations acceptées', err);
                this.loadingReservations.delete(annonceId);
              },
            });
        },
        error: (err) => {
          console.error('Erreur chargement réservations en attente', err);
          this.loadingReservations.delete(annonceId);
        },
      });
  }

  getReservations(annonceId: number) {
    return (
      this.reservationsParAnnonce.get(annonceId) || {
        enAttente: [],
        acceptees: [],
      }
    );
  }

  getTotalReservations(annonceId: number) {
    return this.reservationsCountParAnnonce.get(annonceId) || 0;
  }

  isLoadingReservations(annonceId: number) {
    return this.loadingReservations.has(annonceId);
  }

  getStatutAnnonce(annonce: AnnonceUI): string {
    if (annonce.nombrePlacesRestantes === 0) {
      return 'Complet';
    }
    return 'Disponible';
  }

  accepterReservation(reservationId: number, annonceId: number) {
    this.annonceService
      .accepterReservation(reservationId, this.conducteurId)
      .subscribe({
        next: (reservationAcceptee) => {
          const annonce = this.annonces.find((a) => a.id === annonceId);
          if (annonce) {
            annonce.nombrePlacesRestantes -= reservationAcceptee.nombrePlaces;
          }

          this.detailsCharges.delete(annonceId);
          const annonceIndex = this.annonces.findIndex(
            (a) => a.id === annonceId,
          );
          this.chargerReservations(annonceIndex);
          this.chargerCountReservations(annonceIndex);
        },
        error: (err) => {
          console.error('Erreur acceptation', err);
          alert(err.error?.error || "Erreur lors de l'acceptation");
        },
      });
  }

  refuserReservation(reservationId: number, annonceId: number) {
    if (confirm('Êtes-vous sûr de vouloir refuser cette réservation ?')) {
      this.annonceService
        .refuserReservation(reservationId, this.conducteurId)
        .subscribe({
          next: () => {
            this.detailsCharges.delete(annonceId);
            const annonceIndex = this.annonces.findIndex(
              (a) => a.id === annonceId,
            );
            this.chargerReservations(annonceIndex);
            this.chargerCountReservations(annonceIndex);
          },
          error: (err) => {
            console.error('Erreur refus', err);
            alert(err.error?.error || 'Erreur lors du refus');
          },
        });
    }
  }
}
