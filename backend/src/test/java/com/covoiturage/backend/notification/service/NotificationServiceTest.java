package com.covoiturage.backend.notification.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.notification.model.Notification;
import com.covoiturage.backend.notification.repository.NotificationRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests unitaires du service de notifications.
 *
 * Cette classe vérifie le bon fonctionnement des méthodes du
 * {@link NotificationService}, notamment la création, la consultation
 * et la mise à jour des notifications.
 */
@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

        /**
         * Mock du repository des notifications.
         */
        @Mock
        private NotificationRepository notificationRepository;

        /**
         * Instance du service à tester avec injection des mocks.
         */
        @InjectMocks
        private NotificationService notificationService;

        /**
         * Utilisateur destinataire des notifications.
         */
        private Utilisateur utilisateur;

        /**
         * Conducteur lié à l'annonce.
         */
        private Utilisateur conducteur;

        /**
         * Annonce utilisée dans les scénarios de test.
         */
        private Annonce annonce;

        /**
         * Réservation utilisée dans les scénarios de test.
         */
        private Reservation reservation;

        /**
         * Initialise les objets nécessaires avant chaque test.
         */
        @BeforeEach
        void setUp() {
                utilisateur = new Utilisateur("Marie", "Diallo", "marie@test.com");
                utilisateur.setId(1L);

                conducteur = new Utilisateur("Jean", "Barry", "jean@test.com");
                conducteur.setId(2L);

                annonce = new Annonce();
                annonce.setLieuDepart("Montréal");
                annonce.setLieuArrivee("Québec");
                annonce.setConducteur(conducteur);

                reservation = new Reservation();
                reservation.setAnnonce(annonce);
                reservation.setPassager(utilisateur);
        }

        /**
         * Vérifie qu'une notification générique est correctement créée
         * et sauvegardée.
         */
        @Test
        void testCreerNotification() {
                Notification notificationSauvegardee = new Notification();
                when(notificationRepository.save(any(Notification.class)))
                                .thenReturn(notificationSauvegardee);

                Notification resultat = notificationService.creerNotification(
                                utilisateur,
                                "Titre test",
                                "Message test",
                                "TYPE_TEST");

                assertEquals(notificationSauvegardee, resultat);

                ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(
                                Notification.class);
                verify(notificationRepository).save(captor.capture());

                Notification notificationCreee = captor.getValue();
                assertEquals(utilisateur, notificationCreee.getUtilisateur());
                assertEquals("Titre test", notificationCreee.getTitre());
                assertEquals("Message test", notificationCreee.getMessage());
                assertEquals("TYPE_TEST", notificationCreee.getType());
                assertFalse(notificationCreee.isLue());
                assertTrue(notificationCreee.getDateHeureCreation() != null);
        }

        /**
         * Vérifie la création d'une notification lorsqu'une réservation
         * est acceptée.
         */
        @Test
        void testCreerNotificationReservationAcceptee() {
                when(notificationRepository.save(any(Notification.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                Notification resultat = notificationService
                                .creerNotificationReservationAcceptee(reservation);

                assertEquals(utilisateur, resultat.getUtilisateur());
                assertEquals("Réservation acceptée", resultat.getTitre());
                assertEquals("RESERVATION_ACCEPTEE", resultat.getType());
                assertTrue(resultat.getMessage().contains("Montréal"));
                assertTrue(resultat.getMessage().contains("Québec"));
                assertTrue(resultat.getMessage().contains("acceptée"));
        }

        /**
         * Vérifie la création d'une notification lorsqu'une réservation
         * est refusée.
         */
        @Test
        void testCreerNotificationReservationRefusee() {
                when(notificationRepository.save(any(Notification.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                Notification resultat = notificationService
                                .creerNotificationReservationRefusee(reservation);

                assertEquals(utilisateur, resultat.getUtilisateur());
                assertEquals("Réservation refusée", resultat.getTitre());
                assertEquals("RESERVATION_REFUSEE", resultat.getType());
                assertTrue(resultat.getMessage().contains("refusée"));
        }

        /**
         * Vérifie la création d'une notification lorsqu'une réservation
         * est annulée.
         */
        @Test
        void testCreerNotificationReservationAnnulee() {
                when(notificationRepository.save(any(Notification.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                Notification resultat = notificationService
                                .creerNotificationReservationAnnulee(reservation);

                assertEquals(utilisateur, resultat.getUtilisateur());
                assertEquals("Réservation annulée", resultat.getTitre());
                assertEquals("RESERVATION_ANNULEE", resultat.getType());
                assertTrue(resultat.getMessage().contains("annulée"));
        }

        /**
         * Vérifie la création d'une notification lorsqu'une annonce
         * est modifiée.
         */
        @Test
        void testCreerNotificationAnnonceModifiee() {
                when(notificationRepository.save(any(Notification.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                Notification resultat = notificationService
                                .creerNotificationAnnonceModifiee(utilisateur, annonce);

                assertEquals(utilisateur, resultat.getUtilisateur());
                assertEquals("Annonce modifiée", resultat.getTitre());
                assertEquals("ANNONCE_MODIFIEE", resultat.getType());
                assertTrue(resultat.getMessage().contains("modifié"));
        }

        /**
         * Vérifie la création d'une notification lorsqu'une annonce
         * est supprimée.
         */
        @Test
        void testCreerNotificationAnnonceSupprimee() {
                when(notificationRepository.save(any(Notification.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                Notification resultat = notificationService
                                .creerNotificationAnnonceSupprimee(utilisateur, annonce);

                assertEquals(utilisateur, resultat.getUtilisateur());
                assertEquals("Annonce supprimée", resultat.getTitre());
                assertEquals("ANNONCE_SUPPRIMEE", resultat.getType());
                assertTrue(resultat.getMessage().contains("supprimé"));
        }

        /**
         * Vérifie la création d'une notification destinée au conducteur
         * lorsqu'un passager annule sa réservation.
         */
        @Test
        void testCreerNotificationReservationAnnuleeConducteur() {
                when(notificationRepository.save(any(Notification.class)))
                                .thenAnswer(invocation -> invocation.getArgument(0));

                Notification resultat = notificationService
                                .creerNotificationReservationAnnuleeConducteur(reservation);

                assertEquals(conducteur, resultat.getUtilisateur());
                assertEquals("Réservation annulée", resultat.getTitre());
                assertEquals("RESERVATION_ANNULEE_CONDUCTEUR", resultat.getType());
                assertTrue(resultat.getMessage().contains("Un passager a annulé"));
        }

        /**
         * Vérifie la récupération de toutes les notifications d'un utilisateur.
         */
        @Test
        void testGetNotificationsUtilisateur() {
                List<Notification> notifications = List.of(
                                new Notification(),
                                new Notification());

                when(notificationRepository
                                .findByUtilisateurIdOrderByDateHeureCreationDesc(1L))
                                .thenReturn(notifications);

                List<Notification> resultat = notificationService
                                .getNotificationsUtilisateur(1L);

                assertEquals(2, resultat.size());
        }

        /**
         * Vérifie le comptage des notifications non lues d'un utilisateur.
         */
        @Test
        void testCompterNotificationsNonLues() {
                when(notificationRepository.countByUtilisateurIdAndLueFalse(1L))
                                .thenReturn(3L);

                long resultat = notificationService.compterNotificationsNonLues(1L);

                assertEquals(3L, resultat);
        }

        /**
         * Vérifie qu'une notification est correctement marquée comme lue.
         */
        @Test
        void testMarquerCommeLue() {
                Notification notification = new Notification();
                notification.setLue(false);

                when(notificationRepository.findById(1L))
                                .thenReturn(Optional.of(notification));

                notificationService.marquerCommeLue(1L);

                assertTrue(notification.isLue());
                verify(notificationRepository).save(notification);
        }

        /**
         * Vérifie qu'une exception est levée lorsqu'on tente de marquer
         * comme lue une notification inexistante.
         */
        @Test
        void testMarquerCommeLueNotificationIntrouvable() {
                when(notificationRepository.findById(999L))
                                .thenReturn(Optional.empty());

                RuntimeException exception = assertThrows(
                                RuntimeException.class,
                                () -> notificationService.marquerCommeLue(999L));

                assertEquals("Notification introuvable", exception.getMessage());
        }

        /**
         * Vérifie que la liste vide des notifications d'un utilisateur
         * est bien retournée.
         */
        @Test
        void testGetNotificationsUtilisateurVide() {
                when(notificationRepository
                                .findByUtilisateurIdOrderByDateHeureCreationDesc(99L))
                                .thenReturn(List.of());

                List<Notification> resultat = notificationService
                                .getNotificationsUtilisateur(99L);

                assertTrue(resultat.isEmpty());
        }

}