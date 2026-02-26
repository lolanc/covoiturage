package com.covoiturage.backend.reservation.exception;

public class ConducteurNonAutoriseException extends RuntimeException {

    private static final String MESSAGE =
            "Vous n'êtes pas le conducteur de cette annonce";

    public ConducteurNonAutoriseException() {
        super(MESSAGE);
    }
}