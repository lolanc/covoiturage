package com.covoiturage.backend.exception;

public class NomUtilisateurExistantException extends RuntimeException {
    public NomUtilisateurExistantException() {
        super("Erreur : Ce nom d'utilisateur est déjà utilisé.");
    }

}
