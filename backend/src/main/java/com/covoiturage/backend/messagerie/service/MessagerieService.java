package com.covoiturage.backend.messagerie.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.covoiturage.backend.messagerie.model.Message;
import com.covoiturage.backend.messagerie.model.Messagerie;
import com.covoiturage.backend.messagerie.repository.MessageRepository;
import com.covoiturage.backend.messagerie.repository.MessagerieRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.reservation.repository.ReservationRepository;

/**
 * Service responsable de la génération et de l'envoi des courriels,
 * ainsi que de la gestion des messageries liées aux réservations.
 */
@Service
public class MessagerieService {

    private final EmailService emailService;
    private final MessagerieRepository messagerieRepository;
    private final MessageRepository messageRepository;

    private final ReservationRepository reservationRepository;

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter
            .ofPattern("dd/MM/yyyy à HH:mm");

    /**
     * Constructeur du service de messagerie.
     *
     * @param emailService         service d'envoi des courriels
     * @param messagerieRepository repository des messageries
     * @param messageRepository    repository des messages
     */
    public MessagerieService(
            EmailService emailService,
            MessagerieRepository messagerieRepository,
            MessageRepository messageRepository,
            ReservationRepository reservationRepository) {

        this.emailService = emailService;
        this.messagerieRepository = messagerieRepository;
        this.messageRepository = messageRepository;
        this.reservationRepository = reservationRepository;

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
     * Envoie un courriel lorsqu'un passager annule une réservation.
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
     * Crée la messagerie liée à une réservation acceptée.
     *
     * @param reservation réservation acceptée
     */

    public Messagerie creerMessageriePourReservation(Reservation reservation) {
        if (reservation == null) {
            throw new RuntimeException("La réservation ne peut pas être nulle.");
        }

        return messagerieRepository.findByReservationId(
                reservation.getIdReservation())
                .orElseGet(() -> {
                    Messagerie messagerie = new Messagerie();
                    messagerie.setReservation(reservation);
                    messagerie.setConducteur(
                            reservation.getAnnonce().getConducteur());
                    messagerie.setPassager(reservation.getPassager());
                    messagerie.setActive(true);

                    return messagerieRepository.save(messagerie);
                });
    }

    /**
     * Désactive la messagerie liée à une réservation annulée.
     *
     * @param reservation réservation annulée
     */
    public void desactiverMessageriePourReservation(Reservation reservation) {
        messagerieRepository.findByReservationId(
                reservation.getIdReservation())
                .ifPresent(messagerie -> {
                    messagerie.setActive(false);
                    messagerieRepository.save(messagerie);
                });
    }

    /**
     * Récupère la messagerie liée à une réservation.
     *
     * @param reservationId identifiant de la réservation
     * @return messagerie trouvée
     */
    public Messagerie obtenirMessagerieParReservation(Long reservationId) {

        return messagerieRepository.findByReservationId(reservationId)
                .orElseGet(() -> {
                    Reservation reservation = reservationRepository
                            .findById(reservationId)
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Réservation introuvable."));

                    return creerMessageriePourReservation(reservation);
                });

    }

    /**
     * Récupère une messagerie par son identifiant.
     *
     * @param messagerieId identifiant de la messagerie
     * @return messagerie trouvée
     */
    public Messagerie obtenirMessagerieParId(Long messagerieId) {
        return messagerieRepository.findById(messagerieId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Messagerie introuvable."));
    }

    /**
     * Récupère une messagerie par son identifiant en vérifiant que
     * l'utilisateur connecté y a accès.
     *
     * @param messagerieId  identifiant de la messagerie
     * @param utilisateurId identifiant de l'utilisateur connecté
     * @return messagerie accessible
     */
    public Messagerie obtenirMessagerieAccessible(
            Long messagerieId,
            Long utilisateurId) {

        Messagerie messagerie = obtenirMessagerieParId(messagerieId);
        verifierUtilisateurAutorise(messagerie, utilisateurId);
        return messagerie;
    }

    /**
     * Récupère une messagerie active et accessible.
     *
     * @param messagerieId  identifiant de la messagerie
     * @param utilisateurId identifiant de l'utilisateur connecté
     * @return messagerie active et accessible
     */
    public Messagerie obtenirMessagerieActiveAccessible(
            Long messagerieId,
            Long utilisateurId) {

        Messagerie messagerie = obtenirMessagerieAccessible(
                messagerieId,
                utilisateurId);

        verifierMessagerieActive(messagerie);
        return messagerie;
    }

    /**
     * Récupère les messages d'une messagerie.
     *
     * @param messagerieId identifiant de la messagerie
     * @return liste des messages
     */
    public List<Message> obtenirMessagesParMessagerie(Long messagerieId) {
        obtenirMessagerieParId(messagerieId);
        return messageRepository.findByMessagerieIdOrderByDateHeureEnvoiAsc(
                messagerieId);
    }

    /**
     * Envoie un message dans une messagerie.
     *
     * @param messagerieId identifiant de la messagerie
     * @param contenu      contenu du message
     * @return message créé
     */
    public Message envoyerMessage(
            Long messagerieId,
            Long utilisateurId,
            String contenu) {

        Messagerie messagerie = obtenirMessagerieParId(messagerieId);

        verifierMessagerieActive(messagerie);
        verifierUtilisateurAutorise(messagerie, utilisateurId);

        if (contenu == null || contenu.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le contenu du message est obligatoire.");
        }

        Utilisateur expediteur;

        if (messagerie.getConducteur().getId().equals(utilisateurId)) {
            expediteur = messagerie.getConducteur();
        } else {
            expediteur = messagerie.getPassager();
        }

        Message message = new Message();
        message.setMessagerie(messagerie);
        message.setExpediteur(expediteur);
        message.setContenu(contenu.trim());
        message.setDateHeureEnvoi(LocalDateTime.now());
        message.setLu(false);

        Message messageSave = messageRepository.save(message);
        try {
            Reservation reservation = messageSave.getMessagerie().getReservation();

            Utilisateur destinataire;
            String prenomDestinataire;

            if (messageSave.getExpediteur().getId().equals(
                    messagerie.getConducteur().getId())) {
                destinataire = messagerie.getPassager();
                prenomDestinataire = messagerie.getPassager().getPrenom();
            } else {
                destinataire = messagerie.getConducteur();
                prenomDestinataire = messagerie.getConducteur().getPrenom();
            }

            String expediteurNom = messageSave.getExpediteur().getPrenom();

            envoyerEmailNouveauMessage(
                    reservation,
                    destinataire.getEmail(),
                    prenomDestinataire,
                    expediteurNom,
                    messageSave.getContenu());
        } catch (Exception e) {
            System.out.println("Email non envoye : " + e.getMessage());
        }
        return messageSave;

    }

    /**
     * Vérifie qu'un utilisateur est autorisé à accéder à une messagerie.
     *
     * @param messagerie    messagerie concernée
     * @param utilisateurId identifiant de l'utilisateur connecté
     */
    private void verifierUtilisateurAutorise(
            Messagerie messagerie,
            Long utilisateurId) {

        boolean estConducteur = messagerie.getConducteur()
                .getId()
                .equals(utilisateurId);

        boolean estPassager = messagerie.getPassager()
                .getId()
                .equals(utilisateurId);

        if (!estConducteur && !estPassager) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Accès interdit à cette messagerie.");
        }
    }

    /**
     * Vérifie qu'une messagerie est active.
     *
     * @param messagerie messagerie concernée
     */
    private void verifierMessagerieActive(Messagerie messagerie) {
        if (!messagerie.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cette messagerie est inactive.");
        }
    }

    /**
     * 
     * Envoie un courriel pour receptio d'un message.
     *
     * @param reservation   la reservation concernee
     * @param expediteurNom le nom de l'expediteur
     * @param contenu       contenu du message
     * @return message créé
     */
    @Async
    public void envoyerEmailNouveauMessage(
            Reservation reservation,
            String emailDestinataire,
            String prenomDestinataire,
            String expediteurNom,
            String contenuMessage) {

        String template = chargerTemplate(
                "templates/courriels/gabarit-nouveau-message.html");

        String contenu = template
                .replace("{{prenom}}", prenomDestinataire)
                .replace("{{depart}}", reservation.getAnnonce().getLieuDepart())
                .replace("{{arrivee}}", reservation.getAnnonce().getLieuArrivee())
                .replace("{{date}}",
                        reservation.getAnnonce().getDateHeureDepart()
                                .format(FORMAT_DATE))
                .replace("{{expediteur}}", expediteurNom)
                .replace("{{message}}", contenuMessage)
                .replace("{{lien}}",
                        "http://localhost:4200/messagerie/reservation/"
                                + reservation.getIdReservation());
        try {
            emailService.envoyerCourriel(
                    emailDestinataire,
                    "Nouveau message sur ton trajet",
                    contenu);

        } catch (

        Exception e) {
            throw new RuntimeException("Erreur envoi email", e);
        }
    }

    /**
     * 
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