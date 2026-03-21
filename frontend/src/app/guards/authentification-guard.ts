import {
  ActivatedRouteSnapshot,
  CanActivateFn,
  Router,
  RouterStateSnapshot,
} from '@angular/router';
import { AuthentificationService } from '../authentification/services/authentification.service';
import { inject, PLATFORM_ID } from '@angular/core';
import { MatDialog } from '@angular/material/dialog';
import { isPlatformBrowser } from '@angular/common';
import { MessageAccesRefuseComponent } from '../message-acces-refuse/message-acces-refuse';

export const authentificationGuard: CanActivateFn = (
  route: ActivatedRouteSnapshot,
  state: RouterStateSnapshot,
) => {
  const authentificationService = inject(AuthentificationService);

  if (authentificationService.estConnecte()) {
    return true;
  }

  const router = inject(Router);
  const idPlateforme = inject(PLATFORM_ID);

  if (isPlatformBrowser(idPlateforme)) {
    const dialog = inject(MatDialog);
    const dejaOuverte = dialog.openDialogs.some(
      (dialogRef) =>
        dialogRef.componentInstance instanceof MessageAccesRefuseComponent,
    );

    if (!dejaOuverte) {
      dialog.open(MessageAccesRefuseComponent, {
        disableClose: false,
        autoFocus: false,
        panelClass: 'acces-refuse-panneau',
        backdropClass: 'acces-refuse-fond',
      });
    }
  }

  return router.parseUrl('/');
};
