package com.covoiturage.backend.messagerie.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.messagerie.model.Messagerie;
import com.covoiturage.backend.messagerie.repository.MessagerieRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

/**
 * Tests unitaires du service de messagerie.
 *
 * Cette classe vérifie le bon fonctionnement des méthodes d'envoi
 * de courriels ainsi que la logique de création, désactivation
 * et sécurisation des messageries liées aux réservations.
 */
@ExtendWith(MockitoExtension.class)
class MessagerieServiceTest {

    @Mock
    private EmailService emailService;

    @Mock
    private MessagerieRepository messagerieRepository;

    @InjectMocks
    private MessagerieService messagerieService;

    private Reservation reservation;
    private Utilisateur passager;
    private Utilisateur conducteur;
    private Annonce annonce;

    /**
     * Initialise les objets nécessaires avant chaque test.
     */
    @BeforeEach
    void setUp() {
        passager = new Utilisateur("Marie", "Diallo", "marie@test.com");
        passager.setId(2L);

        conducteur = new Utilisateur("Jean", "Barry", "jean@test.com");
        conducteur.setId(1L);

        annonce = new Annonce();
        annonce.setLieuDepart("Montréal");
        annonce.setLieuArrivee("Québec");
        annonce.setDateHeureDepart(LocalDateTime.now().plusDays(1));
        annonce.setPrixParPlace(25.0);
        annonce.setConducteur(conducteur);

        reservation = new Reservation();
        reservation.setIdReservation(10L);
        reservation.setAnnonce(annonce);
        reservation.setPassager(passager);
        reservation.setNombrePlaces(2);
    }

    /**
     * Vérifie qu'un email de test est bien envoyé.
     */
    @Test
    void testEnvoyerEmailTest() {
        messagerieService.envoyerEmailTest("test@email.com");

        verify(emailService).envoyerCourriel(
                eq("test@email.com"),
                eq("Test Email GoRide"),
                anyString());
    }

    /**
     * Vérifie l'envoi d'un email lorsque la réservation est acceptée.
     */
    @Test
    void testEnvoyerEmailReservationAcceptee() {
        messagerieService.envoyerEmailReservationAcceptee(reservation);

        verify(emailService).envoyerCourriel(
                eq(passager.getEmail()),
                eq("Votre réservation a été acceptée"),
                anyString());
    }

    /**
     * Vérifie l'envoi d'un email lorsque la réservation est refusée.
     */
    @Test
    void testEnvoyerEmailReservationRefusee() {
        messagerieService.envoyerEmailReservationRefusee(reservation);

        verify(emailService).envoyerCourriel(
                eq(passager.getEmail()),
                eq("Réservation refusée"),
                anyString());
    }

    /**
     * Vérifie l'envoi d'un email lorsque la réservation est annulée.
     */
    @Test
    void testEnvoyerEmailReservationAnnulee() {
        messagerieService.envoyerEmailReservationAnnulee(reservation);

        verify(emailService).envoyerCourriel(
                eq(passager.getEmail()),
                eq("Réservation annulée"),
                anyString());
    }

    /**
     * Vérifie l'envoi d'un email lorsque l'annonce est modifiée.
     */
    @Test
    void testEnvoyerEmailAnnonceModifiee() {
        messagerieService.envoyerEmailAnnonceModifiee(reservation);

        verify(emailService).envoyerCourriel(
                eq(passager.getEmail()),
                eq("Annonce modifiée"),
                anyString());
    }

    /**
     * Vérifie l'envoi d'un email lorsque l'annonce est supprimée.
     */
    @Test
    void testEnvoyerEmailAnnonceSupprimee() {
        messagerieService.envoyerEmailAnnonceSupprimee(reservation);

        verify(emailService).envoyerCourriel(
                eq(passager.getEmail()),
                eq("Annonce supprimée"),
                anyString());
    }

    /**
     * Vérifie l'envoi d'un email lorsque le passager annule la réservation.
     */
    @Test
    void testEnvoyerEmailReservationAnnuleeConducteur() {
        messagerieService.envoyerEmailReservationAnnuleeConducteur(reservation);

        verify(emailService).envoyerCourriel(
                eq(conducteur.getEmail()),
                eq("Un passager a annulé sa réservation"),
                anyString());
    }

    /**
     * Vérifie qu'une exception est levée si les données de réservation
     * sont incomplètes.
     */
    @Test
    void testReservationInvalide() {
        Reservation reservationVide = new Reservation();

        assertThrows(RuntimeException.class,
                () -> messagerieService
                        .envoyerEmailReservationAcceptee(reservationVide));
    }

    /**
     * Vérifie qu'une exception est levée lorsque le passager
     * est absent de la réservation.
     */
    @Test
    void testEnvoyerEmailReservationAccepteeSansPassager() {
        Reservation reservationSansPassager = new Reservation();
        reservationSansPassager.setAnnonce(annonce);

        assertThrows(RuntimeException.class,
                () -> messagerieService
                        .envoyerEmailReservationAcceptee(
                                reservationSansPassager));
    }

