package com.covoiturage.backend.exception;

public class TokenInvalideException extends RuntimeException {
    public TokenInvalideException() {
        super("Erreur: le token de réinitialisation est invalide ou a expiré.");
    }
}
