export interface Message {
  id?: number;
  expediteurId?: number;
  destinataireId: number;
  sujet: string;
  contenu: string;
  dateHeureEnvoi?: string;
  lu?: boolean;
}
