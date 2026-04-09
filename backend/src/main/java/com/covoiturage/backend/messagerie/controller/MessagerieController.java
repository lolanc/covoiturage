package com.covoiturage.backend.messagerie.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import com.covoiturage.backend.messagerie.model.Message;
import com.covoiturage.backend.messagerie.model.Messagerie;
import com.covoiturage.backend.messagerie.service.MessagerieService;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.service.ReservationService;

/**
 * Contrôleur REST responsable de la gestion des messageries.
 *
 * Cette classe expose les endpoints permettant :
 * - de récupérer les réservations acceptées d’un conducteur pour la messagerie
 * - de récupérer la messagerie liée à une réservation
 * - de récupérer les messages d’une messagerie
 * - d’envoyer un message dans une messagerie
 *
 * URL de base : /api/messageries
 */
@RestController
@RequestMapping("/api/messageries")
public class MessagerieController {

    private final MessagerieService messagerieService;
    private final ReservationService reservationService;

    /**
     * Constructeur du contrôleur de messagerie.
     *
     * @param messagerieService  service métier de gestion des messageries
     * @param reservationService service métier de gestion des réservations
     */
    public MessagerieController(
            MessagerieService messagerieService,
            ReservationService reservationService) {
        this.messagerieService = messagerieService;
        this.reservationService = reservationService;
    }

    /**
     * Récupère les réservations acceptées d’un conducteur afin d’alimenter
     * l’écran de messagerie conducteur.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des réservations acceptées
     */
    @GetMapping("/conducteurs/{conducteurId}")
    public ResponseEntity<List<Reservation>> getMessageriesConducteur(
            @PathVariable Long conducteurId) {
        List<Reservation> reservations = reservationService
                .getReservationsAcceptees(conducteurId);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Récupère la messagerie associée à une réservation.
     *
     * @param reservationId identifiant de la réservation
     * @return messagerie trouvée
     */
    @GetMapping("/reservation/{reservationId}")
    public ResponseEntity<Messagerie> getMessagerieParReservation(
            @PathVariable Long reservationId) {
        Messagerie messagerie = messagerieService
                .obtenirMessagerieParReservation(reservationId);
        return ResponseEntity.ok(messagerie);
    }

    /**
     * Récupère les messages d’une messagerie.
     *
     * @param messagerieId identifiant de la messagerie
     * @return liste des messages triés par date croissante
     */
    @GetMapping("/{messagerieId}/messages")
    public ResponseEntity<List<Message>> getMessagesParMessagerie(
            @PathVariable Long messagerieId) {
        List<Message> messages = messagerieService
                .obtenirMessagesParMessagerie(messagerieId);
        return ResponseEntity.ok(messages);
    }

    /**
     * Envoie un message dans une messagerie.
     *
     * Le corps de la requête doit contenir :
     * - utilisateurId : identifiant de l’utilisateur expéditeur
     * - contenu : contenu du message
     *
     * @param messagerieId identifiant de la messagerie
     * @param body         corps JSON de la requête
     * @return message créé ou erreur 400 avec message
     */
    @PostMapping("/{messagerieId}/messages")
    public ResponseEntity<?> envoyerMessage(
            @PathVariable Long messagerieId,
            @RequestBody Map<String, String> body) {
        try {
            String contenu = body.get("contenu");
            String utilisateurIdString = body.get("utilisateurId");

            if (utilisateurIdString == null
                    || utilisateurIdString.trim().isEmpty()) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "L'identifiant de l'utilisateur est obligatoire.");
                return ResponseEntity.badRequest().body(error);
            }

            Long utilisateurId = Long.valueOf(utilisateurIdString);

            Message message = messagerieService.envoyerMessage(
                    messagerieId,
                    utilisateurId,
                    contenu);

            return ResponseEntity.ok(message);

        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "L'identifiant de l'utilisateur est invalide.");
            return ResponseEntity.badRequest().body(error);

        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}