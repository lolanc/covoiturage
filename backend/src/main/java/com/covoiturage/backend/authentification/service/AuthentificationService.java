package com.covoiturage.backend.authentification.service;

import com.covoiturage.backend.authentification.model.ReponseConnexion;
import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.config.SecuriteConfiguration;
import com.covoiturage.backend.exception.CourrielExistantException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

import java.util.Optional;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuthentificationService {
   

    private final UtilisateurRepository utilisateurRepository;
    private final SecuriteConfiguration securiteConfiguration;
    private final JwtService jwtService;

    public AuthentificationService(
            UtilisateurRepository utilisateurRepository,
            SecuriteConfiguration securiteConfiguration,
            JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.securiteConfiguration = securiteConfiguration;
        this.jwtService = jwtService;
    }

    public void creerCompteUtilisateur(RequeteInscription inscription) {
        String email = inscription.getCourriel().toLowerCase();
        Utilisateur utilisateurExistant = utilisateurRepository.findByEmail(email);

        if (utilisateurExistant != null) {
            throw new CourrielExistantException();
        }

        utilisateurRepository.save(
                new Utilisateur(
                        inscription.getPrenom(),
                        inscription.getNom(),
                        email.toLowerCase(),
                        securiteConfiguration.encoderMotDePasse()
                                .encode(inscription.getMotDePasse())));
    }

    public ReponseConnexion connecter(RequeteConnexion requete) {
        String courriel = requete.getCourriel().toLowerCase();

        Utilisateur utilisateur = utilisateurRepository.findByEmail(courriel);
        if (utilisateur == null) {
            throw new RuntimeException("Courriel ou mot de passe invalide");
        }
        System.out.println("Utilisateur trouvé : " + utilisateur.getEmail());
        boolean motDePasseValide = securiteConfiguration.encoderMotDePasse()
                .matches(requete.getMotDePasse(), utilisateur.getMotDePasse());

        if (!motDePasseValide) {
            throw new RuntimeException("Courriel ou mot de passe invalide");
        }

        System.out.println("Mot de passe valide : " + motDePasseValide);
        String token = jwtService.genererToken(courriel);
        return new ReponseConnexion("Connexion réussie", token);
    }
}