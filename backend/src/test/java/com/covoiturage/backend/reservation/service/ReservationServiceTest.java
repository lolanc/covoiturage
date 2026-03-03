package com.covoiturage.backend.reservation.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.reservation.exception.ConducteurNonAutoriseException;
import com.covoiturage.backend.reservation.exception.PlacesInsuffisantesException;
import com.covoiturage.backend.reservation.exception.ReservationNotFoundException;
import com.covoiturage.backend.reservation.exception.ReservationStatutInvalideException;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

/**
 * Tests unitaires pour le ReservationService.
 * 
 * Ces tests couvrent toutes les fonctionnalités du service :
 * - Consultation des réservations (conducteur et passager)
 * - Création de réservations
 * - Acceptation et refus de réservations
 * - Annulation de réservations
 * 
 * @see ReservationService
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private AnnonceRepository annonceRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Utilisateur conducteur;
    private Utilisateur passager;
    private Annonce annonce;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        conducteur = new Utilisateur();
        passager = new Utilisateur();
        annonce = new Annonce();
        reservation = new Reservation();
        
        setField(conducteur, "id", 1L);
        setField(passager, "id", 2L);
        setField(annonce, "id", 1L);
        setField(reservation, "idReservation", 1L);
        
        annonce.setConducteur(conducteur);
        annonce.setLieuDepart("Montréal");
        annonce.setLieuArrivee("Québec");
        annonce.setNombrePlacesTotal(4);
        annonce.setNombrePlacesRestantes(3);
        annonce.setPrixParPlace(25.0);
        annonce.setDateHeureDepart(LocalDateTime.now().plusDays(1));
        annonce.setDateHeureCreation(LocalDateTime.now());

        reservation.setAnnonce(annonce);
        reservation.setPassager(passager);
        reservation.setStatut("EN ATTENTE");
        reservation.setNombrePlaces(2);
        reservation.setDateHeureReservation(LocalDateTime.now());
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testObtenirReservationParId_Existe() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        Optional<Reservation> result = reservationService.obtenirReservationParId(1L);
        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getIdReservation());
    }

    @Test
    void testGetReservationsEnAttente() {
        List<Reservation> mockList = Arrays.asList(reservation);
        when(reservationRepository.findReservationsEnAttenteParConducteur(1L)).thenReturn(mockList);
        List<Reservation> result = reservationService.getReservationsEnAttente(1L);
        assertEquals(1, result.size());
        assertEquals("EN ATTENTE", result.get(0).getStatut());
    }

    @Test
    void testGetReservationsAcceptees() {
        List<Reservation> mockList = Arrays.asList(reservation);
        when(reservationRepository.findReservationsAccepteesParConducteur(1L)).thenReturn(mockList);
        List<Reservation> result = reservationService.getReservationsAcceptees(1L);
        assertNotNull(result);
    }

    @Test
    void testCountReservationsEnAttente() {
        when(reservationRepository.countReservationsEnAttenteParConducteur(1L)).thenReturn(3L);
        long count = reservationService.countReservationsEnAttente(1L);
        assertEquals(3L, count);
    }

    @Test
    void testGetReservationsEnAttentePassager() {
        List<Reservation> mockList = Arrays.asList(reservation);
        when(reservationRepository.findReservationsEnAttenteParPassager(2L)).thenReturn(mockList);
        List<Reservation> result = reservationService.getReservationsEnAttentePassager(2L);
        assertNotNull(result);
    }

    @Test
    void testGetReservationsAccepteesPassager() {
        List<Reservation> mockList = Arrays.asList(reservation);
        when(reservationRepository.findReservationsAccepteesParPassager(2L)).thenReturn(mockList);
        List<Reservation> result = reservationService.getReservationsAccepteesPassager(2L);
        assertNotNull(result);
    }

    @Test
    void testCreerReservation_Succes() {
        Long utilisateurId = 1L;
        Long annonceId = 2L;

        Annonce annonce = new Annonce();
        annonce.setId(annonceId);
        annonce.setNombrePlacesRestantes(3);

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(utilisateurId);

        when(annonceRepository.findById(annonceId)).thenReturn(Optional.of(annonce));
        when(utilisateurRepository.findById(utilisateurId)).thenReturn(Optional.of(utilisateur));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArguments()[0]);

        Reservation reservation = reservationService.reserver(utilisateurId, 2, annonceId);
        
        assertNotNull(reservation);
        assertEquals("EN ATTENTE", reservation.getStatut());
        assertEquals(3, annonce.getNombrePlacesRestantes());
        verify(reservationRepository).save(any());
        verify(annonceRepository, never()).save(any());
    }

    @Test
    void testCreerReservation_PlacesInsuffisantes() {
        Long annonceId = 2L;
        Long utilisateurId = 1L;

        Annonce annonce = new Annonce();
        annonce.setNombrePlacesRestantes(1);
        annonce.setId(annonceId);

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(utilisateurId);

        when(annonceRepository.findById(annonceId)).thenReturn(Optional.of(annonce));
        when(utilisateurRepository.findById(utilisateurId)).thenReturn(Optional.of(utilisateur));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> reservationService.reserver(utilisateurId, 2, annonceId));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(1, annonce.getNombrePlacesRestantes());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void testCreerReservation_UtilisateurNonTrouve() {
        Long annonceId = 1L;
        
        Annonce annonce = new Annonce();
        annonce.setId(annonceId);
        annonce.setNombrePlacesRestantes(3);
        when(annonceRepository.findById(annonceId)).thenReturn(Optional.of(annonce));
        
        when(utilisateurRepository.findById(any())).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> reservationService.reserver(999L, 1, annonceId));
        
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getReason().contains("Utilisateur"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void testCreerReservation_AnnonceNonTrouvee() {
        Long utilisateurId = 2L;
        Long annonceId = 999L;

        when(annonceRepository.findById(annonceId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> reservationService.reserver(utilisateurId, 2, annonceId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getReason().contains("Annonce"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void testAccepterReservation_Succes() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);
        when(annonceRepository.save(any(Annonce.class))).thenReturn(annonce);

        Reservation result = reservationService.accepterReservation(1L, 1L);

        assertEquals("ACCEPTEE", result.getStatut());
        assertNotNull(result.getDateHeureDecision());
        assertEquals(1, annonce.getNombrePlacesRestantes());
        verify(annonceRepository).save(annonce);
        verify(reservationRepository).save(reservation);
    }

    @Test
    void testAccepterReservation_ReservationInexistante() {
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ReservationNotFoundException.class, 
            () -> reservationService.accepterReservation(999L, 1L));
    }

    @Test
    void testAccepterReservation_ConducteurNonAutorise() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        assertThrows(ConducteurNonAutoriseException.class, 
            () -> reservationService.accepterReservation(1L, 999L));
    }

    @Test
    void testAccepterReservation_StatutInvalide() {
        reservation.setStatut("ACCEPTEE");
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        assertThrows(ReservationStatutInvalideException.class, 
            () -> reservationService.accepterReservation(1L, 1L));
    }

    @Test
    void testAccepterReservation_PlacesInsuffisantes() {
        annonce.setNombrePlacesRestantes(1);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        assertThrows(PlacesInsuffisantesException.class, 
            () -> reservationService.accepterReservation(1L, 1L));
    }

    @Test
    void testRefuserReservation_Succes() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class))).thenReturn(reservation);

        Reservation result = reservationService.refuserReservation(1L, 1L);

        assertEquals("REFUSEE", result.getStatut());
        assertNotNull(result.getDateHeureDecision());
        verify(reservationRepository).save(reservation);
        verify(annonceRepository, never()).save(any());
    }

    @Test
    void testRefuserReservation_ReservationInexistante() {
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ReservationNotFoundException.class, 
            () -> reservationService.refuserReservation(999L, 1L));
    }

    @Test
    void testAnnulerReservation_ReservationEnAttente() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        reservationService.annulerReservation(1L);

        verify(reservationRepository).delete(reservation);
        verify(annonceRepository, never()).save(any());
    }

    @Test
    void testAnnulerReservation_ReservationAcceptee() {
        reservation.setStatut("ACCEPTEE");
        annonce.setNombrePlacesRestantes(1);
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(reservation));

        reservationService.annulerReservation(1L);

        assertEquals(3, annonce.getNombrePlacesRestantes());
        verify(annonceRepository).save(annonce);
        verify(reservationRepository).delete(reservation);
    }

    @Test
    void testAnnulerReservation_ReservationInexistante() {
        when(reservationRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(ReservationNotFoundException.class, 
            () -> reservationService.annulerReservation(999L));
    }
}