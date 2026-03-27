package com.covoiturage.backend.trajet.controller;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.trajet.exception.TrajetNotFoundException;
import com.covoiturage.backend.trajet.model.Trajet;
import com.covoiturage.backend.trajet.repository.TrajetRepository;
import com.covoiturage.backend.trajet.service.TrajetService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

@WebMvcTest(TrajetController.class)
class TrajetControllerTest {

    private static final String MONTREAL = "Montréal";
    private static final String QUEBEC = "Québec";
    private static final Long CONDUCTEUR_ID = 1L;
    private static final Long PASSAGER_ID = 2L;
    private static final Long TRAJET_ID = 10L;
    private static final Long ANNONCE_ID = 5L;
    private static final String URL_EVALUER_CONDUCTEUR = "/api/trajets/{id}/evaluer-conducteur";
    private static final String URL_EVALUER_PASSAGER = "/api/trajets/{id}/evaluer-passager";
    private static final String PARAM_COMMENTAIRE = "commentaire";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TrajetService trajetService;

    @MockitoBean
    private TrajetRepository trajetRepository;

    private Trajet trajet;

    @BeforeEach
    void setUp() {
        Utilisateur conducteur = new Utilisateur("Olivier", "Desjardins", "olivier@gmail.com");
        conducteur.setId(CONDUCTEUR_ID);

        Utilisateur passager = new Utilisateur("Annie", "Nguyen", "annie@gmail.com");
        passager.setId(PASSAGER_ID);

        Annonce annonce = new Annonce();
        annonce.setId(ANNONCE_ID);
        annonce.setLieuDepart(MONTREAL);
        annonce.setLieuArrivee(QUEBEC);
        annonce.setDateHeureDepart(LocalDateTime.of(2026, 3, 1, 8, 0));
        annonce.setConducteur(conducteur);

        Reservation reservation = new Reservation();
        reservation.setIdReservation(3L);
        reservation.setAnnonce(annonce);
        reservation.setPassager(passager);

        trajet = new Trajet(reservation, "EN_COURS");
        trajet.setId(TRAJET_ID);
    }

    // ── Consultation ──────────────────────────────────────────────────────────

