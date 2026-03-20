export interface Annonce {
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: string;
  nombrePlacesTotal: number;
  prixParPlace: number;
  description?: string | null;
}
