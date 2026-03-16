package com.covoiturage.backend.annonce.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.DatePasseeException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;

@ExtendWith(MockitoExtension.class)
class AnnonceServiceTests {

    @Mock
    private AnnonceRepository annonceRepositoryMock;

    @Mock
    private UtilisateurService utilisateurServiceMock;

    @Mock
    private ReservationRepository reservationRepositoryMock;

    @InjectMocks
    private AnnonceService annonceService;

    private Utilisateur olivierDesjardins;

    // ========== CONSTANTES ==========
    private static final String PRENOM_OLIVIER = "Olivier";
    private static final String NOM_DESJARDINS = "Desjardins";
    private static final String EMAIL_OLIVIER = "olivier.desjardins@gmail.com";
    private static final String MONTREAL = "Montréal";
    private static final String QUEBEC = "Québec";
    private static final String LAVAL_STATION = "Laval, Station Cartier";
    private static final int QUATRE_PLACES = 4;
    private static final double PRIX_25 = 25.0;

    @BeforeEach
    void setUp() {
        olivierDesjardins = new Utilisateur(PRENOM_OLIVIER, NOM_DESJARDINS,
            EMAIL_OLIVIER);
    }

    // ========== TESTS CRÉATION ANNONCE ==========

    @Test
    void testCreerAnnonceSucces() {
        when(utilisateurServiceMock.rechercherOuCreerUtilisateur(PRENOM_OLIVIER,
            NOM_DESJARDINS)).thenReturn(olivierDesjardins);
        when(annonceRepositoryMock
            .findByConducteurIdAndDateHeureDepartBetween(any(), any(), any()))
                .thenReturn(List.of());

        Annonce annonce = new Annonce();
        annonce.setLieuDepart("Montréal, Station square-Victoria");
        annonce.setLieuArrivee("Chicoutimi, Gare");
        annonce.setDateHeureDepart(LocalDateTime.of(2027, 3, 4, 7, 0));
        annonce.setNombrePlacesTotal(QUATRE_PLACES);
        annonce.setPrixParPlace(27.0);
        annonce.setDescription(null);

        annonceService.creerAnnonce(annonce, PRENOM_OLIVIER, NOM_DESJARDINS);
        verify(annonceRepositoryMock).save(annonce);
    }

    @Test
    void testCreerAnnonceLanceExceptionSiLieuxIdentiques() {
        Annonce annonce = new Annonce();
        annonce.setLieuDepart(LAVAL_STATION);
        annonce.setLieuArrivee(LAVAL_STATION);
        annonce.setDateHeureDepart(LocalDateTime.of(2027, 4, 4, 8, 0));
        annonce.setNombrePlacesTotal(QUATRE_PLACES);
        annonce.setPrixParPlace(15.0);
        annonce.setDescription(null);

        assertThrows(LieuxIdentiquesException.class, () -> annonceService
            .creerAnnonce(annonce, PRENOM_OLIVIER, NOM_DESJARDINS));
        verifyNoInteractions(annonceRepositoryMock);
    }

    @Test
    void testCreerAnnonceLanceExceptionSiChevauchement() {
        when(utilisateurServiceMock.rechercherOuCreerUtilisateur(PRENOM_OLIVIER,
            NOM_DESJARDINS)).thenReturn(olivierDesjardins);
        when(annonceRepositoryMock
            .findByConducteurIdAndDateHeureDepartBetween(any(), any(), any()))
                .thenReturn(List.of(new Annonce()));

        Annonce annonce = new Annonce();
        annonce.setLieuDepart(MONTREAL);
        annonce.setLieuArrivee(QUEBEC);
        annonce.setDateHeureDepart(LocalDateTime.of(2027, 3, 1, 8, 0));
        annonce.setNombrePlacesTotal(QUATRE_PLACES);
        annonce.setPrixParPlace(PRIX_25);
        annonce.setDescription(null);

        assertThrows(ChevauchementTrajetsException.class, () -> annonceService
            .creerAnnonce(annonce, PRENOM_OLIVIER, NOM_DESJARDINS));
        verify(annonceRepositoryMock, never()).save(any(Annonce.class));
    }

    @Test
    void testCreerAnnonceDatePassee() {
        Annonce annonce = new Annonce();
        annonce.setLieuDepart(MONTREAL);
        annonce.setLieuArrivee(QUEBEC);
        annonce.setDateHeureDepart(LocalDateTime.now().minusDays(1));
        annonce.setNombrePlacesTotal(QUATRE_PLACES);
        annonce.setPrixParPlace(PRIX_25);

        assertThrows(DatePasseeException.class, () -> annonceService
            .creerAnnonce(annonce, PRENOM_OLIVIER, NOM_DESJARDINS));

        verify(annonceRepositoryMock, never()).save(any());
    }

