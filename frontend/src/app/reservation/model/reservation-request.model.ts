export interface ReservationRequest {
  idAnnonce: number;
  utilisateurId: number;
  nombrePlaces: number; 
}

export interface Reservation {
  id: number;
  idAnnonce: number;
  utilisateurId: number;
  nombrePlaces: number;
  status: string; 
}