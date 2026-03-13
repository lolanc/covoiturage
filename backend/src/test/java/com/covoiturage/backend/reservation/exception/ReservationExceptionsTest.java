package com.covoiturage.backend.reservation.exception;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ReservationExceptionsTest {

    @Test
    void testReservationNotFoundException() {
        ReservationNotFoundException ex = new ReservationNotFoundException();
        assertEquals("Réservation non trouvée", ex.getMessage());
    }

    @Test
    void testConducteurNonAutoriseException() {
        ConducteurNonAutoriseException ex = new ConducteurNonAutoriseException();
        assertEquals("Vous n'êtes pas le conducteur de cette annonce",
                ex.getMessage());
    }

    @Test
    void testPlacesInsuffisantesException() {
        PlacesInsuffisantesException ex = new PlacesInsuffisantesException();
        assertEquals("Plus assez de places disponibles", ex.getMessage());
    }

    @Test
    void testReservationStatutInvalideException() {
        ReservationStatutInvalideException ex = new ReservationStatutInvalideException();
        assertEquals("Cette réservation n'est plus en attente",
                ex.getMessage());
    }
}
