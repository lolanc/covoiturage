package com.covoiturage.backend.reservation.exception;

public class PlacesInsuffisantesException extends RuntimeException {

    private static final String MESSAGE =
            "Plus assez de places disponibles";

    public PlacesInsuffisantesException() {
        super(MESSAGE);
    }
}