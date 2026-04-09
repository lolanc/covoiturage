package com.covoiturage.backend.reservation.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import com.covoiturage.backend.exception.DatePasseeException;
import com.covoiturage.backend.messagerie.service.MessagerieService;
import com.covoiturage.backend.notification.service.NotificationService;
import com.covoiturage.backend.reservation.exception.ConducteurNonAutoriseException;
import com.covoiturage.backend.reservation.exception.PlacesInsuffisantesException;
import com.covoiturage.backend.reservation.exception.ReservationNotFoundException;
import com.covoiturage.backend.reservation.exception.ReservationStatutInvalideException;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private AnnonceRepository annonceRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private MessagerieService messagerieService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private ReservationService reservationService;

    private Annonce annonce;
    private Reservation reservation;

    private static final String MONTREAL = "Montréal";
    private static final String QUEBEC = "Québec";
    private static final String STATUT_EN_ATTENTE = "EN ATTENTE";
    private static final String STATUT_ACCEPTEE = "ACCEPTEE";
    private static final String STATUT_REFUSEE = "REFUSEE";
    private static final String STATUT_ANNULEE = "ANNULEE";
    private static final Long ID_CONDUCTEUR = 1L;
    private static final Long ID_PASSAGER = 2L;
    private static final Long ID_ANNONCE = 1L;
    private static final Long ID_RESERVATION = 1L;
    private static final Long ID_INEXISTANT = 999L;
    private static final int DEUX_PLACES = 2;
    private static final int TROIS_PLACES = 3;
    private static final int QUATRE_PLACES = 4;
    private static final int UNE_PLACE = 1;
    private static final double PRIX_25 = 25.0;

    @BeforeEach
    void init() {
        reservationService = new ReservationService(
                reservationRepository,
                annonceRepository,
                utilisateurRepository,
                messagerieService,
                notificationService);
    }

    @BeforeEach
    void setUp() {
        Utilisateur conducteur = new Utilisateur(
                "Jean",
                "Dupont",
                "jean@example.com");
        conducteur.setId(ID_CONDUCTEUR);

        Utilisateur passager = new Utilisateur(
                "Marie",
                "Martin",
                "marie@example.com");
        passager.setId(ID_PASSAGER);

        annonce = new Annonce(
                MONTREAL,
                QUEBEC,
                LocalDateTime.now().plusDays(1),
                QUATRE_PLACES,
                PRIX_25,
                null);

        annonce.setId(ID_ANNONCE);
        annonce.setConducteur(conducteur);
        annonce.setNombrePlacesRestantes(TROIS_PLACES);
        annonce.setDateHeureCreation(LocalDateTime.now());

        reservation = new Reservation();
        reservation.setIdReservation(ID_RESERVATION);
        reservation.setAnnonce(annonce);
        reservation.setPassager(passager);
        reservation.setStatut(STATUT_EN_ATTENTE);
        reservation.setNombrePlaces(DEUX_PLACES);
        reservation.setDateHeureReservation(LocalDateTime.now());
    }

    @Test
    void testObtenirReservationParIdExiste() {
        when(reservationRepository.findById(ID_RESERVATION))
                .thenReturn(Optional.of(reservation));

        Optional<Reservation> result = reservationService
                .obtenirReservationParId(ID_RESERVATION);

        assertTrue(result.isPresent());
        assertEquals(ID_RESERVATION, result.get().getIdReservation());
    }

    @Test
    void testObtenirReservationParIdInexistante() {
        when(reservationRepository.findById(ID_INEXISTANT))
                .thenReturn(Optional.empty());

        Optional<Reservation> result = reservationService
                .obtenirReservationParId(ID_INEXISTANT);

        assertFalse(result.isPresent());
    }

    @Test
    void testGetReservationsEnAttente() {
        List<Reservation> mockList = Arrays.asList(reservation);
        when(reservationRepository
                .findReservationsEnAttenteParConducteur(ID_CONDUCTEUR))
                .thenReturn(mockList);

        List<Reservation> result = reservationService
                .getReservationsEnAttente(ID_CONDUCTEUR);

        assertEquals(1, result.size());
        assertEquals(STATUT_EN_ATTENTE, result.get(0).getStatut());
    }

    @Test
    void testGetReservationsAcceptees() {
        List<Reservation> mockList = Arrays.asList(reservation);
        when(reservationRepository
                .findReservationsAccepteesParConducteur(ID_CONDUCTEUR))
                .thenReturn(mockList);

        List<Reservation> result = reservationService
                .getReservationsAcceptees(ID_CONDUCTEUR);

        assertNotNull(result);
    }

    @Test
    void testCountReservationsEnAttente() {
        when(reservationRepository
                .countReservationsEnAttenteParConducteur(ID_CONDUCTEUR))
                .thenReturn(3L);

        long count = reservationService
                .countReservationsEnAttente(ID_CONDUCTEUR);

        assertEquals(3L, count);
    }

    @Test
    void testGetReservationsEnAttentePassager() {
        List<Reservation> mockList = Arrays.asList(reservation);
        when(reservationRepository
                .findReservationsEnAttenteParPassager(ID_PASSAGER))
                .thenReturn(mockList);

        List<Reservation> result = reservationService
                .getReservationsEnAttentePassager(ID_PASSAGER);

        assertNotNull(result);
    }

    @Test
    void testGetReservationsAccepteesPassager() {
        List<Reservation> mockList = Arrays.asList(reservation);
        when(reservationRepository
                .findReservationsAccepteesParPassager(ID_PASSAGER))
                .thenReturn(mockList);

        List<Reservation> result = reservationService
                .getReservationsAccepteesPassager(ID_PASSAGER);

        assertNotNull(result);
    }

    @Test
    void testCreerReservationSucces() {
        Long annonceTestId = 2L;

        Annonce annonceTest = new Annonce(
                MONTREAL,
                QUEBEC,
                LocalDateTime.now().plusDays(1),
                QUATRE_PLACES,
                PRIX_25,
                null);
        annonceTest.setId(annonceTestId);
        annonceTest.setNombrePlacesRestantes(TROIS_PLACES);

        Utilisateur utilisateurTest = new Utilisateur(
                "Test",
                "User",
                "test@example.com");

        when(annonceRepository.findById(annonceTestId))
                .thenReturn(Optional.of(annonceTest));
        when(utilisateurRepository.findById(ID_CONDUCTEUR))
                .thenReturn(Optional.of(utilisateurTest));
        when(reservationRepository.save(any(Reservation.class)))
                .thenAnswer(i -> i.getArguments()[0]);

        Reservation resultat = reservationService.reserver(
                ID_CONDUCTEUR,
                DEUX_PLACES,
                annonceTestId);

        assertNotNull(resultat);
        assertEquals(STATUT_EN_ATTENTE, resultat.getStatut());
        assertEquals(TROIS_PLACES, annonceTest.getNombrePlacesRestantes());
        verify(reservationRepository).save(any());
        verify(annonceRepository, never()).save(any());
    }

    @Test
    void testCreerReservationPlacesInsuffisantes() {
        Long annonceTestId = 2L;

        Annonce annonceTest = new Annonce(
                MONTREAL,
                QUEBEC,
                LocalDateTime.now().plusDays(1),
                QUATRE_PLACES,
                PRIX_25,
                null);
        annonceTest.setId(annonceTestId);
        annonceTest.setNombrePlacesRestantes(UNE_PLACE);

        Utilisateur utilisateurTest = new Utilisateur(
                "Test",
                "User",
                "test@example.com");

        when(annonceRepository.findById(annonceTestId))
                .thenReturn(Optional.of(annonceTest));
        when(utilisateurRepository.findById(ID_CONDUCTEUR))
                .thenReturn(Optional.of(utilisateurTest));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reservationService.reserver(
                        ID_CONDUCTEUR,
                        DEUX_PLACES,
                        annonceTestId));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals(UNE_PLACE, annonceTest.getNombrePlacesRestantes());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void testCreerReservationUtilisateurNonTrouve() {
        Long annonceTestId = 2L;

        Annonce annonceTest = new Annonce(
                MONTREAL,
                QUEBEC,
                LocalDateTime.now().plusDays(1),
                QUATRE_PLACES,
                PRIX_25,
                null);
        annonceTest.setId(annonceTestId);
        annonceTest.setNombrePlacesRestantes(TROIS_PLACES);

        when(annonceRepository.findById(annonceTestId))
                .thenReturn(Optional.of(annonceTest));
        when(utilisateurRepository.findById(any()))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reservationService.reserver(
                        ID_INEXISTANT,
                        UNE_PLACE,
                        annonceTestId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getReason().contains("Utilisateur"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void testCreerReservationAnnonceNonTrouvee() {
        when(annonceRepository.findById(ID_INEXISTANT))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> reservationService.reserver(
                        ID_PASSAGER,
                        DEUX_PLACES,
                        ID_INEXISTANT));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertTrue(exception.getReason().contains("Annonce"));
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void testAccepterReservationSucces() {
        when(reservationRepository.findById(ID_RESERVATION))
                .thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class)))
                .thenReturn(reservation);
        when(annonceRepository.save(any(Annonce.class)))
                .thenReturn(annonce);

        Reservation result = reservationService
                .accepterReservation(ID_RESERVATION, ID_CONDUCTEUR);

        assertEquals(STATUT_ACCEPTEE, result.getStatut());
        assertNotNull(result.getDateHeureDecision());
        assertEquals(UNE_PLACE, annonce.getNombrePlacesRestantes());
        verify(annonceRepository).save(annonce);
        verify(reservationRepository).save(reservation);
        verify(messagerieService).creerMessageriePourReservation(reservation);
        verify(messagerieService).envoyerEmailReservationAcceptee(reservation);
        verify(notificationService)
                .creerNotificationReservationAcceptee(reservation);
    }

    @Test
    void testAccepterReservationReservationInexistante() {
        when(reservationRepository.findById(ID_INEXISTANT))
                .thenReturn(Optional.empty());

        assertThrows(
                ReservationNotFoundException.class,
                () -> reservationService.accepterReservation(
                        ID_INEXISTANT,
                        ID_CONDUCTEUR));
    }

    @Test
    void testAccepterReservationConducteurNonAutorise() {
        when(reservationRepository.findById(ID_RESERVATION))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                ConducteurNonAutoriseException.class,
                () -> reservationService.accepterReservation(
                        ID_RESERVATION,
                        ID_INEXISTANT));
    }

    @Test
    void testAccepterReservationStatutInvalide() {
        reservation.setStatut(STATUT_ACCEPTEE);
        when(reservationRepository.findById(ID_RESERVATION))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                ReservationStatutInvalideException.class,
                () -> reservationService.accepterReservation(
                        ID_RESERVATION,
                        ID_CONDUCTEUR));
    }

    @Test
    void testAccepterReservationPlacesInsuffisantes() {
        annonce.setNombrePlacesRestantes(UNE_PLACE);
        when(reservationRepository.findById(ID_RESERVATION))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                PlacesInsuffisantesException.class,
                () -> reservationService.accepterReservation(
                        ID_RESERVATION,
                        ID_CONDUCTEUR));
    }

    @Test
    void testAccepterReservationDatePassee() {
        annonce.setDateHeureDepart(LocalDateTime.now().minusDays(1));
        when(reservationRepository.findById(ID_RESERVATION))
                .thenReturn(Optional.of(reservation));

        assertThrows(
                DatePasseeException.class,
                () -> reservationService.accepterReservation(
                        ID_RESERVATION,
                        ID_CONDUCTEUR));

        verify(annonceRepository, never()).save(any());
        verify(reservationRepository, never()).save(any());
    }

    @Test
    void testRefuserReservationSucces() {
        when(reservationRepository.findById(ID_RESERVATION))
                .thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class)))
                .thenReturn(reservation);

        Reservation result = reservationService
                .refuserReservation(ID_RESERVATION, ID_CONDUCTEUR);

        assertEquals(STATUT_REFUSEE, result.getStatut());
        assertNotNull(result.getDateHeureDecision());
        verify(reservationRepository).save(reservation);
        verify(annonceRepository, never()).save(any());
        verify(messagerieService).envoyerEmailReservationRefusee(reservation);
        verify(notificationService)
                .creerNotificationReservationRefusee(reservation);
    }

    @Test
    void testRefuserReservationReservationInexistante() {
        when(reservationRepository.findById(ID_INEXISTANT))
                .thenReturn(Optional.empty());

        assertThrows(
                ReservationNotFoundException.class,
                () -> reservationService.refuserReservation(
                        ID_INEXISTANT,
                        ID_CONDUCTEUR));
    }

    @Test
    void testAnnulerReservationReservationEnAttente() {
        when(reservationRepository.findById(ID_RESERVATION))
                .thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class)))
                .thenReturn(reservation);

        reservationService.annulerReservation(ID_RESERVATION);

        assertEquals(STATUT_ANNULEE, reservation.getStatut());
        assertNotNull(reservation.getDateHeureDecision());

        verify(reservationRepository).save(reservation);
        verify(reservationRepository, never()).delete(any());
        verify(annonceRepository, never()).save(any());
        verify(messagerieService, never())
                .desactiverMessageriePourReservation(any());

        verify(messagerieService).envoyerEmailReservationAnnulee(reservation);
        verify(notificationService)
                .creerNotificationReservationAnnulee(reservation);
        verify(messagerieService)
                .envoyerEmailReservationAnnuleeConducteur(reservation);
        verify(notificationService)
                .creerNotificationReservationAnnuleeConducteur(reservation);
    }

    @Test
    void testAnnulerReservationReservationAcceptee() {
        reservation.setStatut(STATUT_ACCEPTEE);
        annonce.setNombrePlacesRestantes(UNE_PLACE);

        when(reservationRepository.findById(ID_RESERVATION))
                .thenReturn(Optional.of(reservation));
        when(reservationRepository.save(any(Reservation.class)))
                .thenReturn(reservation);

        reservationService.annulerReservation(ID_RESERVATION);

        assertEquals(TROIS_PLACES, annonce.getNombrePlacesRestantes());
        assertEquals(STATUT_ANNULEE, reservation.getStatut());
        assertNotNull(reservation.getDateHeureDecision());

        verify(annonceRepository).save(annonce);
        verify(messagerieService)
                .desactiverMessageriePourReservation(reservation);
        verify(reservationRepository).save(reservation);
        verify(reservationRepository, never()).delete(any());

        verify(messagerieService).envoyerEmailReservationAnnulee(reservation);
        verify(notificationService)
                .creerNotificationReservationAnnulee(reservation);
        verify(messagerieService)
                .envoyerEmailReservationAnnuleeConducteur(reservation);
        verify(notificationService)
                .creerNotificationReservationAnnuleeConducteur(reservation);
    }

    @Test
    void testAnnulerReservationReservationInexistante() {
        when(reservationRepository.findById(ID_INEXISTANT))
                .thenReturn(Optional.empty());

        assertThrows(
                ReservationNotFoundException.class,
                () -> reservationService.annulerReservation(ID_INEXISTANT));
    }
 @Test
