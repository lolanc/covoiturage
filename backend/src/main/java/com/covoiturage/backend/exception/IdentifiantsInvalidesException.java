package com.covoiturage.backend.exception;

public class IdentifiantsInvalidesException extends RuntimeException {
    public IdentifiantsInvalidesException() {
        super("Courriel ou mot de passe invalide");
    }
}
