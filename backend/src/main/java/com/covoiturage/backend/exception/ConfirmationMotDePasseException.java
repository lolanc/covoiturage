package com.covoiturage.backend.exception;

public class ConfirmationMotDePasseException extends RuntimeException {

    public ConfirmationMotDePasseException() {
        super(
            "Erreur: les mots de passe saisis ne correspondent pas.");
    }
}
