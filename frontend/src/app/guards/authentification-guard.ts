import { ActivatedRouteSnapshot, CanActivateFn, Router, RouterStateSnapshot } from '@angular/router';
import { AuthentificationService } from '../authentification/services/authentification.service';
import { inject } from '@angular/core';

export const authentificationGuard: CanActivateFn = (
  route : ActivatedRouteSnapshot,
  state : RouterStateSnapshot) => {
  return inject(AuthentificationService).estConnecte() ?
    true : inject(Router).parseUrl('/') ;
};
