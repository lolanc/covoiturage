import { Component, inject, OnInit, PLATFORM_ID } from '@angular/core';
import { FooterComponent } from '../../../footer-component/footer-component';
import { LucideAngularModule } from 'lucide-angular';
import { Router } from '@angular/router';
import { isPlatformBrowser } from '@angular/common';

@Component({
  selector: 'app-lien-invalide-component',
  imports: [FooterComponent, LucideAngularModule],
  templateUrl: './lien-invalide-component.html',
  styleUrl: './lien-invalide-component.css',
})
export class LienInvalideComponent implements OnInit {
  private readonly router = inject(Router);
  private readonly IdPlatefrome = inject(PLATFORM_ID);

  ngOnInit(): void {
    if (isPlatformBrowser(this.IdPlatefrome)) {
      const estAutorise = history.state?.autorise;

      if (estAutorise) {
        this.router.navigate(['/rechercher']);
      }
    }
  }
}
