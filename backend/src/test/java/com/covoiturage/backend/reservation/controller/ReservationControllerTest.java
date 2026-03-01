package com.covoiturage.backend.reservation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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

    @MockBean
    private ReservationService reservationService;

    private Reservation reservation;
    private Utilisateur conducteur;
    private Utilisateur passager;
    private Annonce annonce;

    @BeforeEach
    void setUp() {
        conducteur = new Utilisateur();
        passager = new Utilisateur();
        annonce = new Annonce();
        reservation = new Reservation();

        // Utiliser réflexion pour set les IDs
        setField(conducteur, "id", 1L);
        setField(passager, "id", 2L);
        setField(annonce, "id", 1L);
        setField(reservation, "idReservation", 1L);

        annonce.setConducteur(conducteur);
        annonce.setLieuDepart("Montréal");
        annonce.setLieuArrivee("Québec");
        annonce.setNombrePlacesTotal(4);
        annonce.setNombrePlacesRestantes(3);
        annonce.setPrixParPlace(25.0);
        annonce.setDateHeureDepart(LocalDateTime.now().plusDays(1));
        annonce.setDateHeureCreation(LocalDateTime.now());

        reservation.setAnnonce(annonce);
        reservation.setPassager(passager);
        reservation.setStatut("EN ATTENTE");
        reservation.setNombrePlaces(2);
        reservation.setDateHeureReservation(LocalDateTime.now());
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ========== TESTS GET - CONDUCTEUR ==========

    @Test
    void testGetReservationsEnAttenteConducteur() throws Exception {
        List<Reservation> reservations = Arrays.asList(reservation);
        when(reservationService.getReservationsEnAttente(1L)).thenReturn(reservations);

        mockMvc.perform(get("/api/reservations/conducteurs/1/en-attente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].statut").value("EN ATTENTE"));
    }

    @Test
    void testGetReservationsAccepteesConducteur() throws Exception {
        reservation.setStatut("ACCEPTEE");
        List<Reservation> reservations = Arrays.asList(reservation);
        when(reservationService.getReservationsAcceptees(1L)).thenReturn(reservations);

        mockMvc.perform(get("/api/reservations/conducteurs/1/acceptees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].statut").value("ACCEPTEE"));
    }

    @Test
    void testCountReservationsEnAttente() throws Exception {
        when(reservationService.countReservationsEnAttente(1L)).thenReturn(5L);

        mockMvc.perform(get("/api/reservations/conducteurs/1/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(5));
    }

    // ========== TESTS GET - PASSAGER ==========

    @Test
    void testGetReservationsEnAttentePassager() throws Exception {
        List<Reservation> reservations = Arrays.asList(reservation);
        when(reservationService.getReservationsEnAttentePassager(2L)).thenReturn(reservations);

        mockMvc.perform(get("/api/reservations/passagers/2/en-attente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testGetReservationsAccepteesPassager() throws Exception {
        reservation.setStatut("ACCEPTEE");
        List<Reservation> reservations = Arrays.asList(reservation);
        when(reservationService.getReservationsAccepteesPassager(2L)).thenReturn(reservations);

        mockMvc.perform(get("/api/reservations/passagers/2/acceptees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // ========== TESTS PUT - ACCEPTER ==========

    @Test
    void testAccepterReservation_Success() throws Exception {
        reservation.setStatut("ACCEPTEE");
        reservation.setDateHeureDecision(LocalDateTime.now());
        when(reservationService.accepterReservation(1L, 1L)).thenReturn(reservation);

        mockMvc.perform(put("/api/reservations/1/accepter")
                        .param("conducteurId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("ACCEPTEE"));
    }

    @Test
    void testAccepterReservation_ReservationInexistante() throws Exception {
        when(reservationService.accepterReservation(999L, 1L))
                .thenThrow(new ReservationNotFoundException());

        mockMvc.perform(put("/api/reservations/999/accepter")
                        .param("conducteurId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testAccepterReservation_ConducteurNonAutorise() throws Exception {
        when(reservationService.accepterReservation(1L, 999L))
                .thenThrow(new ConducteurNonAutoriseException());

        mockMvc.perform(put("/api/reservations/1/accepter")
                        .param("conducteurId", "999"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void testAccepterReservation_PlacesInsuffisantes() throws Exception {
        when(reservationService.accepterReservation(1L, 1L))
                .thenThrow(new PlacesInsuffisantesException());

        mockMvc.perform(put("/api/reservations/1/accepter")
                        .param("conducteurId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    // ========== TESTS PUT - REFUSER ==========

    @Test
    void testRefuserReservation_Success() throws Exception {
        reservation.setStatut("REFUSEE");
        reservation.setDateHeureDecision(LocalDateTime.now());
        when(reservationService.refuserReservation(1L, 1L)).thenReturn(reservation);

        mockMvc.perform(put("/api/reservations/1/refuser")
                        .param("conducteurId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("REFUSEE"));
    }

    @Test
    void testRefuserReservation_ReservationInexistante() throws Exception {
        when(reservationService.refuserReservation(999L, 1L))
                .thenThrow(new ReservationNotFoundException());

        mockMvc.perform(put("/api/reservations/999/refuser")
                        .param("conducteurId", "1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    // ========== TESTS DELETE - ANNULER ==========

    @Test
    void testAnnulerReservation_Success() throws Exception {
        doNothing().when(reservationService).annulerReservation(1L);

        mockMvc.perform(delete("/api/reservations/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testAnnulerReservation_ReservationInexistante() throws Exception {
        doThrow(new ReservationNotFoundException()).when(reservationService).annulerReservation(999L);

        mockMvc.perform(delete("/api/reservations/999"))
                .andExpect(status().isNotFound());
    }
}