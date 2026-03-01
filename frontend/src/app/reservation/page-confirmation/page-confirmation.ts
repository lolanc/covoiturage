import { Component } from '@angular/core';
import { Router } from '@angular/router'

@Component({
  selector: 'app-page-confirmation',
  imports: [],
  templateUrl: './page-confirmation.html',
  styleUrl: './page-confirmation.css',
})
export class PageConfirmation {
nomConducteur: any;
  constructor(private router: Router){

  }

  goToHome() {
  this.router.navigate(['/annonces']);
  }
}