    /**
     * Vérifie qu'une messagerie est créée pour une réservation
     * qui n'en possède pas encore.
     */
    @Test
    void testCreerMessageriePourReservation() {
        when(messagerieRepository.existsByReservationId(
                reservation.getIdReservation())).thenReturn(false);

        messagerieService.creerMessageriePourReservation(reservation);

        ArgumentCaptor<Messagerie> captor = ArgumentCaptor.forClass(Messagerie.class);

        verify(messagerieRepository).save(captor.capture());

        Messagerie messagerieSauvegardee = captor.getValue();
        assertNotNull(messagerieSauvegardee);
        assertSame(reservation, messagerieSauvegardee.getReservation());
        assertSame(conducteur, messagerieSauvegardee.getConducteur());
        assertSame(passager, messagerieSauvegardee.getPassager());
        assertEquals(true, messagerieSauvegardee.isActive());
    }

    /**
     * Vérifie qu'aucune messagerie en double n'est créée
     * si une messagerie existe déjà.
     */
    @Test
    void testCreerMessageriePourReservationSansDoublon() {
        when(messagerieRepository.existsByReservationId(
                reservation.getIdReservation())).thenReturn(true);

        messagerieService.creerMessageriePourReservation(reservation);

        verify(messagerieRepository, never()).save(any(Messagerie.class));
    }

    /**
     * Vérifie qu'une messagerie existante est désactivée
     * lors de l'annulation d'une réservation.
     */
    @Test
    void testDesactiverMessageriePourReservation() {
        Messagerie messagerie = new Messagerie();
        messagerie.setActive(true);

        when(messagerieRepository.findByReservationId(
                reservation.getIdReservation())).thenReturn(
                        Optional.of(messagerie));

        messagerieService.desactiverMessageriePourReservation(reservation);

        assertFalse(messagerie.isActive());
        verify(messagerieRepository).save(messagerie);
    }

    /**
     * Vérifie qu'aucune erreur n'est levée si aucune messagerie
     * n'est trouvée lors de la désactivation.
     */
    @Test
    void testDesactiverMessageriePourReservationSansMessagerie() {
        when(messagerieRepository.findByReservationId(
                reservation.getIdReservation())).thenReturn(Optional.empty());

        messagerieService.desactiverMessageriePourReservation(reservation);

        verify(messagerieRepository, never()).save(any(Messagerie.class));
    }

    /**
     * Vérifie qu'un utilisateur autorisé peut accéder
     * à une messagerie.
     */
    @Test
    void testObtenirMessagerieAccessibleUtilisateurAutorise() {
        Messagerie messagerie = new Messagerie();
        messagerie.setConducteur(conducteur);
        messagerie.setPassager(passager);
        messagerie.setActive(true);

        when(messagerieRepository.findById(1L))
                .thenReturn(Optional.of(messagerie));

        Messagerie resultat = messagerieService
                .obtenirMessagerieAccessible(1L, passager.getId());

        assertSame(messagerie, resultat);
    }

    /**
     * Vérifie qu'un utilisateur non concerné ne peut pas accéder
     * à une messagerie.
     */
    @Test
    void testObtenirMessagerieAccessibleUtilisateurNonAutorise() {
        Messagerie messagerie = new Messagerie();
        messagerie.setConducteur(conducteur);
        messagerie.setPassager(passager);
        messagerie.setActive(true);

        when(messagerieRepository.findById(1L))
                .thenReturn(Optional.of(messagerie));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> messagerieService
                        .obtenirMessagerieAccessible(1L, 999L));

        assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
    }

    /**
     * Vérifie qu'une messagerie active et accessible
     * peut être récupérée.
     */
    @Test
    void testObtenirMessagerieActiveAccessible() {
        Messagerie messagerie = new Messagerie();
        messagerie.setConducteur(conducteur);
        messagerie.setPassager(passager);
        messagerie.setActive(true);

        when(messagerieRepository.findById(1L))
                .thenReturn(Optional.of(messagerie));

        Messagerie resultat = messagerieService
                .obtenirMessagerieActiveAccessible(1L, conducteur.getId());

        assertSame(messagerie, resultat);
    }

    /**
     * Vérifie qu'une messagerie inactive ne peut pas être utilisée
     * pour l'envoi de messages.
     */
    @Test
    void testObtenirMessagerieActiveAccessibleMessagerieInactive() {
        Messagerie messagerie = new Messagerie();
        messagerie.setConducteur(conducteur);
        messagerie.setPassager(passager);
        messagerie.setActive(false);

        when(messagerieRepository.findById(1L))
                .thenReturn(Optional.of(messagerie));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> messagerieService
                        .obtenirMessagerieActiveAccessible(
                                1L,
                                conducteur.getId()));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}