package com.covoiturage.backend.messagerie.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitaires du service de messagerie.
 *
 * Cette classe vérifie le bon fonctionnement des méthodes d'envoi de courriels
 * dans différents scénarios liés aux réservations.
 */
@ExtendWith(MockitoExtension.class)
class MessagerieServiceTest {

    @Mock
    private EmailService emailService;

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
        conducteur = new Utilisateur("Jean", "Barry", "jean@test.com");

        annonce = new Annonce();
        annonce.setLieuDepart("Montréal");
        annonce.setLieuArrivee("Québec");
        annonce.setDateHeureDepart(LocalDateTime.now());
        annonce.setPrixParPlace(25.0);
        annonce.setConducteur(conducteur);

        reservation = new Reservation();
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
     * Vérifie qu'une exception est levée si les données de réservation sont
     * incomplètes.
     */
    @Test
    void testReservationInvalide() {
        Reservation reservationVide = new Reservation();

        assertThrows(RuntimeException.class, () -> messagerieService
            .envoyerEmailReservationAcceptee(reservationVide));
    }

    /**
     * Vérifie qu'une exception est levée lorsque le passager est absent de la
     * réservation.
     */
    @Test
    void testEnvoyerEmailReservationAccepteeSansPassager() {
        Reservation reservationSansPassager = new Reservation();
        reservationSansPassager.setAnnonce(annonce);

        assertThrows(RuntimeException.class, () -> messagerieService
            .envoyerEmailReservationAcceptee(reservationSansPassager));
    }

    @Test
    void testEnvoyerEmailReinitialisationMotDePasse() {
        Utilisateur utilisateur = new Utilisateur("GoRide", "Test",
            "GoRideTest@test.com");

        doNothing().when(emailService).envoyerCourriel(
            eq(utilisateur.getEmail()),
            eq("Réinitialisation de votre mot de passe"),
            anyString());

        messagerieService.envoyerEmailReinitialisationMotDePasse(
            utilisateur,
            "token-de-test");

        verify(emailService).envoyerCourriel(
            eq(utilisateur.getEmail()),
            eq("Réinitialisation de votre mot de passe"),
            anyString());
    }
}