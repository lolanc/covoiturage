package com.covoiturage.backend.exception;

/**
 * Exception levée lorsqu'une date de départ est dans le passé.
 */
public class DatePasseeException extends RuntimeException {
    
    public DatePasseeException() {
        super("La date et l'heure de départ doivent être dans le futur.");
    }
    
    public DatePasseeException(String message) {
        super(message);
    }
}