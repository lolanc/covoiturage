export interface Message {
  id?: number;
  messagerieId?: number;
  expediteurId: number;
  contenu: string;
  dateHeureEnvoi?: string;
  lu?: boolean;
}
