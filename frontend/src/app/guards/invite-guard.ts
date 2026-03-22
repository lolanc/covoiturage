import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthentificationService } from '../authentification/services/authentification.service';

export const inviteGuard: CanActivateFn = () => {
  const authentificationService = inject(AuthentificationService);
  const router = inject(Router);

  if (!authentificationService.estConnecte()) {
    return true;
  }
  return router.createUrlTree(['/rechercher']);
};
