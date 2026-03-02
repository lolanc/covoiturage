package com.covoiturage.backend.Annonce;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import com.covoiturage.backend.annonce.controller.AnnonceController;
import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.service.AnnonceService;

@ExtendWith(MockitoExtension.class)
class AnnonceControllerTest {

    @Mock
    private AnnonceService annonceServiceMock;

    @InjectMocks
    private AnnonceController annonceController;

    /**
     * Vérifie que le contrôleur retourne un statut 201 lors de la publication
     * d'une annonce valide et délègue la création au service.
     */
    @Test
    void testPosterUneAnnonce_AnnonceValide() {
        Annonce annonce = new Annonce();
        annonce.setLieuDepart("Montréal, Berri-Uqam");
        annonce.setLieuArrivee("Chicoutimi, Gare");
        annonce.setDateHeureDepart(LocalDateTime.of(2026, 3, 18, 12, 0));
        annonce.setNombrePlacesTotal(2);
        annonce.setPrixParPlace(24.0);
        annonce.setDescription(null);

        ResponseEntity<Void> result = annonceController.posterUneAnnonce(annonce, "Olivier", "Desjardins");

        assertEquals(201, result.getStatusCode().value());
        assertEquals(null, result.getBody());
        verify(annonceServiceMock).creerAnnonce(annonce, "Olivier", "Desjardins");
    }
}
