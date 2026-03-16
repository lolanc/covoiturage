package com.covoiturage.backend.trajet.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.trajet.exception.TrajetNotFoundException;
import com.covoiturage.backend.trajet.model.Trajet;
import com.covoiturage.backend.trajet.repository.TrajetRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

@ExtendWith(MockitoExtension.class)
class TrajetServiceTest {

    @Mock
    private TrajetRepository trajetRepository;

    @InjectMocks
    private TrajetService trajetService;

    private Utilisateur conducteur;
    private Utilisateur passager;
    private Annonce annonce;
    private Reservation reservation;
    private Trajet trajet;

    // ========== CONSTANTES ==========
    private static final String STATUT_EN_COURS = "EN_COURS";
    private static final String STATUT_TERMINE = "TERMINE";
    private static final String STATUT_ABSENT = "ABSENT";
    private static final String STATUT_ANNULE = "ANNULE";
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
        annonce.setNombrePlacesTotal(4);
        annonce.setPrixParPlace(25.0);
        annonce.setConducteur(conducteur);

        reservation = new Reservation();
        reservation.setIdReservation(3L);
        reservation.setAnnonce(annonce);
        reservation.setPassager(passager);
        reservation.setNombrePlaces(1);
        reservation.setStatut("ACCEPTEE");

