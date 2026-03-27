package com.covoiturage.backend.annonce.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.service.AnnonceService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

@WebMvcTest(AnnonceController.class)
class AnnonceControllerTest {

    private static final String MONTREAL = "Montréal";
    private static final String QUEBEC = "Québec";
    private static final String JSON_LIEU_DEPART = "$[0].lieuDepart";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AnnonceService annonceService;

    private Annonce annonce;

    @BeforeEach
    void setUp() {
        Utilisateur conducteur = new Utilisateur("Jean", "Dupont", "jean@example.com");

        annonce = new Annonce(MONTREAL, QUEBEC, LocalDateTime.now().plusDays(7), 4, 25.0, null);
        annonce.setId(1L);
        annonce.setConducteur(conducteur);
        annonce.setNombrePlacesRestantes(3);
        annonce.setDateHeureCreation(LocalDateTime.now());
    }

    @Test
    void getAllAnnoncesRetourneListe() throws Exception {
        when(annonceService.getAll()).thenReturn(Arrays.asList(annonce));

        mockMvc.perform(get("/api/annonces"))
            .andExpect(status().isOk());
    }

    @Test
    void posterAnnonceSuccesRetourne201() throws Exception {
        doNothing().when(annonceService).creerAnnonce(any(Annonce.class), anyString());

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
            .content(requestBody))
            .andExpect(status().isCreated());

        verify(annonceService).creerAnnonce(any(Annonce.class), anyString());
    }

    @Test
    void getAnnoncesDuConducteurRetourneListe() throws Exception {
        List<Annonce> annonces = Arrays.asList(annonce);
        when(annonceService.getAnnoncesDuConducteur(1L)).thenReturn(annonces);

        mockMvc.perform(get("/api/annonces/conducteurs/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath(JSON_LIEU_DEPART).value(MONTREAL));
    }

    @Test
    void rechercherDetailAnnonceRetourneAnnonce() throws Exception {
        when(annonceService.getAnnonceById(1L)).thenReturn(annonce);

        mockMvc.perform(get("/api/annonces/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.lieuDepart").value(MONTREAL))
            .andExpect(jsonPath("$.lieuArrivee").value(QUEBEC));
    }

    @Test
    void annonceEstPasseeRetourneVraiPourAnnoncePassee() throws Exception {
        Annonce annoncePassee = new Annonce(MONTREAL, QUEBEC,
            LocalDateTime.now().minusDays(1), 4, 25.0, null);
        annoncePassee.setId(1L);
        when(annonceService.getAnnonceById(1L)).thenReturn(annoncePassee);

        mockMvc.perform(get("/api/annonces/1/est-passee"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(true));
    }

    @Test
    void annonceEstPasseeRetourneFauxPourAnnonceFuture() throws Exception {
        Annonce annonceFuture = new Annonce(MONTREAL, QUEBEC,
            LocalDateTime.now().plusDays(7), 4, 25.0, null);
        annonceFuture.setId(1L);
        when(annonceService.getAnnonceById(1L)).thenReturn(annonceFuture);

        mockMvc.perform(get("/api/annonces/1/est-passee"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value(false));
    }

    @Test
    void annonceEstPasseeAnnonceInexistanteRetourne404() throws Exception {
        when(annonceService.getAnnonceById(999L)).thenThrow(new RuntimeException("Annonce non trouvée"));

        mockMvc.perform(get("/api/annonces/999/est-passee"))
            .andExpect(status().isNotFound());
    }
}
