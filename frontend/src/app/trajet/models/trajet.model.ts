// ========== INTERFACES POUR L'HISTORIQUE GROUPÉ PAR ANNONCE ==========

export interface PassagerTrajetDTO {
  trajetId: number;
  passagerId: number;
  nom: string;
  prenom: string;
  email: string;
  statutTrajet: 'TERMINE' | 'ABSENT';
  evaluationNote?: number;
  evaluationCommentaire?: string;
}

export interface AnnonceHistoriqueDTO {
  annonceId: number;
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: string;
  nombrePlacesTotal: number;
  prixParPlace: number;
  description?: string;
  passagers: PassagerTrajetDTO[];
}

export interface AnnonceHistoriqueUI {
  annonceId: number;
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: Date;
  nombrePlacesTotal: number;
  prixParPlace: number;
  description?: string;
  passagers: PassagerTrajetUI[];
}

export interface PassagerTrajetUI {
  trajetId: number;
  passagerId: number;
  nom: string;
  prenom: string;
  email: string;
  statutTrajet: 'TERMINE' | 'ABSENT';
  evaluationNote?: number;
  evaluationCommentaire?: string;
  peutEvaluer: boolean;
}

export interface Utilisateur {
  id: number;
  nom: string;
  prenom: string;
  email: string;
}

export interface Annonce {
  id: number;
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: string;
  nombrePlacesTotal: number;
  prixParPlace: number;
  conducteur: Utilisateur;
}

export interface Reservation {
  idReservation: number;
  annonce: Annonce;
  passager: Utilisateur;
  nombrePlaces: number;
}

export interface Trajet {
  id: number;
  reservationAcceptee: Reservation;
  statutTrajet: 'TERMINE' | 'ABSENT' | 'EN_COURS' | 'ANNULE';
  evaluationNoteConducteur?: number;
  evaluationCommentaireConducteur?: string;
  evaluationNotePassager?: number;
  evaluationCommentairePassager?: string;
}

export interface TrajetUI {
  id: number;
  lieuDepart: string;
  lieuArrivee: string;
  dateHeureDepart: Date;
  statutTrajet: string;
  role: 'conducteur' | 'passager';
  autrePersonne: {
    nom: string;
    prenom: string;
  };
  evaluationNote?: number;
  evaluationCommentaire?: string;
  peutEvaluer: boolean;
}
