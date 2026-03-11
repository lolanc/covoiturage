package com.covoiturage.backend.exception;

public class ChevauchementTrajetsException extends RuntimeException {
    /**
     * Construit une exception signalant un chevauchement d'annonces dans une
     * même plage horaire.
     */
    public ChevauchementTrajetsException() {
        super("Erreur : Vous avez déjà une annonce avec la même date et"
            + " dont l'heure de départ est prévu dans"
            + " la même plage horaire !");
    }

}