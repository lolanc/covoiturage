import { Component, output } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';

export interface UserCredentials {
  identifiant: string;
  motDePasse: string;
}

@Component({
  selector: 'app-authentification-formulaire-component',
  imports: [MatFormFieldModule, MatInputModule, ReactiveFormsModule, MatButtonModule],
  templateUrl: './authentification-formulaire-component.html',
  styleUrl: './authentification-formulaire-component.css',
})

export class AuthentificationFormulaireComponent {
  authForm: any;
  login = output<UserCredentials>();

  constructor(private formBuilder: FormBuilder) {}
  ngOnInit() {
  this.authForm = this.formBuilder.group({
      identifiant: ['', Validators.required],
      motDePasse: ['', Validators.required]
    });
  }
  
  onSubmit() {
    if (this.authForm.valid) {
      const identifiant = this.authForm.get('identifiant')?.value;
      const motDePasse = this.authForm.get('motDePasse')?.value;
      this.login.emit({ identifiant, motDePasse });
    }
  }

  showIdentifiantError(){
    return this.authForm.get('identifiant')?.invalid && this.authForm.get('identifiant')?.touched;
  }

  showPasswordError(){
    return this.authForm.get('motDePasse')?.invalid && this.authForm.get('motDePasse')?.touched;
  }

}
