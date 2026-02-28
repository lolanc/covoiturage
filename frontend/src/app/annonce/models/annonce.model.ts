export interface Annonce {
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: string;
  nombrePlacesTotal: number;
  prixParPlace: number;
  description?: string | null;
}

export interface PublicationAnnonce {
  annonce: Annonce;
  prenomConducteur: string;
  nomConducteur: string;
}
