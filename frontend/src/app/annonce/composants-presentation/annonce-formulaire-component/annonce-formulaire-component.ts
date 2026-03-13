import { Component, Input, output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { LucideAngularModule } from 'lucide-angular';
import { Annonce, PublicationAnnonce } from '../../models/annonce.model';

@Component({
  selector: 'app-annonce-formulaire-component',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  templateUrl: './annonce-formulaire-component.html',
  styleUrls: ['./annonce-formulaire-component.css'],
})
export class AnnonceFormulaireComponent {
  publier = output<PublicationAnnonce>();
  dateMinimale: string = new Date().toISOString().split('T')[0];
  @Input() suggestionsLieux: any = { type: '', donnees: [] };
  chercherLieu = output<{ type: string; requete: string }>();
  private formulaireCourant?: NgForm;

  donneesFormulaire = {
    prenom: '',
    nom: '',
    depart: '',
    arrivee: '',
    date: '',
    heure: '',
    nombrePlaces: 1,
    prix: 0,
    description: null,
  };

  incrementerNbrPlaces(): void {
    if (this.donneesFormulaire.nombrePlaces < 10) {
      this.donneesFormulaire.nombrePlaces++;
    }
  }

  decrementerNbrPlaces(): void {
    if (this.donneesFormulaire.nombrePlaces > 1) {
      this.donneesFormulaire.nombrePlaces--;
    }
  }

  private formatterDateHeure(date: string, heure: string): string {
    const heureAvecSecondes = heure.length === 5 ? `${heure}:00` : heure;
    return `${date}T${heureAvecSecondes}`;
  }

  publierAnnonce(form: NgForm): void {
    this.formulaireCourant = form;
    if (form.invalid) {
      Object.values(form.controls).forEach((control) => {
        control?.markAsTouched();
        control?.updateValueAndValidity();
      });
      return;
    }

    const annonce: Annonce = {
      lieuDepart: this.donneesFormulaire.depart.trim(),
      lieuArrivee: this.donneesFormulaire.arrivee.trim(),
      dateHeureDepart: this.formatterDateHeure(
        this.donneesFormulaire.date,
        this.donneesFormulaire.heure,
      ),
      nombrePlacesTotal: Number(this.donneesFormulaire.nombrePlaces),
      prixParPlace: Number(this.donneesFormulaire.prix ?? 0),
      description: this.donneesFormulaire.description ?? null,
    };

    const publication: PublicationAnnonce = {
      annonce,
      prenomConducteur: this.donneesFormulaire.prenom.trim(),
      nomConducteur: this.donneesFormulaire.nom.trim(),
    };

    this.publier.emit(publication);
  }

  reinitialiserFormulaire(form?: NgForm): void {
    this.donneesFormulaire = {
      prenom: '',
      nom: '',
      depart: '',
      arrivee: '',
      date: '',
      heure: '',
      nombrePlaces: 1,
      prix: 0,
      description: null,
    };

    (form ?? this.formulaireCourant)?.resetForm(this.donneesFormulaire);
  }

  onSaisie(type: 'depart' | 'arrivee', valeur: string): void {
    this.chercherLieu.emit({ type, requete: valeur });
  }

  selectionnerSuggestion(type: 'depart' | 'arrivee', suggestion: any): void {
    const proprietesLieu = suggestion.properties;
    const estPrecis =
      proprietesLieu.street ||
      proprietesLieu.type === 'street' ||
      proprietesLieu.type === 'house';
    let adresseConstruite = '';

    if (proprietesLieu.housenumber) {
      adresseConstruite += proprietesLieu.housenumber + ' ';
    }

    if (proprietesLieu.street) {
      adresseConstruite += proprietesLieu.street;
    } else if (proprietesLieu.name) {
      adresseConstruite += proprietesLieu.name;
    }

    if (!estPrecis) {
      alert('Veuillez choisir une adresse plus précise.');
      return;
    }

    const resultatFinal = `${adresseConstruite}, ${proprietesLieu.city}`;

    if (type === 'depart') {
      this.donneesFormulaire.depart = resultatFinal;
    } else {
      this.donneesFormulaire.arrivee = resultatFinal;
    }

    this.suggestionsLieux = { type: '', donnees: [] };
  }
}
