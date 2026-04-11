package com.covoiturage.backend.trajet.controller;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.trajet.exception.TrajetNotFoundException;
import com.covoiturage.backend.trajet.model.Trajet;
import com.covoiturage.backend.trajet.repository.TrajetRepository;
import com.covoiturage.backend.trajet.service.TrajetService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

@WebMvcTest(TrajetController.class)
class TrajetControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private TrajetService trajetService;

        @MockitoBean
        private TrajetRepository trajetRepository;

        private Trajet trajet;
        private Utilisateur conducteur;
        private Utilisateur passager;
        private Annonce annonce;
        private Reservation reservation;

        private static final Long CONDUCTEUR_ID = 1L;
        private static final Long PASSAGER_ID = 2L;
        private static final Long TRAJET_ID = 10L;
        private static final Long ANNONCE_ID = 5L;

        @BeforeEach
        void setUp() {

                conducteur = new Utilisateur("Olivier", "Desjardins",
                        "olivier@gmail.com");
                conducteur.setId(CONDUCTEUR_ID);

                passager = new Utilisateur("Annie", "Nguyen",
                        "annie@gmail.com");
                passager.setId(PASSAGER_ID);

                annonce = new Annonce();
                annonce.setId(ANNONCE_ID);
                annonce.setLieuDepart("Montréal");
                annonce.setLieuArrivee("Québec");
                annonce.setDateHeureDepart(LocalDateTime.of(2026, 3, 1, 8, 0));
                annonce.setConducteur(conducteur);

                reservation = new Reservation();
                reservation.setIdReservation(3L);
                reservation.setAnnonce(annonce);
                reservation.setPassager(passager);

                trajet = new Trajet(reservation, "EN_COURS");
                trajet.setId(TRAJET_ID);
        }

        // ========== TESTS CONSULTATION ==========
        @Test
        void testGetHistoriqueConducteur() throws Exception {
                List<Trajet> trajets = Arrays.asList(trajet);
                when(trajetService.getHistoriqueConducteur(CONDUCTEUR_ID))
                        .thenReturn(trajets);

                mockMvc.perform(
                        get("/api/trajets/conducteur/{id}", CONDUCTEUR_ID))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray())
                        .andExpect(jsonPath("$[0].id").value(TRAJET_ID));
        }

        @Test
        void testGetHistoriquePassager() throws Exception {
                List<Trajet> trajets = Arrays.asList(trajet);
                when(trajetService.getHistoriquePassager(PASSAGER_ID))
                        .thenReturn(trajets);

                mockMvc.perform(get("/api/trajets/passager/{id}", PASSAGER_ID))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray())
                        .andExpect(jsonPath("$[0].id").value(TRAJET_ID));
        }

        @Test
        void testGetTrajetsEnCoursConducteur() throws Exception {
                List<Trajet> trajets = Arrays.asList(trajet);
                when(trajetService.getTrajetsEnCoursConducteur(CONDUCTEUR_ID))
                        .thenReturn(trajets);

                mockMvc.perform(
                        get("/api/trajets/conducteur/{id}/en-cours",
                                CONDUCTEUR_ID))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray());
        }

        @Test
        void testGetTrajetsEnCoursPassager() throws Exception {
                List<Trajet> trajets = Arrays.asList(trajet);
                when(trajetService.getTrajetsEnCoursPassager(PASSAGER_ID))
                        .thenReturn(trajets);

                mockMvc.perform(
                        get("/api/trajets/passager/{id}/en-cours", PASSAGER_ID))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray());
        }

        @Test
        void testGetTrajetsTerminesConducteur() throws Exception {
                List<Trajet> trajets = Arrays.asList(trajet);
                when(trajetRepository
                        .findTrajetsTerminesConducteur(CONDUCTEUR_ID))
                                .thenReturn(trajets);

                mockMvc.perform(
                        get("/api/trajets/conducteur/{id}/termines",
                                CONDUCTEUR_ID))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray());
        }

        @Test
        void testGetTrajetsTerminesPassager() throws Exception {
                List<Trajet> trajets = Arrays.asList(trajet);
                when(trajetRepository.findTrajetsTerminesPassager(PASSAGER_ID))
                        .thenReturn(trajets);

                mockMvc.perform(
                        get("/api/trajets/passager/{id}/termines", PASSAGER_ID))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray());
        }

        @Test
        void testGetTrajetById() throws Exception {
                when(trajetService.getTrajetById(TRAJET_ID))
                        .thenReturn(Optional.of(trajet));

                mockMvc.perform(get("/api/trajets/{id}", TRAJET_ID))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(TRAJET_ID));
        }

        @Test
        void testGetTrajetByIdNonTrouve() throws Exception {
                when(trajetService.getTrajetById(999L))
                        .thenReturn(Optional.empty());

                mockMvc.perform(get("/api/trajets/{id}", 999L))
                        .andExpect(status().isNotFound());
        }

        // ========== TESTS GESTION DU STATUT ==========
        @Test
        void testTerminerTrajet() throws Exception {
                when(trajetService.terminerTrajet(TRAJET_ID))
                        .thenReturn(trajet);

                mockMvc.perform(put("/api/trajets/{id}/terminer", TRAJET_ID))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(TRAJET_ID));
        }

        @Test
        void testTerminerTrajetNonTrouve() throws Exception {
                when(trajetService.terminerTrajet(999L))
                        .thenThrow(new TrajetNotFoundException());

                mockMvc.perform(put("/api/trajets/{id}/terminer", 999L))
                        .andExpect(status().isNotFound());
        }

        @Test
        void testAnnulerTrajet() throws Exception {
                when(trajetService.annulerTrajet(TRAJET_ID))
                        .thenReturn(trajet);

                mockMvc.perform(put("/api/trajets/{id}/annuler", TRAJET_ID))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(TRAJET_ID));
        }

        @Test
        void testTerminerTrajetsAvecPresences() throws Exception {
                List<Trajet> trajets = Arrays.asList(trajet);
                when(trajetService.terminerTrajetsAvecPresences(
                        eq(ANNONCE_ID), anyList()))
                                .thenReturn(trajets);

                String jsonBody = "{\"passagersPresents\":[2,3]}";

                mockMvc.perform(
                        put("/api/trajets/annonce/{id}/terminer", ANNONCE_ID)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray());
        }

        @Test
        void testTerminerTrajetsAvecPresencesErreur() throws Exception {
                when(trajetService.terminerTrajetsAvecPresences(
                        eq(ANNONCE_ID), anyList()))
                                .thenThrow(new RuntimeException("Erreur"));

                String jsonBody = "{\"passagersPresents\":[2]}";

                mockMvc.perform(
                        put("/api/trajets/annonce/{id}/terminer", ANNONCE_ID)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonBody))
                        .andExpect(status().isBadRequest());
        }

        // ========== TESTS ÉVALUATIONS ==========
        @Test
        void testEvaluerConducteur() throws Exception {
                when(trajetService.evaluerConducteur(
                        eq(TRAJET_ID), eq(5), anyString()))
                                .thenReturn(trajet);

                mockMvc.perform(
                        post("/api/trajets/{id}/evaluer-conducteur", TRAJET_ID)
                                .param("note", "5")
                                .param("commentaire", "Excellent"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(TRAJET_ID));
        }

        @Test
        void testEvaluerConducteurSansCommentaire() throws Exception {
                when(trajetService.evaluerConducteur(
                        eq(TRAJET_ID), eq(4), isNull()))
                                .thenReturn(trajet);

                mockMvc.perform(
                        post("/api/trajets/{id}/evaluer-conducteur", TRAJET_ID)
                                .param("note", "4"))
                        .andExpect(status().isOk());
        }

        @Test
        void testEvaluerConducteurAvecNoteInvalide() throws Exception {
                when(trajetService.evaluerConducteur(
                        eq(TRAJET_ID), eq(6), anyString()))
                                .thenThrow(new IllegalArgumentException(
                                        "Note invalide"));

                mockMvc.perform(
                        post("/api/trajets/{id}/evaluer-conducteur", TRAJET_ID)
                                .param("note", "6")
                                .param("commentaire", "Test"))
                        .andExpect(status().isBadRequest());
        }

        @Test
        void testEvaluerPassager() throws Exception {
                when(trajetService.evaluerPassager(
                        eq(TRAJET_ID), eq(5), anyString()))
                                .thenReturn(trajet);

                mockMvc.perform(
                        post("/api/trajets/{id}/evaluer-passager", TRAJET_ID)
                                .param("note", "5")
                                .param("commentaire", "Très bon passager"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(TRAJET_ID));
        }

        @Test
        void testEvaluerPassagerAvecNoteInvalide() throws Exception {
                when(trajetService.evaluerPassager(
                        eq(TRAJET_ID), eq(0), anyString()))
                                .thenThrow(new IllegalArgumentException(
                                        "Note invalide"));

                mockMvc.perform(
                        post("/api/trajets/{id}/evaluer-passager", TRAJET_ID)
                                .param("note", "0")
                                .param("commentaire", "Test"))
                        .andExpect(status().isBadRequest());
        }
}
