package com.covoiturage.backend.exception;

public class CourrielExistantException extends RuntimeException {
    public CourrielExistantException() {
        super("Erreur : un utilisateur avec ce courriel existe déjà.");
    }
}