void testRefuserReservationConducteurNonAutorise() {
    when(reservationRepository.findById(ID_RESERVATION))
            .thenReturn(Optional.of(reservation));

    assertThrows(
            ConducteurNonAutoriseException.class,
            () -> reservationService.refuserReservation(
                    ID_RESERVATION,
                    ID_INEXISTANT));
}
 @Test
void testRefuserReservationStatutInvalide() {
    reservation.setStatut(STATUT_ACCEPTEE);

    when(reservationRepository.findById(ID_RESERVATION))
            .thenReturn(Optional.of(reservation));

    assertThrows(
            ReservationStatutInvalideException.class,
            () -> reservationService.refuserReservation(
                    ID_RESERVATION,
                    ID_CONDUCTEUR));
}
 @Test
void testGetReservationsEnAttenteVide() {
    when(reservationRepository
            .findReservationsEnAttenteParConducteur(ID_CONDUCTEUR))
            .thenReturn(List.of());

    List<Reservation> result = reservationService
            .getReservationsEnAttente(ID_CONDUCTEUR);

    assertNotNull(result);
    assertTrue(result.isEmpty());
}
 @Test
void testCountReservationsEnAttenteZero() {
    when(reservationRepository
            .countReservationsEnAttenteParConducteur(ID_CONDUCTEUR))
            .thenReturn(0L);

    long count = reservationService
            .countReservationsEnAttente(ID_CONDUCTEUR);

    assertEquals(0L, count);
}
}
