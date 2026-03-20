package com.covoiturage.backend.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.reservation.service.ReservationService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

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
    private AnnonceRepository annonceRepository;
    
    @Mock
    private UtilisateurRepository utilisateurRepository;
    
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
    @Test
    void testAccepterReservation_Success() {
        // GIVEN
        Long reservationId = 1L;
        Long conducteurId = 10L;

        Utilisateur conducteur = new Utilisateur();
        conducteur.setId(conducteurId);

        Annonce annonce = new Annonce();
        annonce.setConducteur(conducteur);
        annonce.setNombrePlacesRestantes(4);
        annonce.setDateHeureDepart(LocalDateTime.now().plusDays(1));

        Reservation reservation = new Reservation();
        reservation.setId(reservationId);
        reservation.setAnnonce(annonce);
        reservation.setStatut("EN ATTENTE");
        reservation.setNombrePlaces(2);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(annonceRepository.save(annonce)).thenReturn(annonce);
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        // WHEN
        Reservation result = reservationService.accepterReservation(reservationId, conducteurId);

        // THEN
        assertThat(result.getStatut()).isEqualTo("ACCEPTEE");
        assertThat(annonce.getNombrePlacesRestantes()).isEqualTo(2);
        assertThat(result.getDateHeureDecision()).isNotNull();
    }
    @Test
    void testRefuserReservation_Success() {
        Long reservationId = 1L;
        Long conducteurId = 10L;

        Utilisateur conducteur = new Utilisateur();
        conducteur.setId(conducteurId);

        Annonce annonce = new Annonce();
        annonce.setConducteur(conducteur);

        Reservation reservation = new Reservation();
        reservation.setAnnonce(annonce);
        reservation.setStatut("EN ATTENTE");

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        Reservation result = reservationService.refuserReservation(reservationId, conducteurId);

        assertThat(result.getStatut()).isEqualTo("REFUSEE");
    }

    /**
     * Teste l'annulation d'une réservation acceptée.
     * Vérifie que les places sont bien rendues à l'annonce.
     */
    @Test
    void testAnnulerReservation_Acceptee() {
        Long reservationId = 1L;
        Annonce annonce = new Annonce();
        annonce.setNombrePlacesRestantes(2);

        Reservation reservation = new Reservation();
        reservation.setAnnonce(annonce);
        reservation.setStatut("ACCEPTEE");
        reservation.setNombrePlaces(2);

        when(reservationRepository.findById(reservationId)).thenReturn(Optional.of(reservation));

        reservationService.annulerReservation(reservationId);

        assertThat(annonce.getNombrePlacesRestantes()).isEqualTo(4);
        verify(reservationRepository).delete(reservation);
    }

    /**
     * Teste la création d'une nouvelle réservation (méthode reserver).
     */
    @Test
    void testReserver_Success() {
        Long utilisateurId = 1L;
        Long annonceId = 2L;
        int nbPlaces = 2;

        Utilisateur passager = new Utilisateur();
        Annonce annonce = new Annonce();
        annonce.setNombrePlacesRestantes(5);

        when(annonceRepository.findById(annonceId)).thenReturn(Optional.of(annonce));
        when(utilisateurRepository.findById(utilisateurId)).thenReturn(Optional.of(passager));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArguments()[0]);

        Reservation result = reservationService.reserver(utilisateurId, nbPlaces, annonceId);

        assertThat(result).isNotNull();
        assertThat(result.getStatut()).isEqualTo("EN ATTENTE");
        assertThat(result.getNombrePlaces()).isEqualTo(nbPlaces);
        assertThat(result.getPassager()).isEqualTo(passager);
    }
}