package com.covoiturage.backend.messagerie.service;

import org.springframework.stereotype.Service;

import com.covoiturage.backend.reservation.model.Reservation;

/**
 * Service métier pour la messagerie et l'envoi des notifications par courriel.
 *
 * Cette classe centralise la génération et l'envoi des messages liés aux
 * événements importants de l'application, comme l'acceptation, le refus ou
 * l'annulation d'une réservation.
 */
@Service
public class MessagerieService {

    private final EmailService emailService;

    /**
     * Constructeur du service de messagerie.
     *
     * @param emailService service responsable de l'envoi des courriels
     */
    public MessagerieService(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Envoie un courriel de test.
     *
     * @param email adresse du destinataire
     */
    public void envoyerEmailTest(String email) {
        String sujet = "Test notification";
        String contenu = "Bonjour, ceci est un test de notification.";

        emailService.envoyerCourriel(email, sujet, contenu);
    }

    /**
     * Envoie un courriel lorsqu'une réservation est acceptée.
     *
     * @param reservation réservation acceptée
     */
    public void envoyerEmailReservationAcceptee(Reservation reservation) {
        String emailDestinataire = reservation.getPassager().getEmail();
        String sujet = "Votre réservation a été acceptée";
        String contenu = templateReservationAcceptee(reservation);

        emailService.envoyerCourriel(emailDestinataire, sujet, contenu);
    }

    /**
     * Envoie un courriel lorsqu'une réservation est refusée.
     *
     * @param reservation réservation refusée
     */
    public void envoyerEmailReservationRefusee(Reservation reservation) {
        String emailDestinataire = reservation.getPassager().getEmail();
        String sujet = "Votre réservation a été refusée";
        String contenu = templateReservationRefusee(reservation);

        emailService.envoyerCourriel(emailDestinataire, sujet, contenu);
    }

    /**
     * Envoie un courriel lorsqu'une réservation est annulée.
     *
     * @param reservation réservation annulée
     */
    public void envoyerEmailReservationAnnulee(Reservation reservation) {
        String emailDestinataire = reservation.getPassager().getEmail();
        String sujet = "Votre réservation a été annulée";
        String contenu = templateReservationAnnulee(reservation);

        emailService.envoyerCourriel(emailDestinataire, sujet, contenu);
    }

    /**
     * Génère le contenu du courriel d'acceptation d'une réservation.
     *
     * @param reservation réservation concernée
     * @return contenu du courriel
     */
    private String templateReservationAcceptee(Reservation reservation) {
        return "Bonjour " + reservation.getPassager().getPrenom() + ",\n\n"
                + "Votre réservation pour le trajet "
                + reservation.getAnnonce().getLieuDepart()
                + " vers "
                + reservation.getAnnonce().getLieuArrivee()
                + " a été acceptée.\n\n"
                + "Merci d'utiliser GoRide.";
    }

    /**
     * Génère le contenu du courriel de refus d'une réservation.
     *
     * @param reservation réservation concernée
     * @return contenu du courriel
     */
    private String templateReservationRefusee(Reservation reservation) {
        return "Bonjour " + reservation.getPassager().getPrenom() + ",\n\n"
                + "Votre réservation pour le trajet "
                + reservation.getAnnonce().getLieuDepart()
                + " vers "
                + reservation.getAnnonce().getLieuArrivee()
                + " a été refusée.\n\n"
                + "Veuillez consulter d'autres trajets sur GoRide.";
    }

    /**
     * Génère le contenu du courriel d'annulation d'une réservation.
     *
     * @param reservation réservation concernée
     * @return contenu du courriel
     */
    private String templateReservationAnnulee(Reservation reservation) {
        return "Bonjour " + reservation.getPassager().getPrenom() + ",\n\n"
                + "Votre réservation pour le trajet "
                + reservation.getAnnonce().getLieuDepart()
                + " vers "
                + reservation.getAnnonce().getLieuArrivee()
                + " a été annulée.\n\n"
                + "Merci de votre compréhension.";
    }
}