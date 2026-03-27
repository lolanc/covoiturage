package com.covoiturage.backend.reservation.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ReservationExceptionsTest {

    private static final String MSG_RESERVATION_NON_TROUVEE = "Réservation non trouvée";
    private static final String MSG_CONDUCTEUR_NON_AUTORISE = "Vous n'êtes pas le conducteur de cette annonce";
    private static final String MSG_PLACES_INSUFFISANTES = "Plus assez de places disponibles";
    private static final String MSG_STATUT_INVALIDE = "Cette réservation n'est plus en attente";

    @Test
    void reservationNotFoundExceptionRetourneMessageAttendu() {
        ReservationNotFoundException ex = new ReservationNotFoundException();
        assertEquals(MSG_RESERVATION_NON_TROUVEE, ex.getMessage());
    }

    @Test
    void conducteurNonAutoriseExceptionRetourneMessageAttendu() {
        ConducteurNonAutoriseException ex = new ConducteurNonAutoriseException();
        assertEquals(MSG_CONDUCTEUR_NON_AUTORISE, ex.getMessage());
    }

    @Test
    void placesInsuffisantesExceptionRetourneMessageAttendu() {
        PlacesInsuffisantesException ex = new PlacesInsuffisantesException();
        assertEquals(MSG_PLACES_INSUFFISANTES, ex.getMessage());
    }

    @Test
    void reservationStatutInvalideExceptionRetourneMessageAttendu() {
        ReservationStatutInvalideException ex = new ReservationStatutInvalideException();
        assertEquals(MSG_STATUT_INVALIDE, ex.getMessage());
    }
}
