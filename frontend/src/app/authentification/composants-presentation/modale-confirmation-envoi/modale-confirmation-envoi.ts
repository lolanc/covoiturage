import { Component, Inject } from '@angular/core';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { Router } from '@angular/router';
import { LucideAngularModule } from 'lucide-angular';

@Component({
  selector: 'app-modale-confirmation-envoi',
  standalone: true,
  imports: [LucideAngularModule],
  templateUrl: './modale-confirmation-envoi.html',
  styleUrl: './modale-confirmation-envoi.css',
})
export class ModaleConfirmationEnvoi {
  constructor(
    public dialogRef: MatDialogRef<ModaleConfirmationEnvoi>,
    @Inject(MAT_DIALOG_DATA) public data: { courriel: string },
    private readonly router: Router,
  ) {}

  fermer() {
    this.dialogRef.close();
  }
}
