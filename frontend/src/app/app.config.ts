import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';

import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import { LOCALE_ID } from '@angular/core';

import { routes } from './app.routes';

registerLocaleData(localeFr);

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),

    // Force la langue FR pour DatePipe, monnaie, etc.
    { provide: LOCALE_ID, useValue: 'fr-CA' }, // ou 'fr'
  ],
};
