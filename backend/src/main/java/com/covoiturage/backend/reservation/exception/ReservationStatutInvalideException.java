package com.covoiturage.backend.reservation.exception;

/**
 * Exception levée lorsqu'une opération est tentée sur une réservation dont le
 * statut ne permet pas cette action.
 * 
 * Cette exception métier est utilisée dans les cas où une réservation a déjà
 * été acceptée, refusée ou annulée, et qu'une action nécessitant un statut "en
 * attente" est tentée (par exemple : accepter une réservation déjà acceptée,
 * refuser une réservation déjà traitée). Elle garantit la cohérence du flux de
 * traitement des réservations.
 * 
 */
public class ReservationStatutInvalideException extends RuntimeException {

    private static final String MESSAGE = "Cette réservation "
        + "n'est plus en attente";

    public ReservationStatutInvalideException() {
        super(MESSAGE);
    }
}