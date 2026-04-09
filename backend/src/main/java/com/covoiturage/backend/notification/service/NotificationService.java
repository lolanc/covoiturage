package com.covoiturage.backend.notification.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.notification.model.Notification;
import com.covoiturage.backend.notification.repository.NotificationRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

/**
 * Service métier responsable de la gestion des notifications internes.
 *
 * Cette classe permet de créer, consulter et mettre à jour les notifications
 * destinées aux utilisateurs.
 */
@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * Constructeur du service de notifications.
     *
     * @param notificationRepository repository des notifications
     */
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /**
     * Crée une notification générique pour un utilisateur.
     *
     * @param utilisateur destinataire
     * @param titre       titre de la notification
     * @param message     message de la notification
     * @param type        type de la notification
     * @return notification sauvegardée
     */
    @Transactional
    public Notification creerNotification(
            Utilisateur utilisateur,
            String titre,
            String message,
            String type) {

        Notification notification = new Notification();
        notification.setUtilisateur(utilisateur);
        notification.setTitre(titre);
        notification.setMessage(message);
        notification.setType(type);
        notification.setDateHeureCreation(LocalDateTime.now());
        notification.setLue(false);

        return notificationRepository.save(notification);
    }

    /**
     * Crée une notification lorsqu'une réservation est acceptée.
     *
     * @param reservation réservation acceptée
     * @return notification sauvegardée
     */
    @Transactional
    public Notification creerNotificationReservationAcceptee(
            Reservation reservation) {

        String titre = "Réservation acceptée";
        String message = "Votre réservation pour le trajet "
                + reservation.getAnnonce().getLieuDepart()
                + " vers "
                + reservation.getAnnonce().getLieuArrivee()
                + " a été acceptée.";

        return creerNotification(
                reservation.getPassager(),
                titre,
                message,
                "RESERVATION_ACCEPTEE");
    }

    /**
     * Crée une notification lorsqu'une réservation est refusée.
     *
     * @param reservation réservation refusée
     * @return notification sauvegardée
     */
    @Transactional
    public Notification creerNotificationReservationRefusee(
            Reservation reservation) {

        String titre = "Réservation refusée";
        String message = "Votre réservation pour le trajet "
                + reservation.getAnnonce().getLieuDepart()
                + " vers "
                + reservation.getAnnonce().getLieuArrivee()
                + " a été refusée.";

        return creerNotification(
                reservation.getPassager(),
                titre,
                message,
                "RESERVATION_REFUSEE");
    }

    /**
     * Crée une notification lorsqu'une réservation est annulée.
     *
     * @param reservation réservation annulée
     * @return notification sauvegardée
     */
    @Transactional
    public Notification creerNotificationReservationAnnulee(
            Reservation reservation) {

        String titre = "Réservation annulée";
        String message = "Votre réservation pour le trajet "
                + reservation.getAnnonce().getLieuDepart()
                + " vers "
                + reservation.getAnnonce().getLieuArrivee()
                + " a été annulée.";

        return creerNotification(
                reservation.getPassager(),
                titre,
                message,
                "RESERVATION_ANNULEE");
    }

    /**
     * Crée une notification lorsqu'une annonce liée à une réservation est
     * modifiée.
     *
     * @param utilisateur utilisateur à notifier
     * @param annonce     annonce modifiée
     * @return notification sauvegardée
     */
    @Transactional
    public Notification creerNotificationAnnonceModifiee(
            Utilisateur utilisateur,
            Annonce annonce) {

        String titre = "Annonce modifiée";
        String message = "Le trajet "
                + annonce.getLieuDepart()
                + " vers "
                + annonce.getLieuArrivee()
                + " a été modifié.";

        return creerNotification(
                utilisateur,
                titre,
                message,
                "ANNONCE_MODIFIEE");
    }

    /**
     * Crée une notification lorsqu'une annonce liée à une réservation est
     * supprimée.
     *
     * @param utilisateur utilisateur à notifier
     * @param annonce     annonce supprimée
     * @return notification sauvegardée
     */
    @Transactional
    public Notification creerNotificationAnnonceSupprimee(
            Utilisateur utilisateur,
            Annonce annonce) {

        String titre = "Annonce supprimée";
        String message = "Le trajet "
                + annonce.getLieuDepart()
                + " vers "
                + annonce.getLieuArrivee()
                + " a été supprimé.";

        return creerNotification(
                utilisateur,
                titre,
                message,
                "ANNONCE_SUPPRIMEE");
    }

    /**
     * Crée une notification lorsqu'une réservation est annulée par un passager.
     *
     * @param reservation réservation annulée
     * @return notification sauvegardée
     */
    @Transactional
    public Notification creerNotificationReservationAnnuleeConducteur(
            Reservation reservation) {

        String titre = "Réservation annulée";
        String message = "Un passager a annulé sa réservation pour le trajet "
                + reservation.getAnnonce().getLieuDepart()
                + " vers "
                + reservation.getAnnonce().getLieuArrivee()
                + ".";

        return creerNotification(
                reservation.getAnnonce().getConducteur(),
                titre,
                message,
                "RESERVATION_ANNULEE_CONDUCTEUR");
    }

    /**
     * Récupère les notifications d'un utilisateur.
     *
     * @param utilisateurId identifiant de l'utilisateur
     * @return liste des notifications triées de la plus récente à la plus
     *         ancienne
     */
    public List<Notification> getNotificationsUtilisateur(Long utilisateurId) {
        return notificationRepository
                .findByUtilisateurIdOrderByDateHeureCreationDesc(
                        utilisateurId);
    }

    /**
     * Compte les notifications non lues d'un utilisateur.
     *
     * @param utilisateurId identifiant de l'utilisateur
     * @return nombre de notifications non lues
     */
    public long compterNotificationsNonLues(Long utilisateurId) {
        return notificationRepository
                .countByUtilisateurIdAndLueFalse(utilisateurId);
    }

    /**
     * Marque une notification comme lue.
     *
     * @param notificationId identifiant de la notification
     */
    @Transactional
    public void marquerCommeLue(Long notificationId) {
        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() -> new RuntimeException(
                        "Notification introuvable"));

        notification.setLue(true);
        notificationRepository.save(notification);
    }
}