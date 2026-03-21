import { Component, output } from '@angular/core';
import { Inscription } from '../../models/authentification.model';
import { FormsModule, NgForm } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Car, LucideAngularModule } from 'lucide-angular';

@Component({
  selector: 'app-creer-compte-formulaire-component',
  standalone: true,
  imports: [FormsModule, CommonModule, LucideAngularModule],
  templateUrl: './creer-compte-formulaire-component.html',
  styleUrl: './creer-compte-formulaire-component.css',
})
export class CreerCompteFormulaireComponent {
  readonly icones = {
    car: Car,
  };

  donneesFormulaire = {
    prenom: '',
    nom: '',
    nomUtilisateur: '',
    courriel: '',
    motDePasse: '',
    confirmationMotDePasse: '',
  };
  sinscrire = output<Inscription>();

  soumettreFormulaire(formulaire: NgForm): void {
    if (formulaire.invalid) {
      Object.values(formulaire.controls).forEach((control) => {
        control?.markAsTouched();
        control?.updateValueAndValidity();
      });
      return;
    }

    if (
      this.donneesFormulaire.motDePasse !==
      this.donneesFormulaire.confirmationMotDePasse
    ) {
      formulaire.controls['confirmationMotDePasse']?.setErrors({
        ...formulaire.controls['confirmationMotDePasse']?.errors,
        mismatch: true,
      });
      formulaire.controls['confirmationMotDePasse']?.markAsTouched();

      return;
    }

    const inscription: Inscription = {
      prenom: this.donneesFormulaire.prenom,
      nom: this.donneesFormulaire.nom,
      nomUtilisateur: this.donneesFormulaire.nomUtilisateur,
      courriel: this.donneesFormulaire.courriel,
      motDePasse: this.donneesFormulaire.motDePasse,
    };

    this.sinscrire.emit(inscription);
  }

  reinitialiserFormulaire(formulaire: NgForm): void {
    this.donneesFormulaire = {
      prenom: '',
      nom: '',
      nomUtilisateur: '',
      courriel: '',
      motDePasse: '',
      confirmationMotDePasse: '',
    };

    formulaire.resetForm();
  }
}
