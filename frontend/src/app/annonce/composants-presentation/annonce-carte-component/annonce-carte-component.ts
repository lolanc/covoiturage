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



  isDescOpen: boolean = false;
  

  toggleDesc() {
    this.isDescOpen = !this.isDescOpen;
  }

  getStatutAnnonce(a: any): string {
    // Ta logique de statut ici
    return a?.nombrePlacesRestantes > 0 ? 'Disponible' : 'Complet';
  }

  
}