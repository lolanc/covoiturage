// ========== INTERFACES ENTITÉS BACKEND ==========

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
  nombrePlacesRestantes: number;
  prixParPlace: number;
  dateHeureCreation: string;
  description?: string;
  conducteur: Utilisateur;
}

export interface Reservation {
  idReservation: number;
  annonce: Annonce;
  passager: Utilisateur;
  nombrePlaces: number;
  statut: string;
  dateHeureReservation: string;
  dateHeureDecision?: string;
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

// ========== INTERFACES UI (FRONTEND) ==========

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

export interface PassagerTrajetUI {
  trajetId: number;
  passagerId: number;
  nom: string;
  prenom: string;
  email: string;
  statutTrajet: 'TERMINE' | 'ABSENT' | 'EN_COURS' | 'ANNULE';
  evaluationNote?: number;
  evaluationCommentaire?: string;
  peutEvaluer: boolean;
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
