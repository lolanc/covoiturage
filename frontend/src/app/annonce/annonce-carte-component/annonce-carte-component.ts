import { Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common'


@Component({
  selector: 'app-annonce-carte-component',
  imports: [CommonModule],
  templateUrl: './annonce-carte-component.html',
  styleUrl: './annonce-carte-component.css',
})
export class AnnonceCarteComponent {
  @Input() annonce: any;
  @Input() reservationsData: any = { enAttente: [], acceptees: [] };
  @Input() loadingReservations: boolean = false;

  @Output() onAccept = new EventEmitter<{resId: number, annonceId: number}>();
  @Output() onRefuse = new EventEmitter<{resId: number, annonceId: number}>();
  @Output() onToggleReservations = new EventEmitter<number>();

  isDescOpen: boolean = false;
  isReservationsOpen: boolean = false;

  toggleDesc() {
    this.isDescOpen = !this.isDescOpen;
  }

  toggleReservations() {
    this.isReservationsOpen = !this.isReservationsOpen;
    if (this.isReservationsOpen) {
      this.onToggleReservations.emit(this.annonce.id);
    }
  }

  getStatutAnnonce(a: any): string {
    // Ta logique de statut ici
    return a.nombrePlacesRestantes > 0 ? 'Disponible' : 'Complet';
  }

  getTotalReservations(): number {
    return this.reservationsData.enAttente.length + this.reservationsData.acceptees.length;
  }

  accepter(resId: number) {
    this.onAccept.emit({ resId, annonceId: this.annonce.id });
  }

  refuser(resId: number) {
    this.onRefuse.emit({ resId, annonceId: this.annonce.id });
  }
}
