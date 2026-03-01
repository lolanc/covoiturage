package com.covoiturage.backend.reservation.exception;

/**
 * Exception levée lorsqu'une tentative de réservation échoue en raison
 * d'un nombre insuffisant de places disponibles dans l'annonce de covoiturage.
 * 
 * Cette exception métier est déclenchée lorsqu'un passager tente de réserver
 * plus de places qu'il n'en reste disponibles, ou lorsqu'une réservation
 * est tentée sur une annonce complète. Elle garantit l'intégrité des données
 * en empêchant les réservations excessives.
 * 
 */
public class PlacesInsuffisantesException extends RuntimeException {

    private static final String MESSAGE =
            "Plus assez de places disponibles";

    public PlacesInsuffisantesException() {
        super(MESSAGE);
    }
}