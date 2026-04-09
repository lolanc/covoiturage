import { RenderMode, ServerRoute } from '@angular/ssr';

export const serverRoutes: ServerRoute[] = [
  {
    path: 'reservation-confirmation/:id',
    renderMode: RenderMode.Client,
  },
  {
    path: 'modifier-annonce/:id',
    renderMode: RenderMode.Client,
  },

  {
    path: 'gerer-annonce/:id',
    renderMode: RenderMode.Client,
  },

  {
    path: 'messagerie/reservation/:reservationId',
    renderMode: RenderMode.Client,
  },

  {
    
    path: '**',
    renderMode: RenderMode.Prerender,
  },
];
