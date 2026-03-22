import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AnnonceService, Reservation } from '../annonce-module';
import { HeaderComponent } from '../../header-component/header-component';
import { RouterModule } from '@angular/router';
import { AuthentificationService, Utilisateur } from '../../authentification/services/authentification.service';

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

type PassagerPresence = {
  id: number;
  nom: string;
  prenom: string;
  present: boolean;
};

@Component({
  selector: 'app-annonce',
  standalone: true,
  imports: [CommonModule, HeaderComponent, FormsModule, RouterModule],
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

  modalPresenceOuverte = false;
  annonceSelectionne: AnnonceUI | null = null;
  passagersPresents: PassagerPresence[] = [];
  trajetsTermines = new Set<number>();

  utilisateur:  Utilisateur | null = null;
  
  get conducteurId(): number {
    return this.utilisateur?.id ?? 0;
  }

  constructor(private readonly annonceService: AnnonceService,
    private readonly authentificationService: AuthentificationService
  ) {}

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
   
    
    this.authentificationService.getUserDetails().subscribe({
      next: (user) => {
        this.utilisateur = user; 
        this.chargerAnnonces();
      },
      error: () => {
        alert('Utilisateur non authentifié');
      }
    })
  }

  isAnnoncePassee(annonce: AnnonceUI): boolean {
    return annonce.dateHeureDepart < new Date();
  }

  trajetDejaTermine(annonceId: number): boolean {
    return this.trajetsTermines.has(annonceId);
  }

  peutTerminerTrajet(annonce: AnnonceUI): boolean {
    return (
      this.isAnnoncePassee(annonce) &&
      this.getReservations(annonce.id).acceptees.length > 0 &&
      !this.trajetDejaTermine(annonce.id)
    );
  }

  ouvrirModalPresence(annonce: AnnonceUI): void {
    const reservations = this.getReservations(annonce.id).acceptees;

    this.annonceSelectionne = annonce;
    this.passagersPresents = reservations.map((r) => ({
      id: r.passager.id,
      nom: r.passager.nom,
      prenom: r.passager.prenom,
      present: true,
    }));

    this.modalPresenceOuverte = true;

    setTimeout(() => {
      const modalElement = document.querySelector(
        '.modalContent',
      ) as HTMLElement;
      if (modalElement) {
        modalElement.focus();
      }
    }, 100);
  }

  fermerModal(): void {
    this.modalPresenceOuverte = false;
    this.annonceSelectionne = null;
    this.passagersPresents = [];
  }

  confirmerPresences(): void {
    if (!this.annonceSelectionne) return;

    const annonceId = this.annonceSelectionne.id;
    const idsPresents = this.passagersPresents
      .filter((p) => p.present)
      .map((p) => p.id);

    this.annonceService
      .terminerTrajetAvecPresences(annonceId, idsPresents)
      .subscribe({
        next: () => {
          this.trajetsTermines.add(annonceId);
          this.fermerModal();
          this.chargerAnnonces();
          alert('Trajet terminé avec succès !');
        },
        error: (err: any) => {
          console.error('Erreur lors de la terminaison du trajet', err);
          alert('Erreur lors de la terminaison du trajet');
        },
      });
  }

  chargerAnnonces(): void {
    this.loading = true;
    this.errorMessage = null;

    if (!this.utilisateur){
      alert("Aucun utilisateur n'est authentifié");
      return;
    }

    this.annonceService.getAnnoncesActives(this.utilisateur.id).subscribe({
      next: (data: any[]) => {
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

        this.annonces.forEach((annonce, index) => {
          this.chargerCountReservations(index);
        });

        this.loading = false;
      },
      error: (err) => {
        console.error(err);
        this.errorMessage = 'Erreur lors du chargement des annonces';
        this.loading = false;
      },
    });
  }

  chargerCountReservations(annonceIndex: number): void {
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

  toggleDesc(i: number): void {
    if (this.openedDesc.has(i)) {
      this.openedDesc.delete(i);
    } else {
      this.openedDesc.add(i);
    }
  }

  isDescOpen(i: number): boolean {
    return this.openedDesc.has(i);
  }

  toggleReservations(annonceIndex: number): void {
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

  isReservationsOpen(i: number): boolean {
    return this.openedReservations.has(i);
  }

  chargerReservations(annonceIndex: number): void {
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

  getTotalReservations(annonceId: number): number {
    return this.reservationsCountParAnnonce.get(annonceId) || 0;
  }

  isLoadingReservations(annonceId: number): boolean {
    return this.loadingReservations.has(annonceId);
  }

  getStatutAnnonce(annonce: AnnonceUI): string {
    if (annonce.nombrePlacesRestantes === 0) {
      return 'Complet';
    }
    return 'Disponible';
  }

  accepterReservation(reservationId: number, annonceId: number): void {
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

  refuserReservation(reservationId: number, annonceId: number): void {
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
