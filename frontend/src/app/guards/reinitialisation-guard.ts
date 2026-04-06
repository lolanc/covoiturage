import { CanActivateFn, Router } from '@angular/router';
import { AuthentificationService } from '../authentification/services/authentification.service';
import { inject } from '@angular/core';
import { map } from 'rxjs';

export const reinitialisationGuard: CanActivateFn = (route, state) => {
  const authentificationService = inject(AuthentificationService);
  const router = inject(Router);
  const token = route.queryParamMap.get('token');

  console.log('Arrivée dans le guard de réinitialisation. Token:', token);

  return authentificationService
    .verifierValiditeTokenReinitialisation(token)
    .pipe(
      map((estValide) => {
        if (estValide) {
          return true;
        } else {
          return router.createUrlTree(['/lien-invalide'], {
            queryParams: { erreur: 'true' },
          });
        }
      }),
    );
};
