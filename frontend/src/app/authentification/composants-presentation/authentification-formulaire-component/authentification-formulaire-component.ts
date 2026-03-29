import { Component, Input, OnInit, output } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { Car, LucideAngularModule } from 'lucide-angular';
import { CommonModule } from '@angular/common';

export interface UserCredentials {
  courriel: string;
  motDePasse: string;
}

@Component({
  selector: 'app-authentification-formulaire-component',
  imports: [
    MatFormFieldModule,
    MatInputModule,
    ReactiveFormsModule,
    MatButtonModule,
    LucideAngularModule,
    CommonModule,
  ],
  templateUrl: './authentification-formulaire-component.html',
  styleUrl: './authentification-formulaire-component.css',
})
export class AuthentificationFormulaireComponent implements OnInit {
  readonly icones = {
    car: Car,
  };
  authForm!: FormGroup;

  login = output<UserCredentials>();

  @Input() messageErreur: string = '';

  constructor(private readonly formBuilder: FormBuilder) {}

  ngOnInit(): void {
    this.authForm = this.formBuilder.group({
      courriel: ['', [Validators.required, Validators.email]],
      motDePasse: ['', Validators.required],
    });
  }

  onSubmit(): void {
    if (this.authForm.valid) {
      const courriel = this.authForm.get('courriel')?.value;
      const motDePasse = this.authForm.get('motDePasse')?.value;
      this.login.emit({ courriel, motDePasse });
    }
  }

  showIdentifiantError(): boolean {
    const control = this.authForm.get('courriel');
    return !!(control?.invalid && control?.touched);
  }

  showPasswordError(): boolean {
    const control = this.authForm.get('motDePasse');
    return !!(control?.invalid && control?.touched);
  }
}
