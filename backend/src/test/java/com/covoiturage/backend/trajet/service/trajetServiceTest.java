package com.covoiturage.backend.trajet.service;

import java.util.List;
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
class TrajetServiceTest {

    @Mock
    private TrajetRepository trajetRepository;

    @InjectMocks
    private TrajetService trajetService;

    private Trajet trajet;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        reservation = new Reservation();
        trajet = new Trajet(reservation, "EN_COURS");
        trajet.setId(1L);
    }

    // ========== CONSULTATION ==========

    @Test
    void getHistoriqueConducteur_retourneListe() {
        when(trajetRepository.findTrajetsConducteur(1L))
                .thenReturn(List.of(trajet));

        List<Trajet> result = trajetService.getHistoriqueConducteur(1L);

        assertThat(result).hasSize(1);
        verify(trajetRepository).findTrajetsConducteur(1L);
    }

    @Test
    void getHistoriquePassager_retourneListe() {
        when(trajetRepository.findTrajetsPassager(2L))
                .thenReturn(List.of(trajet));

        List<Trajet> result = trajetService.getHistoriquePassager(2L);

        assertThat(result).hasSize(1);
        verify(trajetRepository).findTrajetsPassager(2L);
    }

    @Test
    void getTrajetsEnCoursConducteur_retourneListe() {
        when(trajetRepository.findTrajetsEnCoursConducteur(1L))
                .thenReturn(List.of(trajet));

        List<Trajet> result = trajetService.getTrajetsEnCoursConducteur(1L);

        assertThat(result).hasSize(1);
        verify(trajetRepository).findTrajetsEnCoursConducteur(1L);
    }

    @Test
    void getTrajetsEnCoursPassager_retourneListe() {
        when(trajetRepository.findTrajetsEnCoursPassager(2L))
                .thenReturn(List.of(trajet));

        List<Trajet> result = trajetService.getTrajetsEnCoursPassager(2L);

        assertThat(result).hasSize(1);
        verify(trajetRepository).findTrajetsEnCoursPassager(2L);
    }

    @Test
    void getTrajetById_retourneOptional() {
        when(trajetRepository.findById(1L))
                .thenReturn(Optional.of(trajet));

        Optional<Trajet> result = trajetService.getTrajetById(1L);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1L);
    }

    @Test
    void getTrajetById_retourneVideSiInexistant() {
        when(trajetRepository.findById(99L))
                .thenReturn(Optional.empty());

        Optional<Trajet> result = trajetService.getTrajetById(99L);

        assertThat(result).isEmpty();
    }

    // ========== CRÉATION ==========

    @Test
    void creerTrajet_sauvegardeetRetourne() {
        when(trajetRepository.save(any(Trajet.class))).thenReturn(trajet);

        Trajet result = trajetService.creerTrajet(reservation, "EN_COURS");

        assertThat(result).isNotNull();
        verify(trajetRepository).save(any(Trajet.class));
    }

    // ========== GESTION DU STATUT ==========

    @Test
    void terminerTrajet_metStatutATermine() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.terminerTrajet(1L);

        assertThat(result.getStatutTrajet()).isEqualTo("TERMINE");
        verify(trajetRepository).save(trajet);
    }

    @Test
    void terminerTrajet_lanceExceptionSiInexistant() {
        when(trajetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trajetService.terminerTrajet(99L))
                .isInstanceOf(TrajetNotFoundException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void annulerTrajet_metStatutAAnnule() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.annulerTrajet(1L);

        assertThat(result.getStatutTrajet()).isEqualTo("ANNULE");
        verify(trajetRepository).save(trajet);
    }

    @Test
    void annulerTrajet_lanceExceptionSiInexistant() {
        when(trajetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trajetService.annulerTrajet(99L))
                .isInstanceOf(TrajetNotFoundException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void terminerTrajetsAnnonce_metAjourStatutEnCours() {
        Trajet trajet2 = new Trajet(reservation, "ANNULE");
        trajet2.setId(2L);

        when(trajetRepository.findTrajetsByAnnonce(1L))
                .thenReturn(List.of(trajet, trajet2));
        when(trajetRepository.saveAll(any())).thenReturn(List.of(trajet));

        List<Trajet> result = trajetService.terminerTrajetsAnnonce(1L, "TERMINE");

        assertThat(trajet.getStatutTrajet()).isEqualTo("TERMINE");
        assertThat(trajet2.getStatutTrajet()).isEqualTo("ANNULE");
        verify(trajetRepository).saveAll(any());
    }

    @Test
    void terminerTrajetsAnnonce_lanceExceptionSiStatutInvalide() {
        assertThatThrownBy(
                () -> trajetService.terminerTrajetsAnnonce(1L, "INVALIDE"))
                .isInstanceOf(IllegalArgumentException.class);

        verify(trajetRepository, never()).findTrajetsByAnnonce(any());
    }

    @Test
    void terminerTrajetsAvecPresences_terminePresentsAbsenteLesAutres() {
        Trajet trajetPresent = new Trajet(reservation, "EN_COURS");
        trajetPresent.setId(1L);

        Reservation reservationAbsent = new Reservation();
        com.covoiturage.backend.utilisateur.model.Utilisateur passagerAbsent
                = new com.covoiturage.backend.utilisateur.model.Utilisateur();
        passagerAbsent.setId(99L);
        reservationAbsent.setPassager(passagerAbsent);

        Trajet trajetAbsent = new Trajet(reservationAbsent, "EN_COURS");
        trajetAbsent.setId(2L);

        com.covoiturage.backend.utilisateur.model.Utilisateur passagerPresent
                = new com.covoiturage.backend.utilisateur.model.Utilisateur();
        passagerPresent.setId(1L);
        reservation.setPassager(passagerPresent);

        when(trajetRepository.findTrajetsByAnnonce(1L))
                .thenReturn(List.of(trajetPresent, trajetAbsent));
        when(trajetRepository.saveAll(any()))
                .thenReturn(List.of(trajetPresent, trajetAbsent));

        trajetService.terminerTrajetsAvecPresences(1L, List.of(1L));

        assertThat(trajetPresent.getStatutTrajet()).isEqualTo("TERMINE");
        assertThat(trajetAbsent.getStatutTrajet()).isEqualTo("ABSENT");
    }

    // ========== ÉVALUATIONS ==========

    @Test
    void evaluerConducteur_enregistreLaNote() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerConducteur(1L, 5, "Excellent");

        assertThat(result.getEvaluationNoteConducteur()).isEqualTo(5);
        assertThat(result.getEvaluationCommentaireConducteur())
                .isEqualTo("Excellent");
        verify(trajetRepository).save(trajet);
    }

    @Test
    void evaluerConducteur_enregistreSansCommentaire() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerConducteur(1L, 4, null);

        assertThat(result.getEvaluationNoteConducteur()).isEqualTo(4);
        assertThat(result.getEvaluationCommentaireConducteur()).isNull();
    }

    @Test
    void evaluerConducteur_lanceExceptionSiNoteInvalide() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));

        assertThatThrownBy(() -> trajetService.evaluerConducteur(1L, 6, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> trajetService.evaluerConducteur(1L, 0, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> trajetService.evaluerConducteur(1L, null, null))
                .isInstanceOf(IllegalArgumentException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void evaluerConducteur_lanceExceptionSiTrajetInexistant() {
        when(trajetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trajetService.evaluerConducteur(99L, 5, null))
                .isInstanceOf(TrajetNotFoundException.class);
    }

    @Test
    void evaluerPassager_enregistreLaNote() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));
        when(trajetRepository.save(trajet)).thenReturn(trajet);

        Trajet result = trajetService.evaluerPassager(1L, 3, "Correct");

        assertThat(result.getEvaluationNotePassager()).isEqualTo(3);
        assertThat(result.getEvaluationCommentairePassager())
                .isEqualTo("Correct");
        verify(trajetRepository).save(trajet);
    }

    @Test
    void evaluerPassager_lanceExceptionSiNoteInvalide() {
        when(trajetRepository.findById(1L)).thenReturn(Optional.of(trajet));

        assertThatThrownBy(() -> trajetService.evaluerPassager(1L, 6, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> trajetService.evaluerPassager(1L, 0, null))
                .isInstanceOf(IllegalArgumentException.class);

        verify(trajetRepository, never()).save(any());
    }

    @Test
    void evaluerPassager_lanceExceptionSiTrajetInexistant() {
        when(trajetRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trajetService.evaluerPassager(99L, 5, null))
                .isInstanceOf(TrajetNotFoundException.class);
    }
}