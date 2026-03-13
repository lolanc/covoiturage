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

    /**
     * Construit une nouvelle exception avec un message personnalisé.
     *
     * @param message le message d'erreur
     */
    public TrajetNotFoundException(String message) {
        super(message);
    }
}
