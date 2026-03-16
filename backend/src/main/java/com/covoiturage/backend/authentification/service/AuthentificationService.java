package com.covoiturage.backend.authentification.service;

import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.config.SecuriteConfiguration;
import com.covoiturage.backend.exception.CourrielExistantException;
import com.covoiturage.backend.exception.NomUtilisateurExistantException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthentificationService {

    private UtilisateurRepository utilisateurRepository;
    private SecuriteConfiguration securiteConfiguration;

    public AuthentificationService(
        UtilisateurRepository utilisateurRepository,
        SecuriteConfiguration securiteConfiguration) {
        this.utilisateurRepository = utilisateurRepository;
        this.securiteConfiguration = securiteConfiguration;
    }

    public void creerCompteUtilisateur(
        RequeteInscription inscriptionUtilisateur) {
        if (this.utilisateurRepository
            .findByEmail(
                inscriptionUtilisateur.getCourriel().toLowerCase()) != null) {
            throw new CourrielExistantException();
        }

        if (this.utilisateurRepository
            .findByNomUtilisateur(
                inscriptionUtilisateur.getNomUtilisateur()) != null) {
            throw new NomUtilisateurExistantException();
        }

        utilisateurRepository.save(new Utilisateur(
            inscriptionUtilisateur.getPrenom(),
            inscriptionUtilisateur.getNom(),
            inscriptionUtilisateur.getCourriel().toLowerCase(),
            inscriptionUtilisateur.getNomUtilisateur().toLowerCase(),
            securiteConfiguration.encoderMotDePasse()
                .encode(inscriptionUtilisateur.getMotDePasse())));

    }
}
