package com.covoiturage.backend.annonce.controller;

import static org.mockito.Mockito.*;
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
import com.covoiturage.backend.annonce.service.AnnonceService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

@WebMvcTest(AnnonceController.class)
class AnnonceControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private AnnonceService annonceService;

        private Annonce annonce;

        private static final String MONTREAL = "Montréal";
        private static final String QUEBEC = "Québec";
        private static final String PRENOM = "Olivier";
        private static final String NOM = "Desjardins";
        private static final String JSON_LIEU_DEPART = "$[0].lieuDepart";

        @BeforeEach
        void setUp() {
                Utilisateur conducteur = new Utilisateur("Jean", "Dupont",
                        "jean@example.com");

                annonce = new Annonce(MONTREAL, QUEBEC,
                        LocalDateTime.now().plusDays(7),
                        4, 25.0, null);

                annonce.setId(1L);
                annonce.setConducteur(conducteur);
                annonce.setNombrePlacesRestantes(3);
                annonce.setDateHeureCreation(LocalDateTime.now());
        }

        @Test
        void testGetAllAnnonces() throws Exception {
                List<Annonce> annonces = Arrays.asList(annonce);
                when(annonceService.getAll()).thenReturn(annonces);

                mockMvc.perform(get("/api/annonces")).andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray())
                        .andExpect(jsonPath(JSON_LIEU_DEPART).value(MONTREAL));
        }

        @Test
        void testPosterUneAnnonceSuccess() throws Exception {
                doNothing().when(annonceService).creerAnnonce(
                        any(Annonce.class), anyString());

                String requestBody = String.format("""
                        {
                            "lieuDepart": "%s",
                            "lieuArrivee": "%s",
                            "dateHeureDepart": "2027-04-15T08:00:00",
                            "nombrePlacesTotal": 4,
                            "prixParPlace": 25.0
                        }
                        """, MONTREAL, QUEBEC);

                mockMvc.perform(post("/api/annonces/annoncer")
                        .principal(() -> "olivier.desjardins@gmail.com")
                        .contentType("application/json")
                        .content(requestBody)).andExpect(status().isCreated());

                verify(annonceService).creerAnnonce(any(Annonce.class),
                        anyString());
        }

        @Test
        void testGetAnnoncesDuConducteur() throws Exception {
                List<Annonce> annonces = Arrays.asList(annonce);
                when(annonceService.getAnnoncesDuConducteur(1L))
                        .thenReturn(annonces);

                mockMvc.perform(get("/api/annonces/conducteurs/1"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray())
                        .andExpect(jsonPath(JSON_LIEU_DEPART).value(MONTREAL));
        }

        @Test
        void testRechercherAnnonces() throws Exception {
                List<Annonce> annonces = Arrays.asList(annonce);
                when(annonceService.rechercherAnnonces(eq(MONTREAL), eq(QUEBEC),
                        any(LocalDateTime.class))).thenReturn(annonces);

                mockMvc
                        .perform(get("/api/annonces/recherche")
                                .param("lieuDepart", MONTREAL)
                                .param("lieuArrivee", QUEBEC)
                                .param("date", "2027-04-15T08:00:00"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").isArray())
                        .andExpect(jsonPath(JSON_LIEU_DEPART).value(MONTREAL));
        }

        @Test
        void testRechercherDetailAnnonce() throws Exception {
                when(annonceService.getAnnonceById(1L)).thenReturn(annonce);

                mockMvc.perform(get("/api/annonces/1"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.lieuDepart").value(MONTREAL))
                        .andExpect(jsonPath("$.lieuArrivee").value(QUEBEC));
        }

        @Test
        void testAnnonceEstPasseeAnnoncePassee() throws Exception {
                Annonce annoncePassee = new Annonce(MONTREAL, QUEBEC,
                        LocalDateTime.now().minusDays(1), 4, 25.0, null);
                annoncePassee.setId(1L);

                when(annonceService.getAnnonceById(1L))
                        .thenReturn(annoncePassee);

                mockMvc.perform(get("/api/annonces/1/est-passee"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").value(true));
        }

        @Test
        void testAnnonceEstPasseeAnnonceFuture() throws Exception {
                Annonce annonceFuture = new Annonce(MONTREAL, QUEBEC,
                        LocalDateTime.now().plusDays(7), 4, 25.0, null);
                annonceFuture.setId(1L);

                when(annonceService.getAnnonceById(1L))
                        .thenReturn(annonceFuture);

                mockMvc.perform(get("/api/annonces/1/est-passee"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$").value(false));
        }

        @Test
        void testAnnonceEstPasseeAnnonceNonTrouvee() throws Exception {
                when(annonceService.getAnnonceById(999L))
                        .thenThrow(new RuntimeException("Annonce non trouvée"));

                mockMvc.perform(get("/api/annonces/999/est-passee"))
                        .andExpect(status().isNotFound());
        }
}