        trajet = new Trajet(reservation, STATUT_EN_COURS);
        trajet.setId(TRAJET_ID);
    }

    // ========== TESTS CONSULTATION ==========
    @Test
    void testGetHistoriqueConducteur() {
        when(trajetRepository.findTrajetsConducteur(CONDUCTEUR_ID))
                .thenReturn(Arrays.asList(trajet));

        List<Trajet> result = trajetService
                .getHistoriqueConducteur(CONDUCTEUR_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(trajetRepository).findTrajetsConducteur(CONDUCTEUR_ID);
    }

    @Test
    void testGetHistoriquePassager() {
        when(trajetRepository.findTrajetsPassager(PASSAGER_ID))
                .thenReturn(Arrays.asList(trajet));

        List<Trajet> result = trajetService
                .getHistoriquePassager(PASSAGER_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(trajetRepository).findTrajetsPassager(PASSAGER_ID);
    }

    @Test
    void testGetTrajetsEnCoursConducteur() {
        when(trajetRepository.findTrajetsEnCoursConducteur(CONDUCTEUR_ID))
                .thenReturn(Arrays.asList(trajet));

        List<Trajet> result = trajetService
                .getTrajetsEnCoursConducteur(CONDUCTEUR_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(trajetRepository).findTrajetsEnCoursConducteur(CONDUCTEUR_ID);
    }

    @Test
    void testGetTrajetsEnCoursPassager() {
        when(trajetRepository.findTrajetsEnCoursPassager(PASSAGER_ID))
                .thenReturn(Arrays.asList(trajet));

        List<Trajet> result = trajetService
                .getTrajetsEnCoursPassager(PASSAGER_ID);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(trajetRepository).findTrajetsEnCoursPassager(PASSAGER_ID);
    }

    @Test
    void testGetTrajetById() {
        when(trajetRepository.findById(TRAJET_ID))
                .thenReturn(Optional.of(trajet));

        Optional<Trajet> result = trajetService.getTrajetById(TRAJET_ID);

        assertTrue(result.isPresent());
        assertEquals(TRAJET_ID, result.get().getId());
        verify(trajetRepository).findById(TRAJET_ID);
    }

    @Test
    void testGetTrajetByIdNonTrouve() {
        when(trajetRepository.findById(999L))
                .thenReturn(Optional.empty());

        Optional<Trajet> result = trajetService.getTrajetById(999L);

        assertFalse(result.isPresent());
    }

    // ========== TESTS CRÉATION ==========
    @Test
    void testCreerTrajet() {
        Trajet nouveauTrajet = new Trajet(reservation, STATUT_EN_COURS);
        when(trajetRepository.save(any(Trajet.class)))
                .thenReturn(nouveauTrajet);

        Trajet result = trajetService.creerTrajet(reservation,
                STATUT_EN_COURS);

        assertNotNull(result);
        assertEquals(STATUT_EN_COURS, result.getStatutTrajet());
        verify(trajetRepository).save(any(Trajet.class));
    }

    // ========== TESTS GESTION DU STATUT ==========
    @Test
    void testTerminerTrajet() {
        when(trajetRepository.findById(TRAJET_ID))
                .thenReturn(Optional.of(trajet));
        when(trajetRepository.save(any(Trajet.class)))
                .thenReturn(trajet);

        Trajet result = trajetService.terminerTrajet(TRAJET_ID);

        assertNotNull(result);
        assertEquals(STATUT_TERMINE, result.getStatutTrajet());
        verify(trajetRepository).save(trajet);
    }

    @Test
    void testTerminerTrajetNonTrouve() {
        when(trajetRepository.findById(999L))
                .thenReturn(Optional.empty());

        TrajetNotFoundException exception = assertThrows(
                TrajetNotFoundException.class,
                () -> trajetService.terminerTrajet(999L)
        );

        assertNotNull(exception);
    }

    @Test
    void testAnnulerTrajet() {
        when(trajetRepository.findById(TRAJET_ID))
                .thenReturn(Optional.of(trajet));
        when(trajetRepository.save(any(Trajet.class)))
                .thenReturn(trajet);

        Trajet result = trajetService.annulerTrajet(TRAJET_ID);

        assertNotNull(result);
        assertEquals(STATUT_ANNULE, result.getStatutTrajet());
        verify(trajetRepository).save(trajet);
    }

    @Test
    void testTerminerTrajetsAnnonce() {
        List<Trajet> trajets = Arrays.asList(trajet);
        when(trajetRepository.findTrajetsByAnnonce(ANNONCE_ID))
                .thenReturn(trajets);
        when(trajetRepository.saveAll(anyList()))
                .thenReturn(trajets);

        List<Trajet> result = trajetService.terminerTrajetsAnnonce(
                ANNONCE_ID, STATUT_TERMINE);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(STATUT_TERMINE, trajets.get(0).getStatutTrajet());
        verify(trajetRepository).saveAll(trajets);
    }

    @Test
    void testTerminerTrajetsAnnonceAvecStatutInvalide() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trajetService.terminerTrajetsAnnonce(
                        ANNONCE_ID, "INVALIDE")
        );

        assertNotNull(exception);
        verify(trajetRepository, never()).saveAll(anyList());
    }

    @Test
    void testTerminerTrajetsAvecPresences() {
        // Créer un deuxième passager et trajet
        Utilisateur passager2 = new Utilisateur("Pierre", "Gagnon",
                "pierre@gmail.com");
        passager2.setId(3L);

        Reservation reservation2 = new Reservation();
        reservation2.setIdReservation(4L);
        reservation2.setAnnonce(annonce);
        reservation2.setPassager(passager2);
        reservation2.setStatut("ACCEPTEE");

        Trajet trajet2 = new Trajet(reservation2, STATUT_EN_COURS);
        trajet2.setId(11L);

        List<Trajet> trajets = Arrays.asList(trajet, trajet2);
        List<Long> passagersPresents = Arrays.asList(PASSAGER_ID);

        when(trajetRepository.findTrajetsByAnnonce(ANNONCE_ID))
                .thenReturn(trajets);
        when(trajetRepository.saveAll(anyList()))
                .thenReturn(trajets);

        List<Trajet> result = trajetService.terminerTrajetsAvecPresences(
                ANNONCE_ID, passagersPresents);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(STATUT_TERMINE, trajets.get(0).getStatutTrajet());
        assertEquals(STATUT_ABSENT, trajets.get(1).getStatutTrajet());
        verify(trajetRepository).saveAll(trajets);
    }

    // ========== TESTS ÉVALUATIONS ==========
    @Test
    void testEvaluerConducteur() {
        when(trajetRepository.findById(TRAJET_ID))
                .thenReturn(Optional.of(trajet));
        when(trajetRepository.save(any(Trajet.class)))
                .thenReturn(trajet);

        Trajet result = trajetService.evaluerConducteur(
                TRAJET_ID, 5, "Excellent conducteur");

        assertNotNull(result);
        assertEquals(5, result.getEvaluationNoteConducteur());
        assertEquals("Excellent conducteur",
                result.getEvaluationCommentaireConducteur());
        verify(trajetRepository).save(trajet);
    }

    @Test
    void testEvaluerConducteurAvecNoteInvalide() {
        when(trajetRepository.findById(TRAJET_ID))
                .thenReturn(Optional.of(trajet));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trajetService.evaluerConducteur(TRAJET_ID, 6,
                        "Note trop élevée")
        );

        assertNotNull(exception);
        verify(trajetRepository, never()).save(any());
    }

    @Test
    void testEvaluerConducteurAvecNoteNulle() {
        when(trajetRepository.findById(TRAJET_ID))
                .thenReturn(Optional.of(trajet));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trajetService.evaluerConducteur(TRAJET_ID, null,
                        "Note nulle")
        );

        assertNotNull(exception);
        verify(trajetRepository, never()).save(any());
    }

    @Test
    void testEvaluerPassager() {
        when(trajetRepository.findById(TRAJET_ID))
                .thenReturn(Optional.of(trajet));
        when(trajetRepository.save(any(Trajet.class)))
                .thenReturn(trajet);

        Trajet result = trajetService.evaluerPassager(
                TRAJET_ID, 4, "Bon passager");

        assertNotNull(result);
        assertEquals(4, result.getEvaluationNotePassager());
        assertEquals("Bon passager",
                result.getEvaluationCommentairePassager());
        verify(trajetRepository).save(trajet);
    }

    @Test
    void testEvaluerPassagerAvecNoteInvalide() {
        when(trajetRepository.findById(TRAJET_ID))
                .thenReturn(Optional.of(trajet));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> trajetService.evaluerPassager(TRAJET_ID, 0,
                        "Note trop basse")
        );

        assertNotNull(exception);
        verify(trajetRepository, never()).save(any());
    }

    @Test
    void testEvaluerPassagerSansCommentaire() {
        when(trajetRepository.findById(TRAJET_ID))
                .thenReturn(Optional.of(trajet));
        when(trajetRepository.save(any(Trajet.class)))
                .thenReturn(trajet);

        Trajet result = trajetService.evaluerPassager(TRAJET_ID, 3, null);

        assertNotNull(result);
        assertEquals(3, result.getEvaluationNotePassager());
        assertNull(result.getEvaluationCommentairePassager());
        verify(trajetRepository).save(trajet);
    }
}
