export interface Messagerie {
  id?: number;
  reservation:{
    idReservation: number;
  };
  conducteur:{
    id: number;
  };
  passager:{
    id: number;
  };
  active: boolean;
}
