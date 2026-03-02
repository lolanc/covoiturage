package com.covoiturage.backend.exception;

/**
 * Représente le corps d'une réponse d'erreur renvoyée à l'API.
 *
 * @param message message d'erreur exposé au client
 */
public record ErreurReponse(String message) {
}
