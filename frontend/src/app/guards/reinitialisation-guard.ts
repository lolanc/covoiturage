import { CanActivateFn, NavigationExtras, Router } from '@angular/router';
import { AuthentificationService } from '../authentification/services/authentification.service';
import { inject } from '@angular/core';
import { map } from 'rxjs';

export const reinitialisationGuard: CanActivateFn = (route, state) => {
  const authentificationService = inject(AuthentificationService);
  const router = inject(Router);
  const token = route.queryParamMap.get('token');

  if (authentificationService.estConnecte()) {
    return router.createUrlTree(['/rechercher']);
  }

  const navigationExtras: NavigationExtras = {
    state: { autorise: true },
  };

  return authentificationService
    .verifierValiditeTokenReinitialisation(token)
    .pipe(
      map((estValide) => {
        if (estValide) {
          return true;
        } else {
          return router.createUrlTree(['/lien-invalide'], navigationExtras);
        }
      }),
    );
};
