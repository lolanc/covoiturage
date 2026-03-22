import { Component, Input, output } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import {Car,LucideAngularModule} from 'lucide-angular';
import { CommonModule } from '@angular/common';

export interface UserCredentials {
  courriel: string;
  motDePasse: string;
}

@Component({
  selector: 'app-authentification-formulaire-component',
  imports: [MatFormFieldModule, MatInputModule, ReactiveFormsModule
    , MatButtonModule, LucideAngularModule, CommonModule,],
  templateUrl: './authentification-formulaire-component.html',
  styleUrl: './authentification-formulaire-component.css',
})

export class AuthentificationFormulaireComponent {
  readonly icones = {
    car: Car
  };
  authForm: any;
  
  login = output<UserCredentials>();
  
  @Input() messageErreur: string = '';


  constructor(private formBuilder: FormBuilder) {}
  ngOnInit() {
    this.authForm = this.formBuilder.group({
      courriel: ['', [Validators.required, Validators.email]],
      motDePasse: ['', Validators.required]
    });
  }
  
  onSubmit() {
    if (this.authForm.valid) {
      console.log(this.authForm.get('courriel')?.value);
      const courriel = this.authForm.get('courriel')?.value;
      const motDePasse = this.authForm.get('motDePasse')?.value;
      this.login.emit({ courriel, motDePasse });
    }
  }

  showIdentifiantError(){
    return this.authForm.get('courriel')?.invalid && this.authForm
      .get('courriel')?.touched;
  }

  showPasswordError(){
    return this.authForm.get('motDePasse')?.invalid && this.authForm
      .get('motDePasse')?.touched;
  }

}
