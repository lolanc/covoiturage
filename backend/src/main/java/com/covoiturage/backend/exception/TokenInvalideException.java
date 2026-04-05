package com.covoiturage.backend.exception;

public class TokenInvalideException extends RuntimeException {
    public TokenInvalideException() {
        super(
            "Erreur: le lien de réinitialisation est invalide ou a expiré. Veuillez demander un nouveau lien.");
    }
}
