package com.covoiturage.backend.trajet.service;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.trajet.exception.TrajetNotFoundException;
import com.covoiturage.backend.trajet.model.Trajet;
import com.covoiturage.backend.trajet.repository.TrajetRepository;

@ExtendWith(MockitoExtension.class)
class TrajetServiceEvaluationTest {

    @Mock
    private TrajetRepository trajetRepository;

    @InjectMocks
    private TrajetService trajetService;

    private Trajet trajet;

    @BeforeEach
    void setUp() {
        trajet = new Trajet(new Reservation(), "TERMINE");
        trajet.setId(1L);
    }

    // ========== EVALUER CONDUCTEUR ==========

    @Test
    void evaluerConducteur_enregistreNoteEtCommentaire() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerConducteur(1L, 5, "Excellent conducteur");

        assertThat(result.getEvaluationNoteConducteur()).isEqualTo(5);
        assertThat(result.getEvaluationCommentaireConducteur())
                .isEqualTo("Excellent conducteur");
        verify(trajetRepository).save(trajet);
    }

    @Test
    void evaluerConducteur_enregistreNoteMinimale() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerConducteur(1L, 1, null);

        assertThat(result.getEvaluationNoteConducteur()).isEqualTo(1);
        assertThat(result.getEvaluationCommentaireConducteur()).isNull();
    }

    @Test
    void evaluerConducteur_enregistreNoteMaximale() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerConducteur(1L, 5, null);

        assertThat(result.getEvaluationNoteConducteur()).isEqualTo(5);
    }

    @Test
    void evaluerConducteur_enregistreSansCommentaire() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerConducteur(1L, 3, null);

        assertThat(result.getEvaluationNoteConducteur()).isEqualTo(3);
        assertThat(result.getEvaluationCommentaireConducteur()).isNull();
        verify(trajetRepository).save(trajet);
    }

    @Test
    void evaluerConducteur_lanceExceptionSiNoteNulle() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));

        assertThatThrownBy(() -> trajetService.evaluerConducteur(1L, null, null))
                .isInstanceOf(IllegalArgumentException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void evaluerConducteur_lanceExceptionSiNoteTropBasse() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));

        assertThatThrownBy(() -> trajetService.evaluerConducteur(1L, 0, null))
                .isInstanceOf(IllegalArgumentException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void evaluerConducteur_lanceExceptionSiNoteTropHaute() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));

        assertThatThrownBy(() -> trajetService.evaluerConducteur(1L, 6, null))
                .isInstanceOf(IllegalArgumentException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void evaluerConducteur_lanceExceptionSiTrajetInexistant() {
        when(trajetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trajetService.evaluerConducteur(99L, 5, "Bien"))
                .isInstanceOf(TrajetNotFoundException.class);

        verify(trajetRepository, never()).save(any());
    }

    // ========== EVALUER PASSAGER ==========

    @Test
    void evaluerPassager_enregistreNoteEtCommentaire() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerPassager(1L, 4, "Bon passager");

        assertThat(result.getEvaluationNotePassager()).isEqualTo(4);
        assertThat(result.getEvaluationCommentairePassager())
                .isEqualTo("Bon passager");
        verify(trajetRepository).save(trajet);
    }

    @Test
    void evaluerPassager_enregistreNoteMinimale() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerPassager(1L, 1, null);

        assertThat(result.getEvaluationNotePassager()).isEqualTo(1);
        assertThat(result.getEvaluationCommentairePassager()).isNull();
    }

    @Test
    void evaluerPassager_enregistreNoteMaximale() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerPassager(1L, 5, null);

        assertThat(result.getEvaluationNotePassager()).isEqualTo(5);
    }

    @Test
    void evaluerPassager_enregistreSansCommentaire() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerPassager(1L, 2, null);

        assertThat(result.getEvaluationNotePassager()).isEqualTo(2);
        assertThat(result.getEvaluationCommentairePassager()).isNull();
        verify(trajetRepository).save(trajet);
    }

    @Test
    void evaluerPassager_lanceExceptionSiNoteNulle() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));

        assertThatThrownBy(() -> trajetService.evaluerPassager(1L, null, null))
                .isInstanceOf(IllegalArgumentException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void evaluerPassager_lanceExceptionSiNoteTropBasse() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));

        assertThatThrownBy(() -> trajetService.evaluerPassager(1L, 0, null))
                .isInstanceOf(IllegalArgumentException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void evaluerPassager_lanceExceptionSiNoteTropHaute() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));

        assertThatThrownBy(() -> trajetService.evaluerPassager(1L, 6, null))
                .isInstanceOf(IllegalArgumentException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void evaluerPassager_lanceExceptionSiTrajetInexistant() {
        when(trajetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trajetService.evaluerPassager(99L, 5, "Bien"))
                .isInstanceOf(TrajetNotFoundException.class);

        verify(trajetRepository, never()).save(any());
    }
}