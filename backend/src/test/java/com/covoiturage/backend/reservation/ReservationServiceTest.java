package com.covoiturage.backend.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.reservation.service.ReservationService;

/**
 * Tests unitaires pour le ReservationService.
 * 
 * Ces tests utilisent Mockito pour isoler le service de sa dépendance
 * vers ReservationRepository. Chaque test vérifie le comportement du
 * service sans accéder à la base de données réelle.
 * 
 * Les scénarios testés couvrent toutes les méthodes du service liées
 * à la gestion des réservations pour les conducteurs et les passagers,
 * en distinguant les réservations en attente et les réservations acceptées.
 * 
 * @see ReservationService
 * @see ReservationRepository
 * @version 1.0
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationService reservationService;

    /**
     * Teste la récupération des réservations en attente pour un conducteur.
     * 
     * Simule le comportement du repository pour retourner une liste vide
     * et vérifie que le service transmet correctement l'appel et retourne
     * un résultat non nul.
     */
    @Test
    void testGetReservationsEnAttente() {
        List<Reservation> mockReservations = new ArrayList<>();
        when(reservationRepository.findReservationsEnAttenteParConducteur(1L))
                .thenReturn(mockReservations);

        List<Reservation> result = reservationService.getReservationsEnAttente(1L);

        assertThat(result).isNotNull();
    }

    /**
     * Teste la récupération des réservations acceptées pour un conducteur.
     * 
     * Vérifie que le service appelle correctement la méthode du repository
     * pour les réservations acceptées et retourne le résultat attendu.
     */
    @Test
    void testGetReservationsAcceptees() {
        List<Reservation> mockReservations = new ArrayList<>();
        when(reservationRepository.findReservationsAccepteesParConducteur(1L))
                .thenReturn(mockReservations);

        List<Reservation> result = reservationService.getReservationsAcceptees(1L);

        assertThat(result).isNotNull();
    }

    /**
     * Teste le comptage des réservations en attente pour un conducteur.
     * 
     * Simule un retour de 3 réservations du repository et vérifie que
     * le service retourne exactement cette valeur sans modification.
     */
    @Test
    void testCountReservationsEnAttente() {
        when(reservationRepository.countReservationsEnAttenteParConducteur(1L))
                .thenReturn(3L);

        long count = reservationService.countReservationsEnAttente(1L);

        assertThat(count).isEqualTo(3L);
    }

    /**
     * Teste la récupération des réservations en attente pour un passager.
     * 
     * Vérifie que le service délègue correctement l'appel au repository
     * avec l'identifiant du passager et retourne le résultat attendu.
     */
    @Test
    void testGetReservationsEnAttentePassager() {
        List<Reservation> mockReservations = new ArrayList<>();
        when(reservationRepository.findReservationsEnAttenteParPassager(2L))
                .thenReturn(mockReservations);

        List<Reservation> result = reservationService.getReservationsEnAttentePassager(2L);

        assertThat(result).isNotNull();
    }

    /**
     * Teste la récupération des réservations acceptées pour un passager.
     * 
     * Simule le comportement du repository pour les réservations acceptées
     * d'un passager et vérifie que le service retourne bien le résultat.
     */
    @Test
    void testGetReservationsAccepteesPassager() {
        List<Reservation> mockReservations = new ArrayList<>();
        when(reservationRepository.findReservationsAccepteesParPassager(2L))
                .thenReturn(mockReservations);

        List<Reservation> result = reservationService.getReservationsAccepteesPassager(2L);

        assertThat(result).isNotNull();
    }
}