import {
  ApplicationConfig,
  importProvidersFrom,
  LOCALE_ID,
  provideBrowserGlobalErrorListeners,
  provideZoneChangeDetection,
} from '@angular/core';
import { provideRouter } from '@angular/router';
import {
  HTTP_INTERCEPTORS,
  provideHttpClient,
  withFetch,
  withInterceptorsFromDi,
} from '@angular/common/http';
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
  Send,
  Mail,
  Lock,
  Info,
} from 'lucide-angular';
import {
  provideClientHydration,
  withEventReplay,
} from '@angular/platform-browser';
import { MatDialogModule } from '@angular/material/dialog';
import { routes } from './app.routes';
import { IntercepteurRequete } from './authentification/intercepteur/intercepteur-requete';

registerLocaleData(localeFrCa);

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withFetch(), withInterceptorsFromDi()),
    {
      provide: HTTP_INTERCEPTORS,
      useClass: IntercepteurRequete,
      multi: true,
    },
    provideClientHydration(withEventReplay()),
    provideBrowserGlobalErrorListeners(),
    provideZoneChangeDetection({ eventCoalescing: true }),
    { provide: LOCALE_ID, useValue: 'fr-CA' },
    importProvidersFrom(
      MatDialogModule,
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
        Send,
        Mail,
        Lock,
        Info,
      }),
    ),
  ],
};
