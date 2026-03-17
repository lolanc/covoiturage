package com.covoiturage.backend;

import com.covoiturage.backend.annonce.controller.AnnonceController;
import com.covoiturage.backend.annonce.service.AnnonceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration;

@WebMvcTest(controllers = AnnonceController.class, excludeAutoConfiguration = {
        SecurityAutoConfiguration.class,
        SecurityFilterAutoConfiguration.class })
@AutoConfigureMockMvc(addFilters = false)
class AnnonceControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private AnnonceService annonceService;

        @Test
        void rechercherTrajetOk() throws Exception {
                LocalDateTime expectedDate = LocalDateTime.of(2025, 3, 1, 0, 0);

                when(annonceService.rechercherAnnonces("Montréal", "Québec",
                        expectedDate)).thenReturn(List.of());

                mockMvc.perform(get("/api/annonces/recherche")
                        .param("lieuDepart", "Montréal")
                        .param("lieuArrivee", "Québec")
                        .param("date", "2025-03-01T00:00:00"))
                        .andExpect(status().isOk());
        }
}