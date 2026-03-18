package com.covoiturage.backend.trajet.exception;

/**
 * Exception levée lorsqu'un trajet demandé n'existe pas.
 */
public class TrajetNotFoundException extends RuntimeException {

    private static final String MESSAGE = "Trajet non trouvé";

    /**
     * Construit une nouvelle exception TrajetNotFoundException.
     */
    public TrajetNotFoundException() {
        super(MESSAGE);
    }

}
