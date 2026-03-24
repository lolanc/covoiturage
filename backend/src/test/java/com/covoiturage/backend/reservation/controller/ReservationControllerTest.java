package com.covoiturage.backend.reservation.controller;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.reservation.exception.ReservationNotFoundException;
import com.covoiturage.backend.reservation.exception.ConducteurNonAutoriseException;
import com.covoiturage.backend.reservation.exception.PlacesInsuffisantesException;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.service.ReservationService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private ReservationService reservationService;

        private Reservation reservation;

        // ========== CONSTANTES ==========
        private static final String MONTREAL = "Montréal";
        private static final String QUEBEC = "Québec";
        private static final String STATUT_EN_ATTENTE = "EN ATTENTE";
        private static final String STATUT_ACCEPTEE = "ACCEPTEE";
        private static final String STATUT_REFUSEE = "REFUSEE";
        private static final String JSON_STATUT = "$.statut";
        private static final String JSON_ERROR = "$.error";
        private static final String JSON_ID_RESERVATION = "$.idReservation";
        private static final String JSON_NOMBRE_PLACES = "$.nombrePlaces";
        private static final String PARAM_CONDUCTEUR_ID = "conducteurId";
        private static final String URL_ACCEPTER = "/api/reservations/1/accepter";
        private static final String URL_REFUSER = "/api/reservations/1/refuser";
        private static final Long ID_CONDUCTEUR = 1L;
        private static final Long ID_PASSAGER = 2L;
        private static final Long ID_ANNONCE = 1L;
        private static final Long ID_RESERVATION = 1L;
        private static final int DEUX_PLACES = 2;
        private static final int TROIS_PLACES = 3;
        private static final int QUATRE_PLACES = 4;
        private static final double PRIX_25 = 25.0;

        @BeforeEach
        void setUp() {
                // Créer le conducteur
                Utilisateur conducteur = new Utilisateur("Jean", "Dupont",
                        "jean@example.com");
                conducteur.setId(ID_CONDUCTEUR);

                // Créer le passager
                Utilisateur passager = new Utilisateur("Marie", "Martin",
                        "marie@example.com");
                passager.setId(ID_PASSAGER);
                // Créer l'annonce avec le constructeur
                Annonce annonce = new Annonce(MONTREAL, QUEBEC,
                        LocalDateTime.now().plusDays(1), QUATRE_PLACES, PRIX_25,
                        null);

                // Utiliser les setters publics
                annonce.setId(ID_ANNONCE);
                annonce.setConducteur(conducteur);
                annonce.setNombrePlacesRestantes(TROIS_PLACES);
                annonce.setDateHeureCreation(LocalDateTime.now());

                // Créer la réservation
                reservation = new Reservation();
                reservation.setIdReservation(ID_RESERVATION);
                reservation.setAnnonce(annonce);
                reservation.setPassager(passager);
                reservation.setStatut(STATUT_EN_ATTENTE);
                reservation.setNombrePlaces(DEUX_PLACES);
                reservation.setDateHeureReservation(LocalDateTime.now());
        }

        // ========== TESTS GET - DÉTAILS RÉSERVATION ==========

        @Test
        void testAfficherDetailsReservationExiste() throws Exception {
                when(reservationService.obtenirReservationParId(ID_RESERVATION))
                        .thenReturn(Optional.of(reservation));

                mockMvc.perform(get("/api/reservations/1"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath(JSON_ID_RESERVATION).value(1))
                        .andExpect(
                                jsonPath(JSON_STATUT).value(STATUT_EN_ATTENTE));
        }

        @Test
        void testAfficherDetailsReservationInexistante() throws Exception {
                when(reservationService.obtenirReservationParId(999L))
                        .thenReturn(Optional.empty());

                mockMvc.perform(get("/api/reservations/999"))
                        .andExpect(status().isNotFound());
        }

        // ========== TESTS GET - CONDUCTEUR ==========

        @Test
        void testGetReservationsEnAttenteConducteur() throws Exception {
                List<Reservation> reservations = Arrays.asList(reservation);
                when(reservationService.getReservationsEnAttente(ID_CONDUCTEUR))
                        .thenReturn(reservations);

                mockMvc.perform(
                        get("/api/reservations/conducteurs/1/en-attente"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray())
                        .andExpect(jsonPath("$[0].statut")
                                .value(STATUT_EN_ATTENTE));
        }

        @Test
        void testGetReservationsAccepteesConducteur() throws Exception {
                reservation.setStatut(STATUT_ACCEPTEE);
                List<Reservation> reservations = Arrays.asList(reservation);
                when(reservationService.getReservationsAcceptees(ID_CONDUCTEUR))
                        .thenReturn(reservations);

                mockMvc.perform(
                        get("/api/reservations/conducteurs/1/acceptees"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray())
                        .andExpect(
                                jsonPath("$[0].statut").value(STATUT_ACCEPTEE));
        }

        @Test
        void testCountReservationsEnAttente() throws Exception {
                when(reservationService
                        .countReservationsEnAttente(ID_CONDUCTEUR))
                                .thenReturn(5L);

                mockMvc.perform(get("/api/reservations/conducteurs/1/count"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.count").value(5));
        }

        // ========== TESTS GET - PASSAGER ==========

        @Test
        void testGetReservationsEnAttentePassager() throws Exception {
                List<Reservation> reservations = Arrays.asList(reservation);
                when(reservationService
                        .getReservationsEnAttentePassager(ID_PASSAGER))
                                .thenReturn(reservations);

                mockMvc.perform(get("/api/reservations/passagers/2/en-attente"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray());
        }

        @Test
        void testGetReservationsAccepteesPassager() throws Exception {
                reservation.setStatut(STATUT_ACCEPTEE);
                List<Reservation> reservations = Arrays.asList(reservation);
                when(reservationService
                        .getReservationsAccepteesPassager(ID_PASSAGER))
                                .thenReturn(reservations);

                mockMvc.perform(get("/api/reservations/passagers/2/acceptees"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray());
        }

        // ========== TESTS POST - CRÉER RÉSERVATION ==========

        @Test
        void testCreerReservationSuccess() throws Exception {
                when(reservationService.reserver(ID_PASSAGER, DEUX_PLACES,
                        ID_ANNONCE))
                                .thenReturn(reservation);

                String requestBody = String.format("""
                        {
                            "utilisateurId": %d,
                            "nombrePlaces": %d
                        }
                        """, ID_PASSAGER, DEUX_PLACES);

                mockMvc.perform(post("/api/reservations/1/reserver")
                        .contentType("application/json").content(requestBody))
                        .andExpect(status().isOk())
                        .andExpect(
                                jsonPath(JSON_STATUT).value(STATUT_EN_ATTENTE))
                        .andExpect(jsonPath(JSON_NOMBRE_PLACES)
                                .value(DEUX_PLACES));
        }

        // ========== TESTS PUT - ACCEPTER ==========

        @Test
        void testAccepterReservationSuccess() throws Exception {
                reservation.setStatut(STATUT_ACCEPTEE);
                reservation.setDateHeureDecision(LocalDateTime.now());
                when(reservationService.accepterReservation(ID_RESERVATION,
                        ID_CONDUCTEUR)).thenReturn(reservation);

                mockMvc.perform(
                        put(URL_ACCEPTER).param(PARAM_CONDUCTEUR_ID, "1"))
                        .andExpect(status().isOk())
                        .andExpect(
                                jsonPath(JSON_STATUT).value(STATUT_ACCEPTEE));
        }

        @Test
        void testAccepterReservationReservationInexistante() throws Exception {
                when(reservationService.accepterReservation(999L,
                        ID_CONDUCTEUR))
                                .thenThrow(new ReservationNotFoundException());

                mockMvc.perform(put("/api/reservations/999/accepter")
                        .param(PARAM_CONDUCTEUR_ID, "1"))
                        .andExpect(status().isBadRequest())
                        .andExpect(jsonPath(JSON_ERROR).exists());
        }

        @Test
        void testAccepterReservationConducteurNonAutorise() throws Exception {
                when(reservationService.accepterReservation(ID_RESERVATION,
                        999L))
                                .thenThrow(
                                        new ConducteurNonAutoriseException());

                mockMvc.perform(
                        put(URL_ACCEPTER).param(PARAM_CONDUCTEUR_ID, "999"))
                        .andExpect(status().isBadRequest())
                        .andExpect(jsonPath(JSON_ERROR).exists());
        }

        @Test
        void testAccepterReservationPlacesInsuffisantes() throws Exception {
                when(reservationService.accepterReservation(ID_RESERVATION,
                        ID_CONDUCTEUR))
                                .thenThrow(new PlacesInsuffisantesException());

                mockMvc.perform(
                        put(URL_ACCEPTER).param(PARAM_CONDUCTEUR_ID, "1"))
                        .andExpect(status().isBadRequest())
                        .andExpect(jsonPath(JSON_ERROR).exists());
        }

        // ========== TESTS PUT - REFUSER ==========

        @Test
        void testRefuserReservationSuccess() throws Exception {
                reservation.setStatut(STATUT_REFUSEE);
                reservation.setDateHeureDecision(LocalDateTime.now());
                when(reservationService.refuserReservation(ID_RESERVATION,
                        ID_CONDUCTEUR)).thenReturn(reservation);

                mockMvc.perform(
                        put(URL_REFUSER).param(PARAM_CONDUCTEUR_ID, "1"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath(JSON_STATUT).value(STATUT_REFUSEE));
        }

        @Test
        void testRefuserReservationReservationInexistante() throws Exception {
                when(reservationService.refuserReservation(999L, ID_CONDUCTEUR))
                        .thenThrow(new ReservationNotFoundException());

                mockMvc.perform(put("/api/reservations/999/refuser")
                        .param(PARAM_CONDUCTEUR_ID, "1"))
                        .andExpect(status().isBadRequest())
                        .andExpect(jsonPath(JSON_ERROR).exists());
        }

        // ========== TESTS DELETE - ANNULER ==========

        @Test
        void testAnnulerReservationSuccess() throws Exception {
                doNothing().when(reservationService)
                        .annulerReservation(ID_RESERVATION);

                mockMvc.perform(delete("/api/reservations/1"))
                        .andExpect(status().isNoContent());
        }

        @Test
        void testAnnulerReservationReservationInexistante() throws Exception {
                doThrow(new ReservationNotFoundException())
                        .when(reservationService)
                        .annulerReservation(999L);

                mockMvc.perform(delete("/api/reservations/999"))
                        .andExpect(status().isNotFound());
        }
}