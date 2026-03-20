package com.covoiturage.backend.authentification.controller;

import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.authentification.filtre.AuthentificationFiltre;
import com.covoiturage.backend.authentification.model.ReponseConnexion;
import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.service.AuthentificationService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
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

        // Set the JWT as an HttpOnly cookie instead of returning it in the body
        Cookie authCookie = new Cookie(
            AuthentificationFiltre.SESSION_COOKIE_NAME, resultat.getToken());
        authCookie.setHttpOnly(true);
        authCookie.setSecure(false); // set to false locally if not or dtrue in
                                     // production using HTTPS
        authCookie.setPath("/");
        authCookie.setMaxAge(24 * 60 * 60); // 24h matches jwt.expiration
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
}
