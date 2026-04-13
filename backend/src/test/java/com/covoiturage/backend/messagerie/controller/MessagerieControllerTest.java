package com.covoiturage.backend.messagerie.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.covoiturage.backend.messagerie.model.Message;
import com.covoiturage.backend.messagerie.model.Messagerie;
import com.covoiturage.backend.messagerie.service.MessagerieService;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.service.ReservationService;
import com.covoiturage.backend.messagerie.controller.MessagerieController;

class MessagerieControllerTest {

    private MessagerieService messagerieService;
    private ReservationService reservationService;
    private MessagerieController messagerieController;

    @BeforeEach
    void setUp() {
        messagerieService = mock(MessagerieService.class);
        reservationService = mock(ReservationService.class);
        messagerieController = new MessagerieController(
                messagerieService,
                reservationService);
    }

    @Test
    void testGetMessageriesConducteur() {
        Reservation reservation = new Reservation();
        List<Reservation> reservations = List.of(reservation);

        when(reservationService.getReservationsAcceptees(1L))
                .thenReturn(reservations);

        ResponseEntity<List<Reservation>> response = messagerieController.getMessageriesConducteur(1L);

        assertEquals(200, response.getStatusCode().value());
        assertSame(reservations, response.getBody());
    }

    @Test
    void testGetMessagerieParReservation() {
        Messagerie messagerie = new Messagerie();

        when(messagerieService.obtenirMessagerieParReservation(10L))
                .thenReturn(messagerie);

        ResponseEntity<Messagerie> response = messagerieController.getMessagerieParReservation(10L);

        assertEquals(200, response.getStatusCode().value());
        assertSame(messagerie, response.getBody());
    }

    @Test
    void testGetMessagesParMessagerie() {
        Message message = new Message();
        List<Message> messages = List.of(message);

        when(messagerieService.obtenirMessagesParMessagerie(1L))
                .thenReturn(messages);

        ResponseEntity<List<Message>> response = messagerieController.getMessagesParMessagerie(1L);

        assertEquals(200, response.getStatusCode().value());
        assertSame(messages, response.getBody());
    }

    @Test
    void testEnvoyerMessageSucces() {
        Message message = new Message();
        Map<String, String> body = new HashMap<>();
        body.put("contenu", "Bonjour");
        body.put("utilisateurId", "1");

        when(messagerieService.envoyerMessage(1L, 1L, "Bonjour"))
                .thenReturn(message);

        ResponseEntity<?> response = messagerieController.envoyerMessage(1L, body);

        assertEquals(200, response.getStatusCode().value());
        assertSame(message, response.getBody());
    }

    @Test
    void testEnvoyerMessageUtilisateurIdManquant() {
        Map<String, String> body = new HashMap<>();
        body.put("contenu", "Bonjour");

        ResponseEntity<?> response = messagerieController.envoyerMessage(1L, body);

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void testEnvoyerMessageUtilisateurIdVide() {
        Map<String, String> body = new HashMap<>();
        body.put("contenu", "Bonjour");
        body.put("utilisateurId", "   ");

        ResponseEntity<?> response = messagerieController.envoyerMessage(1L, body);

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void testEnvoyerMessageUtilisateurIdInvalide() {
        Map<String, String> body = new HashMap<>();
        body.put("contenu", "Bonjour");
        body.put("utilisateurId", "abc");

        ResponseEntity<?> response = messagerieController.envoyerMessage(1L, body);

        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void testEnvoyerMessageRuntimeException() {
        Map<String, String> body = new HashMap<>();
        body.put("contenu", "Bonjour");
        body.put("utilisateurId", "1");

        when(messagerieService.envoyerMessage(anyLong(), anyLong(), anyString()))
                .thenThrow(new RuntimeException("Erreur test"));

        ResponseEntity<?> response = messagerieController.envoyerMessage(1L, body);

        assertEquals(400, response.getStatusCode().value());
    }
}