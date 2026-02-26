package com.covoiturage.backend.reservation.exception;

public class ReservationNotFoundException extends RuntimeException {

    private static final String MESSAGE = "Réservation non trouvée";

    public ReservationNotFoundException() {
        super(MESSAGE);
    }
}