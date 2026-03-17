import { Component } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';

@Component({
  selector: 'app-authentification-formulaire-component',
  imports: [MatFormFieldModule, MatInputModule, ReactiveFormsModule, MatButtonModule],
  templateUrl: './authentification-formulaire-component.html',
  styleUrl: './authentification-formulaire-component.css',
})
export class AuthentificationFormulaireComponent {
  authForm: any;

  constructor(private formBuilder: FormBuilder) {}
  ngOnInit() {
  this.authForm = this.formBuilder.group({
      identifiant: ['', Validators.required],
      password: ['', Validators.required]
    });
  }
  
  
  onSubmit() {
    if (this.authForm.valid) {
      const identifiant = this.authForm.get('identifiant')?.value;
      const motDePasse = this.authForm.get('motDePasse')?.value;
      // Handle authentication logic here
    }
  }
  showIdentifiantError(){
    return this.authForm.get('identifiant')?.invalid && this.authForm.get('identifiant')?.touched;
  }

  showPasswordError(){
    return this.authForm.get('password')?.invalid && this.authForm.get('password')?.touched;
  }

}
