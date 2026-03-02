package com.covoiturage.backend.exception;

public class LieuxIdentiquesException extends RuntimeException {
    public LieuxIdentiquesException() {
        super("Erreur : Le lieu de départ et le lieu " +
                "d'arrivée ne peuvent pas être les mêmes !");
    }

}
