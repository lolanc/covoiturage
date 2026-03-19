package com.covoiturage.backend.trajet.controller;



import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.covoiturage.backend.trajet.model.Trajet;
import com.covoiturage.backend.trajet.repository.TrajetRepository;
import com.covoiturage.backend.trajet.service.TrajetService;

@ExtendWith(MockitoExtension.class)
class TrajetControllerEvaluationTest {

    @Mock
    private TrajetService trajetService;

    @Mock
    private TrajetRepository trajetRepository;

    @InjectMocks
    private TrajetController trajetController;

    private Trajet trajet;

    @BeforeEach
    void setUp() {
        trajet = new Trajet();
        trajet.setId(1L);
        trajet.setStatutTrajet("TERMINE");
    }

    // ========== EVALUER CONDUCTEUR ==========

    @Test
    void evaluerConducteur_retourne200AvecNoteEtCommentaire() {
        trajet.setEvaluationNoteConducteur(5);
        trajet.setEvaluationCommentaireConducteur("Excellent");
        when(trajetService.evaluerConducteur(1L, 5, "Excellent"))
                .thenReturn(trajet);

        ResponseEntity<Trajet> response =
                trajetController.evaluerConducteur(1L, 5, "Excellent");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getEvaluationNoteConducteur())
                .isEqualTo(5);
        assertThat(response.getBody().getEvaluationCommentaireConducteur())
                .isEqualTo("Excellent");
    }

    @Test
    void evaluerConducteur_retourne200SansCommentaire() {
        trajet.setEvaluationNoteConducteur(3);
        when(trajetService.evaluerConducteur(1L, 3, null))
                .thenReturn(trajet);

        ResponseEntity<Trajet> response =
                trajetController.evaluerConducteur(1L, 3, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getEvaluationNoteConducteur())
                .isEqualTo(3);
    }

    @Test
    void evaluerConducteur_retourne400SiNoteInvalide() {
        when(trajetService.evaluerConducteur(1L, 6, null))
                .thenThrow(new IllegalArgumentException());

        ResponseEntity<Trajet> response =
                trajetController.evaluerConducteur(1L, 6, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void evaluerConducteur_retourne400SiNoteTropBasse() {
        when(trajetService.evaluerConducteur(1L, 0, null))
                .thenThrow(new IllegalArgumentException());

        ResponseEntity<Trajet> response =
                trajetController.evaluerConducteur(1L, 0, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void evaluerConducteur_retourne400SiTrajetInexistant() {
        when(trajetService.evaluerConducteur(99L, 5, null))
                .thenThrow(new IllegalArgumentException());

        ResponseEntity<Trajet> response =
                trajetController.evaluerConducteur(99L, 5, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ========== EVALUER PASSAGER ==========

    @Test
    void evaluerPassager_retourne200AvecNoteEtCommentaire() {
        trajet.setEvaluationNotePassager(4);
        trajet.setEvaluationCommentairePassager("Bon passager");
        when(trajetService.evaluerPassager(1L, 4, "Bon passager"))
                .thenReturn(trajet);

        ResponseEntity<Trajet> response =
                trajetController.evaluerPassager(1L, 4, "Bon passager");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getEvaluationNotePassager())
                .isEqualTo(4);
        assertThat(response.getBody().getEvaluationCommentairePassager())
                .isEqualTo("Bon passager");
    }

    @Test
    void evaluerPassager_retourne200SansCommentaire() {
        trajet.setEvaluationNotePassager(2);
        when(trajetService.evaluerPassager(1L, 2, null))
                .thenReturn(trajet);

        ResponseEntity<Trajet> response =
                trajetController.evaluerPassager(1L, 2, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getEvaluationNotePassager())
                .isEqualTo(2);
    }

    @Test
    void evaluerPassager_retourne400SiNoteInvalide() {
        when(trajetService.evaluerPassager(1L, 6, null))
                .thenThrow(new IllegalArgumentException());

        ResponseEntity<Trajet> response =
                trajetController.evaluerPassager(1L, 6, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void evaluerPassager_retourne400SiNoteTropBasse() {
        when(trajetService.evaluerPassager(1L, 0, null))
                .thenThrow(new IllegalArgumentException());

        ResponseEntity<Trajet> response =
                trajetController.evaluerPassager(1L, 0, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void evaluerPassager_retourne400SiTrajetInexistant() {
        when(trajetService.evaluerPassager(99L, 5, null))
                .thenThrow(new IllegalArgumentException());

        ResponseEntity<Trajet> response =
                trajetController.evaluerPassager(99L, 5, null);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}