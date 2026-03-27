package com.covoiturage.backend.exception;

public class UtilisateurNonTrouveException extends RuntimeException {
    public UtilisateurNonTrouveException(String email) {
        super("Utilisateur non trouvé : " + email);
    }
}