    @Test
    void testLieuxIdentiques() {
        Annonce annonce = new Annonce();
        annonce.setLieuDepart(MONTREAL);
        annonce.setLieuArrivee(MONTREAL);
        annonce.setDateHeureDepart(LocalDateTime.now().plusDays(1));
        annonce.setNombrePlacesTotal(QUATRE_PLACES);
        annonce.setPrixParPlace(PRIX_25);

        assertThrows(LieuxIdentiquesException.class, () -> annonceService
            .creerAnnonce(annonce, PRENOM_OLIVIER, NOM_DESJARDINS));

        verify(annonceRepositoryMock, never()).save(any());
    }

    // ========== TESTS CONSULTATION ==========

    @Test
    void testGetAll() {
        List<Annonce> mockAnnonces = Arrays.asList(new Annonce(),
            new Annonce());
        when(annonceRepositoryMock.findAll()).thenReturn(mockAnnonces);

        List<Annonce> result = annonceService.getAll();

        assertNotNull(result);
        assertEquals(2, result.size());
        verify(annonceRepositoryMock).findAll();
    }

    @Test
    void testGetAnnoncesDuConducteur() {
        List<Annonce> mockAnnonces = Arrays.asList(new Annonce());
        when(annonceRepositoryMock.findByConducteurId(1L))
            .thenReturn(mockAnnonces);

        List<Annonce> result = annonceService.getAnnoncesDuConducteur(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(annonceRepositoryMock).findByConducteurId(1L);
    }

    @Test
    void testRechercherAnnonces() {
        LocalDateTime date = LocalDateTime.now().plusDays(1);
        List<Annonce> mockAnnonces = Arrays.asList(new Annonce());

        when(annonceRepositoryMock
            .findByLieuDepartAndLieuArriveeAndDateHeureDepartAfterAndNombrePlacesRestantesGreaterThan(
                eq(MONTREAL), eq(QUEBEC), any(LocalDateTime.class), eq(0)))
                    .thenReturn(mockAnnonces);

        List<Annonce> result = annonceService.rechercherAnnonces(MONTREAL,
            QUEBEC, date);

        assertNotNull(result);
        assertEquals(1, result.size());
    }

    @Test
    void testGetAnnonceByIdExiste() {
        Annonce annonce = new Annonce();
        annonce.setId(1L);
        when(annonceRepositoryMock.findById(1L))
            .thenReturn(Optional.of(annonce));

        Annonce result = annonceService.getAnnonceById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void testGetAnnonceByIdNonTrouvee() {
        when(annonceRepositoryMock.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
            () -> annonceService.getAnnonceById(999L));
    }

    @Test
    void supprimerAnnonceSupprimeReservationsEtAnnonce() {
        Annonce annonce = new Annonce();
        annonce.setId(1L);

        Reservation reservation = new Reservation();
        reservation.setStatut("ACCEPTEE");

        when(annonceRepositoryMock.findById(1L))
            .thenReturn(Optional.of(annonce));

        when(reservationRepositoryMock.findByAnnonceId(1L))
            .thenReturn(List.of(reservation));

        annonceService.supprimerAnnonce(1L);

        verify(reservationRepositoryMock).deleteByAnnonceId(1L);
        verify(annonceRepositoryMock).deleteById(1L);
    }

    @Test
    void modifierAnnonceSucces() {

        Annonce annonceExistante = new Annonce();
        annonceExistante.setId(1L);
        annonceExistante.setLieuDepart("Montreal");
        annonceExistante.setLieuArrivee("Quebec");
        annonceExistante.setDateHeureDepart(LocalDateTime.now().plusDays(5));
        annonceExistante.setNombrePlacesTotal(4);

        Annonce annonceModifiee = new Annonce();
        annonceModifiee.setLieuDepart("Montreal");
        annonceModifiee.setLieuArrivee("Toronto");
        annonceModifiee.setDateHeureDepart(LocalDateTime.now().plusDays(6));
        annonceModifiee.setNombrePlacesTotal(4);
        annonceModifiee.setPrixParPlace(20);

        when(annonceRepositoryMock.findById(1L))
            .thenReturn(Optional.of(annonceExistante));

        when(reservationRepositoryMock
            .findReservationsAccepteesParAnnoncePourReduction(1L))
            .thenReturn(List.of());

        annonceService.modifierAnnonce(1L, annonceModifiee);

        verify(annonceRepositoryMock).save(any(Annonce.class));
    }
}