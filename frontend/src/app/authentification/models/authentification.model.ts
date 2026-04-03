export interface Inscription {
  prenom: string;
  nom: string;
  nomUtilisateur: string;
  courriel: string;
  motDePasse: string;
}
export interface Connexion {
  courriel: string;
  motDePasse: string;
}

export interface Reinitialisation {
  courriel: string;
}

export interface ReinitialisationMdp {
  nouveauMotDePasse: string;
  confirmationMotDePasse: string;
}
