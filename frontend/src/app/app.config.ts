import {
  ApplicationConfig,
  importProvidersFrom,
  LOCALE_ID,
  provideBrowserGlobalErrorListeners,
  provideZoneChangeDetection,
} from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withFetch } from '@angular/common/http';
import { registerLocaleData } from '@angular/common';
import localeFrCa from '@angular/common/locales/fr-CA';
import {
  LucideAngularModule,
  MapPin,
  Calendar,
  Plus,
  Minus,
  Check,
  Car,
  ChevronDown,
  CirclePlus,
  LayoutDashboard,
  LayoutGrid,
  Search,
  History,
  Clock,
  User,
  LogIn,
  LogOut,
  X,
} from 'lucide-angular';
import {
  provideClientHydration,
  withEventReplay,
} from '@angular/platform-browser';
import { routes } from './app.routes';

registerLocaleData(localeFrCa);

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(),
    provideHttpClient(withFetch()),
    provideClientHydration(withEventReplay()),
    provideBrowserGlobalErrorListeners(),
    provideZoneChangeDetection({ eventCoalescing: true }),
    { provide: LOCALE_ID, useValue: 'fr-CA' },
    importProvidersFrom(
      LucideAngularModule.pick({
        MapPin,
        Calendar,
        Plus,
        Minus,
        Check,
        Car,
        ChevronDown,
        CirclePlus,
        LayoutDashboard,
        LayoutGrid,
        Search,
        History,
        Clock,
        User,
        LogIn,
        LogOut,
        X,
      }),
    ),
  ],
};