    @Test
    void getHistoriqueConducteurRetourneListe() throws Exception {
        when(trajetService.getHistoriqueConducteur(CONDUCTEUR_ID)).thenReturn(Arrays.asList(trajet));

        mockMvc.perform(get("/api/trajets/conducteur/{id}", CONDUCTEUR_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].id").value(TRAJET_ID));
    }

    @Test
    void getHistoriquePassagerRetourneListe() throws Exception {
        when(trajetService.getHistoriquePassager(PASSAGER_ID)).thenReturn(Arrays.asList(trajet));

        mockMvc.perform(get("/api/trajets/passager/{id}", PASSAGER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].id").value(TRAJET_ID));
    }

    @Test
    void getTrajetsEnCoursConducteurRetourneListe() throws Exception {
        when(trajetService.getTrajetsEnCoursConducteur(CONDUCTEUR_ID)).thenReturn(Arrays.asList(trajet));

        mockMvc.perform(get("/api/trajets/conducteur/{id}/en-cours", CONDUCTEUR_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getTrajetsEnCoursPassagerRetourneListe() throws Exception {
        when(trajetService.getTrajetsEnCoursPassager(PASSAGER_ID)).thenReturn(Arrays.asList(trajet));

        mockMvc.perform(get("/api/trajets/passager/{id}/en-cours", PASSAGER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getTrajetsTerminesConducteurRetourneListe() throws Exception {
        when(trajetRepository.findTrajetsTerminesConducteur(CONDUCTEUR_ID)).thenReturn(Arrays.asList(trajet));

        mockMvc.perform(get("/api/trajets/conducteur/{id}/termines", CONDUCTEUR_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getTrajetsTerminesPassagerRetourneListe() throws Exception {
        when(trajetRepository.findTrajetsTerminesPassager(PASSAGER_ID)).thenReturn(Arrays.asList(trajet));

        mockMvc.perform(get("/api/trajets/passager/{id}/termines", PASSAGER_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getTrajetByIdExistantRetourneTrajet() throws Exception {
        when(trajetService.getTrajetById(TRAJET_ID)).thenReturn(Optional.of(trajet));

        mockMvc.perform(get("/api/trajets/{id}", TRAJET_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(TRAJET_ID));
    }

    @Test
    void getTrajetByIdInexistantRetourne404() throws Exception {
        when(trajetService.getTrajetById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/trajets/{id}", 999L))
            .andExpect(status().isNotFound());
    }

    // ── Gestion du statut ─────────────────────────────────────────────────────

    @Test
    void terminerTrajetRetourneTrajet() throws Exception {
        when(trajetService.terminerTrajet(TRAJET_ID)).thenReturn(trajet);

        mockMvc.perform(put("/api/trajets/{id}/terminer", TRAJET_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(TRAJET_ID));
    }

    @Test
    void terminerTrajetInexistantRetourne404() throws Exception {
        when(trajetService.terminerTrajet(999L)).thenThrow(new TrajetNotFoundException());

        mockMvc.perform(put("/api/trajets/{id}/terminer", 999L))
            .andExpect(status().isNotFound());
    }

    @Test
    void annulerTrajetRetourneTrajet() throws Exception {
        when(trajetService.annulerTrajet(TRAJET_ID)).thenReturn(trajet);

        mockMvc.perform(put("/api/trajets/{id}/annuler", TRAJET_ID))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(TRAJET_ID));
    }

    @Test
    void terminerTrajetsAvecPresencesRetourneListe() throws Exception {
        when(trajetService.terminerTrajetsAvecPresences(eq(ANNONCE_ID), anyList()))
            .thenReturn(Arrays.asList(trajet));

        mockMvc.perform(put("/api/trajets/annonce/{id}/terminer", ANNONCE_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"passagersPresents\":[2,3]}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
    }

    @Test
    void terminerTrajetsAvecPresencesErreurRetourne400() throws Exception {
        when(trajetService.terminerTrajetsAvecPresences(eq(ANNONCE_ID), anyList()))
            .thenThrow(new RuntimeException("Erreur"));

        mockMvc.perform(put("/api/trajets/annonce/{id}/terminer", ANNONCE_ID)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"passagersPresents\":[2]}"))
            .andExpect(status().isBadRequest());
    }

    // ── Évaluations ───────────────────────────────────────────────────────────

    @Test
    void evaluerConducteurAvecCommentaireRetourneTrajet() throws Exception {
        when(trajetService.evaluerConducteur(eq(TRAJET_ID), eq(5), anyString())).thenReturn(trajet);

        mockMvc.perform(post(URL_EVALUER_CONDUCTEUR, TRAJET_ID)
            .param("note", "5")
            .param(PARAM_COMMENTAIRE, "Excellent"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(TRAJET_ID));
    }

    @Test
    void evaluerConducteurSansCommentaireRetourneTrajet() throws Exception {
        when(trajetService.evaluerConducteur(eq(TRAJET_ID), eq(4), isNull())).thenReturn(trajet);

        mockMvc.perform(post(URL_EVALUER_CONDUCTEUR, TRAJET_ID)
            .param("note", "4"))
            .andExpect(status().isOk());
    }

    @Test
    void evaluerConducteurNoteInvalideRetourne400() throws Exception {
        when(trajetService.evaluerConducteur(eq(TRAJET_ID), eq(6), anyString()))
            .thenThrow(new IllegalArgumentException("Note invalide"));

        mockMvc.perform(post(URL_EVALUER_CONDUCTEUR, TRAJET_ID)
            .param("note", "6")
            .param(PARAM_COMMENTAIRE, "Test"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void evaluerPassagerAvecCommentaireRetourneTrajet() throws Exception {
        when(trajetService.evaluerPassager(eq(TRAJET_ID), eq(5), anyString())).thenReturn(trajet);

        mockMvc.perform(post(URL_EVALUER_PASSAGER, TRAJET_ID)
            .param("note", "5")
            .param(PARAM_COMMENTAIRE, "Très bon passager"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(TRAJET_ID));
    }

    @Test
    void evaluerPassagerNoteInvalideRetourne400() throws Exception {
        when(trajetService.evaluerPassager(eq(TRAJET_ID), eq(0), anyString()))
            .thenThrow(new IllegalArgumentException("Note invalide"));

        mockMvc.perform(post(URL_EVALUER_PASSAGER, TRAJET_ID)
            .param("note", "0")
            .param(PARAM_COMMENTAIRE, "Test"))
            .andExpect(status().isBadRequest());
    }
}
