package com.covoiturage.backend.messagerie.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

/**
 * Service responsable de la génération et de l'envoi des courriels.
 */
@Service
public class MessagerieService {

    private final EmailService emailService;

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter
        .ofPattern("dd/MM/yyyy à HH:mm");

    /**
     * Constructeur du service de messagerie.
     *
     * @param emailService service d'envoi des courriels
     */
    public MessagerieService(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Envoie un courriel de test.
     *
     * @param email adresse du destinataire
     */
    @Async
    public void envoyerEmailTest(String email) {
        String contenu = """
            <div style="font-family: Arial, sans-serif; padding: 20px;">
                <h2 style="color: #ff6a00;">Test Email GoRide</h2>
                <p>Bonjour,</p>
                <p>Ton système d'envoi d'email fonctionne correctement.</p>
            </div>
            """;

        emailService.envoyerCourriel(
            email,
            "Test Email GoRide",
            contenu);
    }

    /**
     * Envoie un courriel lorsqu'une réservation est acceptée.
     *
     * @param reservation réservation concernée
     */
    @Async
    public void envoyerEmailReservationAcceptee(Reservation reservation) {
        String contenu = chargerTemplate(
            "templates/courriels/gabarit-confirmation-reservation.html");

        contenu = remplacerVariables(contenu, reservation);

        emailService.envoyerCourriel(
            reservation.getPassager().getEmail(),
            "Votre réservation a été acceptée",
            contenu);
    }

    /**
     * Envoie un courriel lorsqu'une réservation est refusée.
     *
     * @param reservation réservation concernée
     */
    @Async
    public void envoyerEmailReservationRefusee(Reservation reservation) {
        String contenu = chargerTemplate(
            "templates/courriels/gabarit-refus-reservation.html");

        contenu = remplacerVariables(contenu, reservation);

        emailService.envoyerCourriel(
            reservation.getPassager().getEmail(),
            "Réservation refusée",
            contenu);
    }

    /**
     * Envoie un courriel lorsqu'une réservation est annulée.
     *
     * @param reservation réservation concernée
     */
    @Async
    public void envoyerEmailReservationAnnulee(Reservation reservation) {
        String contenu = chargerTemplate(
            "templates/courriels/gabarit-annulation-reservation.html");

        contenu = remplacerVariables(contenu, reservation);

        emailService.envoyerCourriel(
            reservation.getPassager().getEmail(),
            "Réservation annulée",
            contenu);
    }

    /**
     * Envoie un courriel lorsqu'une annonce liée à une réservation est
     * modifiée.
     *
     * @param reservation réservation concernée
     */
    @Async
    public void envoyerEmailAnnonceModifiee(Reservation reservation) {
        String contenu = chargerTemplate(
            "templates/courriels/gabarit-alerte-modification.html");

        contenu = remplacerVariables(contenu, reservation);

        emailService.envoyerCourriel(
            reservation.getPassager().getEmail(),
            "Annonce modifiée",
            contenu);
    }

    /**
     * Envoie un courriel lorsqu'une annonce liée à une réservation est
     * supprimée.
     *
     * @param reservation réservation concernée
     */
    @Async
    public void envoyerEmailAnnonceSupprimee(Reservation reservation) {
        String contenu = chargerTemplate(
            "templates/courriels/gabarit-alerte-suppression.html");

        contenu = remplacerVariables(contenu, reservation)
            .replace("{{lienRecherche}}",
                "http://localhost:4200/rechercher");

        emailService.envoyerCourriel(
            reservation.getPassager().getEmail(),
            "Annonce supprimée",
            contenu);
    }

    /**
     * Envoie un courriel lorsqu'un passager annule une reservation.
     * 
     *
     * @param reservation réservation concernée
     */
    @Async
    public void envoyerEmailReservationAnnuleeConducteur(
        Reservation reservation) {

        String contenu = chargerTemplate(
            "templates/courriels/gabarit-annulation-conducteur.html");

        contenu = remplacerVariables(contenu, reservation);

        emailService.envoyerCourriel(
            reservation.getAnnonce().getConducteur().getEmail(),
            "Un passager a annulé sa réservation",
            contenu);
    }

    /**
     * Envoie un courriel de réinitialisation de mot de passe.
     *
     * @param utilisateur utilisateur concerné
     * @param token       token de réinitialisation
     */
    @Async
    public void envoyerEmailReinitialisationMotDePasse(
        Utilisateur utilisateur,
        String token) {

        String lienReinitialisation = "http://localhost:4200/reinitialiser-mot-de-passe?token="
            + token;

        String contenu = chargerTemplate(
            "templates/courriels/gabarit-reinitialisation-mdp.html");

        contenu = contenu.replace("{{lienReinitialisation}}",
            lienReinitialisation);
        contenu = contenu.replace("{{prenom}}", utilisateur.getPrenom());

        emailService.envoyerCourriel(
            utilisateur.getEmail(),
            "Réinitialisation de votre mot de passe",
            contenu);
    }

    /**
     * Remplace les variables d'un template HTML avec les données d'une
     * réservation.
     *
     * @param template    template HTML
     * @param reservation réservation concernée
     * @return template complété
     */
    private String remplacerVariables(
        String template,
        Reservation reservation) {

        return template
            .replace("{{prenom}}",
                reservation.getPassager().getPrenom())
            .replace("{{depart}}",
                reservation.getAnnonce().getLieuDepart())
            .replace("{{arrivee}}",
                reservation.getAnnonce().getLieuArrivee())
            .replace("{{dateDepart}}",
                reservation.getAnnonce().getDateHeureDepart()
                    .format(FORMAT_DATE))
            .replace("{{nombrePlaces}}",
                String.valueOf(reservation.getNombrePlaces()))
            .replace("{{prixParPlace}}",
                String.valueOf(
                    reservation.getAnnonce().getPrixParPlace()))
            .replace("{{lienReservations}}",
                "http://localhost:4200/reservations");
    }

    /**
     * Charge un template HTML depuis les ressources.
     *
     * @param chemin chemin du template
     * @return contenu du template
     */
    private String chargerTemplate(String chemin) {
        try (InputStream inputStream = getClass()
            .getClassLoader()
            .getResourceAsStream(chemin)) {

            if (inputStream == null) {
                throw new RuntimeException(
                    "Template introuvable : " + chemin);
            }

            return new String(
                inputStream.readAllBytes(),
                StandardCharsets.UTF_8);

        } catch (IOException e) {
            throw new RuntimeException(
                "Erreur lors du chargement du template : " + chemin,
                e);
        }
    }

}