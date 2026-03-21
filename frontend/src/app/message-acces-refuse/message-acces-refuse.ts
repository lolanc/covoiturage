import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { MatDialogRef } from '@angular/material/dialog';
import { LucideAngularModule } from 'lucide-angular';

@Component({
  selector: 'message-acces-refuse',
  standalone: true,
  imports: [LucideAngularModule],
  templateUrl: './message-acces-refuse.html',
  styleUrl: './message-acces-refuse.css',
})
export class MessageAccesRefuseComponent {
  constructor(
    public dialogRef: MatDialogRef<MessageAccesRefuseComponent>,
    private readonly router: Router,
  ) {}

  fermer() {
    this.dialogRef.close();
  }

  retourAccueil() {
    this.fermer();
    this.router.navigate(['/']);
  }

  allerInscription() {
    this.fermer();
    this.router.navigate(['/inscription']);
  }

  allerConnexion() {
    this.fermer();
    this.router.navigate(['/connexion']);
  }
}
