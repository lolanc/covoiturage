package com.covoiturage.backend.authentification.controller;

import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.authentification.model.ReponseConnexion;
import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.service.AuthentificationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/auth")
public class AuthentificationController {

    private AuthentificationService authentificationService;

    public AuthentificationController(
        AuthentificationService authentificationService) {
        this.authentificationService = authentificationService;
    }

    @PostMapping("/inscrire")
    public ResponseEntity<Void> inscrireUtilisateur(
        @Valid @RequestBody
        RequeteInscription inscriptionUtilisateur) {
        this.authentificationService
            .creerCompteUtilisateur(inscriptionUtilisateur);
        return ResponseEntity.ok().build();
    }
    @PostMapping("/connexion")
    public ResponseEntity<ReponseConnexion> connecter(
        @Valid @RequestBody RequeteConnexion requeteConnexion
    ) {
    
        ReponseConnexion reponse =
            this.authentificationService.connecter(requeteConnexion);
        return ResponseEntity.ok(reponse);
    }
}
