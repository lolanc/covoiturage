package com.covoiturage.backend.messagerie.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

import com.covoiturage.backend.messagerie.service.MessagerieService;

/**
 * Contrôleur pour la messagerie.
 */
@RestController
@RequestMapping("/api/messagerie")
public class MessagerieController {

    private final MessagerieService messagerieService;

    /**
     * Constructeur.
     *
     * @param messagerieService service de messagerie
     */
    public MessagerieController(MessagerieService messagerieService) {
        this.messagerieService = messagerieService;
    }

    /**
     * Endpoint pour tester l’envoi d’un email.
     *
     * @param email email du destinataire
     * @return OK
     */
    @PostMapping("/test-email")
    public ResponseEntity<Void> envoyerEmailTest(
        @RequestParam String email) {

        messagerieService.envoyerEmailTest(email);
        return ResponseEntity.ok().build();
    }
}