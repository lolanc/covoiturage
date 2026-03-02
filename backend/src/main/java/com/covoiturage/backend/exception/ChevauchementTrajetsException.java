package com.covoiturage.backend.exception;

public class ChevauchementTrajetsException extends RuntimeException {
    public ChevauchementTrajetsException() {
        super("Erreur : Vous avez déjà une annonce avec la même date et dont l'heure " +
                "de départ est prévu dans la même plage horaire !");
    }

}