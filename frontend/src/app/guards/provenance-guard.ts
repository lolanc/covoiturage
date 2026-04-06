import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

export const provenanceGuard: CanActivateFn = (route, state) => {
  const router = inject(Router);
  const estAutorise = route.queryParamMap.get('erreur') === 'true';

  if (estAutorise) {
    console.log('Accès autorisé à la page de lien invalide.');
    return true;
  }

  return router.createUrlTree(['/rechercher']);
};
