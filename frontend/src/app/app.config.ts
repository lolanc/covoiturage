import { ApplicationConfig, importProvidersFrom, LOCALE_ID } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withFetch } from '@angular/common/http';
import { registerLocaleData } from '@angular/common';
import localeFrCa from '@angular/common/locales/fr-CA';
import { LucideAngularModule, MapPin, Calendar, Plus, Minus, Check } from 'lucide-angular';

import { routes } from './app.routes';

registerLocaleData(localeFrCa);

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withFetch()),
    { provide: LOCALE_ID, useValue: 'fr-CA' },
    importProvidersFrom(
      LucideAngularModule.pick({ MapPin, Calendar, Plus, Minus, Check })
    )
  ],
};
