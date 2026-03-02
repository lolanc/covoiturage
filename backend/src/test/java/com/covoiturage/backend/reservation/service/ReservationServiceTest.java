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

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.reservation.exception.ConducteurNonAutoriseException;
import com.covoiturage.backend.reservation.exception.PlacesInsuffisantesException;
import com.covoiturage.backend.reservation.exception.ReservationNotFoundException;
import com.covoiturage.backend.reservation.exception.ReservationStatutInvalideException;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private AnnonceRepository annonceRepository;

    @InjectMocks
    private ReservationService reservationService;

    private Utilisateur conducteur;
    private Utilisateur passager;
    private Annonce annonce;
    private Reservation reservation;

    @BeforeEach
    void setUp() {
        // Créer les entités avec des valeurs par défaut
        conducteur = new Utilisateur();
        passager = new Utilisateur();
        annonce = new Annonce();
        reservation = new Reservation();
        
        // Utiliser la réflexion pour définir les IDs (car pas de setters publics)
        setField(conducteur, "id", 1L);
        setField(passager, "id", 2L);
        setField(annonce, "id", 1L);
        setField(reservation, "idReservation", 1L);
        
        // Configurer l'annonce
        annonce.setConducteur(conducteur);
        annonce.setLieuDepart("Montréal");
        annonce.setLieuArrivee("Québec");
        annonce.setNombrePlacesTotal(4);
        annonce.setNombrePlacesRestantes(3);
        annonce.setPrixParPlace(25.0);
        annonce.setDateHeureDepart(LocalDateTime.now().plusDays(1));
        annonce.setDateHeureCreation(LocalDateTime.now());

        // Configurer la réservation
        reservation.setAnnonce(annonce);
        reservation.setPassager(passager);
        reservation.setStatut("EN ATTENTE");
        reservation.setNombrePlaces(2);
        reservation.setDateHeureReservation(LocalDateTime.now());
    }

    // Méthode helper pour définir les champs privés via réflexion
    private void setField(Object target, String fieldName, Object value) {
        try {
            var field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ========== TESTS DE CONSULTATION ==========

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
    void testCountReservationsEnAttente() {
        when(reservationRepository.countReservationsEnAttenteParConducteur(1L)).thenReturn(3L);
        long count = reservationService.countReservationsEnAttente(1L);
        assertEquals(3L, count);
    }

    // ========== TESTS D'ACCEPTATION ==========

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

    // ========== TESTS DE REFUS ==========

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

    // ========== TESTS D'ANNULATION ==========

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