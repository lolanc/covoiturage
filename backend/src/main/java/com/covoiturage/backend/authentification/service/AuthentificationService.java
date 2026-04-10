package com.covoiturage.backend.authentification.service;

import com.covoiturage.backend.authentification.model.Reinitialisation;
import com.covoiturage.backend.authentification.model.ReponseConnexion;
import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.model.RequeteReinitialisationMdp;
import com.covoiturage.backend.authentification.repository.ReinitialisationRepository;
import com.covoiturage.backend.config.SecuriteConfiguration;
import com.covoiturage.backend.exception.ConfirmationMotDePasseException;
import com.covoiturage.backend.exception.CourrielExistantException;
import com.covoiturage.backend.exception.NomUtilisateurExistantException;
import com.covoiturage.backend.exception.TokenInvalideException;
import com.covoiturage.backend.messagerie.service.MessagerieService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.logging.Logger;

@Service
public class AuthentificationService {

    Logger logger = Logger.getLogger(getClass().getName());
    private final UtilisateurRepository utilisateurRepository;
    private final SecuriteConfiguration securiteConfiguration;
    private final JwtService jwtService;
    private final ReinitialisationRepository reinitialisationRepository;
    private final MessagerieService messagerieService;

    public AuthentificationService(
        UtilisateurRepository utilisateurRepository,
        SecuriteConfiguration securiteConfiguration,
        JwtService jwtService,
        ReinitialisationRepository reinitialisationRepository,
        MessagerieService messagerieService) {
        this.utilisateurRepository = utilisateurRepository;
        this.securiteConfiguration = securiteConfiguration;
        this.jwtService = jwtService;
        this.reinitialisationRepository = reinitialisationRepository;
        this.messagerieService = messagerieService;
    }

    public void creerCompteUtilisateur(RequeteInscription inscription) {
        String email = inscription.getCourriel().toLowerCase();
        Utilisateur utilisateurExistant = utilisateurRepository
            .findByEmail(email);

        if (utilisateurExistant != null) {
            throw new CourrielExistantException();
        }

        Utilisateur nomUtilisateurExistant = utilisateurRepository
            .findByNomUtilisateur(
                inscription.getNomUtilisateur());

        if (nomUtilisateurExistant != null) {
            throw new NomUtilisateurExistantException();
        }

        utilisateurRepository.save(
            new Utilisateur(
                inscription.getPrenom(),
                inscription.getNom(),
                email.toLowerCase(),
                securiteConfiguration.encoderMotDePasse()
                    .encode(inscription.getMotDePasse()),
                inscription.getNomUtilisateur()));
    }

    public ReponseConnexion connecter(RequeteConnexion requete) {
        String identifiant = requete.getIdentifiant().toLowerCase();

        Utilisateur utilisateur = utilisateurRepository
            .findByEmailOrNomUtilisateur(identifiant, identifiant);
        if (utilisateur == null) {
            throw new RuntimeException("Identifiant ou mot de passe invalide");
        }

        logger.info("Utilisateur trouvé : " + utilisateur.getEmail());
        boolean motDePasseValide = securiteConfiguration.encoderMotDePasse()
            .matches(requete.getMotDePasse(), utilisateur.getMotDePasse());

        if (!motDePasseValide) {
            throw new RuntimeException("Identifiant ou mot de passe invalide");
        }

        logger.info("Mot de passe valide pour l'utilisateur : "
            + utilisateur.getEmail());
        String token = jwtService.genererToken(utilisateur.getEmail());
        return new ReponseConnexion("Connexion réussie", token);
    }

    public void demanderlienReinitialisation(
        String courriel) {
        Utilisateur utilisateur = utilisateurRepository
            .findByEmail(courriel);
        if (utilisateur != null) {
            String token = genererTokenReinitialisationMotDePasse(
                utilisateur);
            messagerieService.envoyerEmailReinitialisationMotDePasse(
                utilisateur,
                token);
        }
    }

    /**
     * Génère un token de réinitialisation du mot de passe pour un utilisateur.
     * 
     * @param courriel
     * @param utilisateur
     * @return le token de réinitialisation généré
     */
    public String genererTokenReinitialisationMotDePasse(
        Utilisateur utilisateur) {
        String token = UUID.randomUUID().toString();
        Reinitialisation jetonUtilisateur = new Reinitialisation();
        jetonUtilisateur.setUtilisateur(utilisateur);
        jetonUtilisateur.setToken(token);
        jetonUtilisateur.setDateExpiration(LocalDateTime.now().plusMinutes(15));

        reinitialisationRepository.save(jetonUtilisateur);
        return token;
    }

    public void reinitialiserMotDePasse(RequeteReinitialisationMdp requete,
        String token) {

        if (!requete.getMotDePasse()
            .equals(requete.getConfirmationMotDePasse())) {
            throw new ConfirmationMotDePasseException();
        }
        Reinitialisation reinitialisation = reinitialisationRepository
            .findByToken(token);
        verifierTokenReinitialisation(token);
        Utilisateur utilisateur = reinitialisation.getUtilisateur();
        utilisateur.setMotDePasse(
            securiteConfiguration.encoderMotDePasse()
                .encode(requete.getMotDePasse()));
        utilisateurRepository.save(utilisateur);
        reinitialisationRepository.delete(reinitialisation);
    }

    public void verifierTokenReinitialisation(
        String token) {
        Reinitialisation reinitialisation = reinitialisationRepository
            .findByToken(token);
        if (reinitialisation == null) {
            throw new TokenInvalideException();
        } else if (reinitialisation.getDateExpiration()
            .isBefore(LocalDateTime.now())) {
            reinitialisationRepository.delete(reinitialisation);
            throw new TokenInvalideException();
        }
    }
}