package com.covoiturage.backend.authentification.controller;

import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.authentification.filtre.AuthentificationFiltre;
import com.covoiturage.backend.authentification.model.ReponseConnexion;
import com.covoiturage.backend.authentification.model.ReponseUtilisateur;
import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.model.RequeteReinitialisation;
import com.covoiturage.backend.authentification.model.RequeteModificationProfil;
import com.covoiturage.backend.authentification.service.AuthentificationService;
import com.covoiturage.backend.authentification.util.UtilitaireAuthentification;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;
import com.covoiturage.backend.authentification.model.RequeteReinitialisationMdp;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import java.security.Principal;

import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/auth")
public class AuthentificationController {

    private AuthentificationService authentificationService;
    private final UtilisateurService utilisateurService;

    public AuthentificationController(
        AuthentificationService authentificationService,
        UtilisateurService utilisateurService) {
        this.authentificationService = authentificationService;
        this.utilisateurService = utilisateurService;
    }

    @PostMapping("/inscrire")
    public ResponseEntity<ReponseConnexion> inscrireUtilisateur(
        @Valid @RequestBody
        RequeteInscription inscriptionUtilisateur,
        HttpServletResponse reponse) {
        this.authentificationService
            .creerCompteUtilisateur(inscriptionUtilisateur);

        ReponseConnexion resultat = authentificationService.connecter(
            new RequeteConnexion(
                inscriptionUtilisateur.getCourriel(),
                inscriptionUtilisateur.getMotDePasse()));

        Cookie authCookie = new Cookie(
            AuthentificationFiltre.SESSION_COOKIE_NAME, resultat.getToken());
        authCookie.setHttpOnly(true);
        authCookie.setSecure(false);
        authCookie.setPath("/");
        authCookie.setMaxAge(24 * 60 * 60);
        reponse.addCookie(authCookie);

        return ResponseEntity.ok(resultat);
    }

    @PostMapping("/connexion")
    public ResponseEntity<ReponseConnexion> connecter(
        @Valid @RequestBody
        RequeteConnexion requeteConnexion,
        HttpServletResponse reponse) {
        ReponseConnexion resultat = authentificationService
            .connecter(requeteConnexion);

        Cookie authCookie = new Cookie(
            AuthentificationFiltre.SESSION_COOKIE_NAME, resultat.getToken());
        authCookie.setHttpOnly(true);
        authCookie.setSecure(false);
        authCookie.setPath("/");
        authCookie.setMaxAge(24 * 60 * 60);
        reponse.addCookie(authCookie);

        return ResponseEntity.ok(resultat);
    }

    @PostMapping("/deconnexion")
    public ResponseEntity<Void> deconnecter(HttpServletResponse reponse) {

        Cookie cookieExpire = new Cookie(
            AuthentificationFiltre.SESSION_COOKIE_NAME, null);
        cookieExpire.setPath("/");
        cookieExpire.setHttpOnly(true);
        cookieExpire.setSecure(true);
        cookieExpire.setMaxAge(0);
        reponse.addCookie(cookieExpire);

        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    public ResponseEntity<ReponseUtilisateur> getUtilisateurConnecte(
        Principal principal) {
        String courriel = UtilitaireAuthentification
            .extraireCourrielAuthentifie(principal);
        Utilisateur utilisateur = utilisateurService.findByEmail(courriel);

        return ResponseEntity.ok(new ReponseUtilisateur(
            utilisateur.getId(),
            utilisateur.getPrenom(),
            utilisateur.getNom(),
            utilisateur.getEmail(),
            utilisateur.getNomUtilisateur()));
    }

    @PostMapping("/recuperer-lien-reinitialisation")
    public ResponseEntity<Void> recupererLienReinitialisation(
        @RequestBody
        RequeteReinitialisation requete) {

        authentificationService
            .demanderlienReinitialisation(requete.getCourriel());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/me")
    public ResponseEntity<ReponseUtilisateur> modifierProfil(
        @RequestBody
        RequeteModificationProfil requete,
        Principal principal) {
        String courriel = UtilitaireAuthentification
            .extraireCourrielAuthentifie(principal);

        Utilisateur utilisateur = utilisateurService.modifierProfil(courriel,
            requete);

        return ResponseEntity.ok(new ReponseUtilisateur(
            utilisateur.getId(),
            utilisateur.getPrenom(),
            utilisateur.getNom(),
            utilisateur.getEmail(),
            utilisateur.getNomUtilisateur()));
    }

    @PostMapping("/reinitialiser-mot-de-passe")
    public ResponseEntity<Void> reinitialiserMotDePasse(
        @RequestBody
        RequeteReinitialisationMdp requete,
        @RequestParam
        String token) {

        authentificationService
            .reinitialiserMotDePasse(requete, token);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verifier-token-reinitialisation")
    public ResponseEntity<Void> verifierValiditeTokenReinitialisation(
        @RequestParam
        String token) {
        authentificationService.verifierTokenReinitialisation(token);
        return ResponseEntity.ok().build();
    }

}