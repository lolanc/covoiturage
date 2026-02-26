package com.covoiturage.backend.reservation.exception;

public class ReservationStatutInvalideException extends RuntimeException {

    private static final String MESSAGE =
            "Cette réservation n'est plus en attente";

    public ReservationStatutInvalideException() {
        super(MESSAGE);
    }
}