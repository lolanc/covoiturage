package com.covoiturage.backend.messagerie.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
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
import com.covoiturage.backend.messagerie.model.Message;
import com.covoiturage.backend.messagerie.model.Messagerie;
import com.covoiturage.backend.messagerie.repository.MessageRepository;
import com.covoiturage.backend.messagerie.repository.MessagerieRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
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

        @Mock
        private MessageRepository messageRepository;

        @Mock
        private ReservationRepository reservationRepository;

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
         * Vérifie qu'un email accepté contient des informations utiles.
         */
        @Test
        void testEnvoyerEmailReservationAccepteeContientInfosReservation() {
                ArgumentCaptor<String> contenuCaptor = ArgumentCaptor.forClass(
                                String.class);

                messagerieService.envoyerEmailReservationAcceptee(reservation);

                verify(emailService).envoyerCourriel(
                                eq(passager.getEmail()),
                                eq("Votre réservation a été acceptée"),
                                contenuCaptor.capture());

                String contenu = contenuCaptor.getValue();
                assertNotNull(contenu);
                assertTrue(contenu.contains("Montréal"));
                assertTrue(contenu.contains("Québec"));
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

                assertThrows(RuntimeException.class,
                                () -> messagerieService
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
                when(messagerieRepository.findByReservationId(
                                reservation.getIdReservation()))
                                .thenReturn(Optional.empty());

                messagerieService.creerMessageriePourReservation(reservation);

                ArgumentCaptor<Messagerie> captor = ArgumentCaptor.forClass(
                                Messagerie.class);

                verify(messagerieRepository).save(captor.capture());

                Messagerie messagerieSauvegardee = captor.getValue();
                assertNotNull(messagerieSauvegardee);
                assertSame(reservation, messagerieSauvegardee.getReservation());
                assertSame(conducteur, messagerieSauvegardee.getConducteur());
                assertSame(passager, messagerieSauvegardee.getPassager());
                assertTrue(messagerieSauvegardee.isActive());
        }

        /**
         * Vérifie qu'aucune messagerie en double n'est créée
         * si une messagerie existe déjà.
         */
        @Test
        void testCreerMessageriePourReservationSansDoublon() {
                Messagerie messagerieExistante = new Messagerie();

                when(messagerieRepository.findByReservationId(
                                reservation.getIdReservation()))
                                .thenReturn(Optional.of(messagerieExistante));

                messagerieService.creerMessageriePourReservation(reservation);

                verify(messagerieRepository, never()).save(any(Messagerie.class));
        }

        /**
         * Vérifie qu'une exception est levée si la réservation est nulle.
         */
        @Test
        void testCreerMessageriePourReservationNulle() {
                assertThrows(RuntimeException.class,
                                () -> messagerieService.creerMessageriePourReservation(null));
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
         * Vérifie qu'une exception est levée si la réservation est nulle.
         */
        @Test
        void testDesactiverMessageriePourReservationNulle() {
                assertThrows(RuntimeException.class,
                                () -> messagerieService
                                                .desactiverMessageriePourReservation(null));
        }

        /**
         * Vérifie la récupération d'une messagerie par réservation.
         */
        @Test
        void testObtenirMessagerieParReservation() {
                Messagerie messagerie = new Messagerie();

                when(messagerieRepository.findByReservationId(10L))
                                .thenReturn(Optional.of(messagerie));

                Messagerie resultat = messagerieService
                                .obtenirMessagerieParReservation(10L);

                assertSame(messagerie, resultat);
        }

        /**
         * Vérifie qu'une exception est levée si la messagerie n'existe pas
         * pour une réservation donnée.
         */
        @Test
        void testObtenirMessagerieParReservationIntrouvable() {
                when(messagerieRepository.findByReservationId(10L))
                                .thenReturn(Optional.empty());

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService.obtenirMessagerieParReservation(10L));

                assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        }

        /**
         * Vérifie la récupération d'une messagerie par son identifiant.
         */
        @Test
        void testObtenirMessagerieParId() {
                Messagerie messagerie = new Messagerie();

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));

                Messagerie resultat = messagerieService.obtenirMessagerieParId(1L);

                assertSame(messagerie, resultat);
        }

        /**
         * Vérifie qu'une exception est levée si la messagerie est introuvable.
         */
        @Test
        void testObtenirMessagerieParIdIntrouvable() {
                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.empty());

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService.obtenirMessagerieParId(1L));

                assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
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
         * Vérifie qu'une exception est levée si la messagerie accessible
         * est introuvable.
         */
        @Test
        void testObtenirMessagerieAccessibleMessagerieIntrouvable() {
                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.empty());

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService
                                                .obtenirMessagerieAccessible(1L, passager.getId()));

                assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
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

        /**
         * Vérifie qu'une exception est levée si la messagerie active
         * est introuvable.
         */
        @Test
        void testObtenirMessagerieActiveAccessibleMessagerieIntrouvable() {
                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.empty());

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService
                                                .obtenirMessagerieActiveAccessible(
                                                                1L,
                                                                conducteur.getId()));

                assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        }

        /**
         * Vérifie qu'un utilisateur non autorisé ne peut pas accéder
         * à une messagerie active.
         */
        @Test
        void testObtenirMessagerieActiveAccessibleUtilisateurNonAutorise() {
                Messagerie messagerie = new Messagerie();
                messagerie.setConducteur(conducteur);
                messagerie.setPassager(passager);
                messagerie.setActive(true);

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService
                                                .obtenirMessagerieActiveAccessible(1L, 999L));

                assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
        }

        /**
         * Vérifie la récupération des messages d'une messagerie.
         */
        @Test
        void testObtenirMessagesParMessagerie() {
                Messagerie messagerie = new Messagerie();
                Message message = new Message();

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));
                when(messageRepository.findByMessagerieIdOrderByDateHeureEnvoiAsc(1L))
                                .thenReturn(List.of(message));

                List<Message> resultats = messagerieService
                                .obtenirMessagesParMessagerie(1L);

                assertEquals(1, resultats.size());
                assertSame(message, resultats.get(0));
        }

        /**
         * Vérifie qu'une exception est levée si la messagerie est introuvable
         * lors de la récupération des messages.
         */
        @Test
        void testObtenirMessagesParMessagerieMessagerieIntrouvable() {
                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.empty());

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService.obtenirMessagesParMessagerie(1L));

                assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        }

        /**
         * Vérifie l'envoi d'un message par le conducteur.
         */
        @Test
        void testEnvoyerMessageParConducteur() {
                Messagerie messagerie = new Messagerie();
                messagerie.setConducteur(conducteur);
                messagerie.setPassager(passager);
                messagerie.setActive(true);

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));

                Message messageSauvegarde = new Message();
                when(messageRepository.save(any(Message.class)))
                                .thenReturn(messageSauvegarde);

                Message resultat = messagerieService.envoyerMessage(
                                1L,
                                conducteur.getId(),
                                "Bonjour");

                assertSame(messageSauvegarde, resultat);

                ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
                verify(messageRepository).save(captor.capture());

                Message message = captor.getValue();
                assertSame(messagerie, message.getMessagerie());
                assertSame(conducteur, message.getExpediteur());
                assertEquals("Bonjour", message.getContenu());
                assertFalse(message.isLu());
                assertNotNull(message.getDateHeureEnvoi());
        }

        /**
         * Vérifie l'envoi d'un message par le passager.
         */
        @Test
        void testEnvoyerMessageParPassager() {
                Messagerie messagerie = new Messagerie();
                messagerie.setConducteur(conducteur);
                messagerie.setPassager(passager);
                messagerie.setActive(true);

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));

                Message messageSauvegarde = new Message();
                when(messageRepository.save(any(Message.class)))
                                .thenReturn(messageSauvegarde);

                messagerieService.envoyerMessage(
                                1L,
                                passager.getId(),
                                "Salut");

                ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
                verify(messageRepository).save(captor.capture());

                Message message = captor.getValue();
                assertSame(passager, message.getExpediteur());
                assertEquals("Salut", message.getContenu());
        }

        /**
         * Vérifie qu'un contenu vide est refusé.
         */
        @Test
        void testEnvoyerMessageContenuVide() {
                Messagerie messagerie = new Messagerie();
                messagerie.setConducteur(conducteur);
                messagerie.setPassager(passager);
                messagerie.setActive(true);

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService.envoyerMessage(
                                                1L,
                                                conducteur.getId(),
                                                "   "));

                assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
                verify(messageRepository, never()).save(any(Message.class));
        }

        /**
         * Vérifie qu'un contenu null est refusé.
         */
        @Test
        void testEnvoyerMessageContenuNull() {
                Messagerie messagerie = new Messagerie();
                messagerie.setConducteur(conducteur);
                messagerie.setPassager(passager);
                messagerie.setActive(true);

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService.envoyerMessage(
                                                1L,
                                                conducteur.getId(),
                                                null));

                assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
                verify(messageRepository, never()).save(any(Message.class));
        }

        /**
         * Vérifie qu'une messagerie inactive ne permet pas l'envoi.
         */
        @Test
        void testEnvoyerMessageMessagerieInactive() {
                Messagerie messagerie = new Messagerie();
                messagerie.setConducteur(conducteur);
                messagerie.setPassager(passager);
                messagerie.setActive(false);

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService.envoyerMessage(
                                                1L,
                                                conducteur.getId(),
                                                "Bonjour"));

                assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
                verify(messageRepository, never()).save(any(Message.class));
        }

        /**
         * Vérifie qu'un utilisateur non autorisé ne peut pas envoyer de message.
         */
        @Test
        void testEnvoyerMessageUtilisateurNonAutorise() {
                Messagerie messagerie = new Messagerie();
                messagerie.setConducteur(conducteur);
                messagerie.setPassager(passager);
                messagerie.setActive(true);

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService.envoyerMessage(
                                                1L,
                                                999L,
                                                "Bonjour"));

                assertEquals(HttpStatus.FORBIDDEN, exception.getStatusCode());
                verify(messageRepository, never()).save(any(Message.class));
        }

        @Test
        void testEnvoyerMessageMessagerieIntrouvable() {
                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.empty());

                ResponseStatusException exception = assertThrows(
                                ResponseStatusException.class,
                                () -> messagerieService.envoyerMessage(
                                                1L,
                                                conducteur.getId(),
                                                "Bonjour"));

                assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
                verify(messageRepository, never()).save(any(Message.class));
        }

        @Test
        void testEnvoyerMessageSupprimeEspacesInutiles() {
                Messagerie messagerie = new Messagerie();
                messagerie.setConducteur(conducteur);
                messagerie.setPassager(passager);
                messagerie.setActive(true);

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));

                Message messageSauvegarde = new Message();
                when(messageRepository.save(any(Message.class)))
                                .thenReturn(messageSauvegarde);

                messagerieService.envoyerMessage(
                                1L,
                                conducteur.getId(),
                                "   Bonjour test   ");

                ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
                verify(messageRepository).save(captor.capture());

                Message message = captor.getValue();
                assertEquals("Bonjour test", message.getContenu());
        }

        @Test
        void testObtenirMessagesParMessagerieListeVide() {
                Messagerie messagerie = new Messagerie();

                when(messagerieRepository.findById(1L))
                                .thenReturn(Optional.of(messagerie));
                when(messageRepository.findByMessagerieIdOrderByDateHeureEnvoiAsc(1L))
                                .thenReturn(List.of());

                List<Message> resultats = messagerieService.obtenirMessagesParMessagerie(1L);

                assertNotNull(resultats);
                assertTrue(resultats.isEmpty());
        }

}