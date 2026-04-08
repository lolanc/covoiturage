package com.covoiturage.backend.notification.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.notification.model.Notification;
import com.covoiturage.backend.notification.service.NotificationService;

/**
 * Contrôleur REST responsable de la gestion des notifications.
 *
 * Ce contrôleur expose des endpoints permettant :
 * - de récupérer les notifications d'un utilisateur
 * - de compter les notifications non lues
 * - de marquer une notification comme lue
 *
 * URL de base : /api/notifications
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Constructeur du contrôleur de notifications.
     *
     * @param notificationService service métier de gestion des notifications
     */
    public NotificationController(
            NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    /**
     * Récupère toutes les notifications d'un utilisateur.
     *
     * Les notifications sont triées de la plus récente à la plus ancienne.
     *
     * @param utilisateurId identifiant de l'utilisateur
     * @return liste des notifications de l'utilisateur
     */
    @GetMapping("/utilisateurs/{utilisateurId}")
    public ResponseEntity<List<Notification>> getNotificationsUtilisateur(
            @PathVariable Long utilisateurId) {
        List<Notification> notifications = notificationService
                .getNotificationsUtilisateur(utilisateurId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Compte le nombre de notifications non lues d'un utilisateur.
     *
     * @param utilisateurId identifiant de l'utilisateur
     * @return réponse contenant le nombre de notifications non lues
     */
    @GetMapping("/utilisateurs/{utilisateurId}/count-non-lues")
    public ResponseEntity<Map<String, Long>> countNotificationsNonLues(
            @PathVariable Long utilisateurId) {
        long count = notificationService
                .compterNotificationsNonLues(utilisateurId);

        Map<String, Long> response = new HashMap<>();
        response.put("count", count);

        return ResponseEntity.ok(response);
    }

    /**
     * Marque une notification comme lue.
     *
     * @param notificationId identifiant de la notification
     * @return réponse HTTP 200 si la mise à jour a réussi
     */
    @PutMapping("/{notificationId}/lue")
    public ResponseEntity<Void> marquerCommeLue(
            @PathVariable Long notificationId) {
        notificationService.marquerCommeLue(notificationId);
        return ResponseEntity.ok().build();
    }
}