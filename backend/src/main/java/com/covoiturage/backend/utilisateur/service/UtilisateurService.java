package com.covoiturage.backend.utilisateur.service;

import org.springframework.stereotype.Service;

import com.covoiturage.backend.authentification.model.RequeteModificationProfil;
import com.covoiturage.backend.exception.CourrielExistantException;
import com.covoiturage.backend.exception.NomUtilisateurExistantException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@Service
public class UtilisateurService {

    private final UtilisateurRepository repository;

    public UtilisateurService(UtilisateurRepository repository) {
        this.repository = repository;
    }

    public Utilisateur findByEmail(String email) {
        Utilisateur utilisateur = repository.findByEmail(email);
        if (utilisateur == null) {
            throw new RuntimeException("Utilisateur non trouvé : " + email);
        }
        return utilisateur;
    }

    public Utilisateur modifierProfil(String courriel, RequeteModificationProfil requete) {
        Utilisateur utilisateur = this.findByEmail(courriel);

        if (requete.getCourriel() != null) {
            String nouveauCourriel = requete.getCourriel().toLowerCase();
            if (!nouveauCourriel.equals(utilisateur.getEmail())) {
                Utilisateur courrielExistant = repository.findByEmail(nouveauCourriel);
                if (courrielExistant != null) {
                    throw new CourrielExistantException();
                }
            }
            utilisateur.setEmail(nouveauCourriel);
        }

        if (requete.getNomUtilisateur() != null) {
            String nouveauNom = requete.getNomUtilisateur();
            if (!nouveauNom.equals(utilisateur.getNomUtilisateur())) {
                Utilisateur nomExistant = repository.findByNomUtilisateur(nouveauNom);
                if (nomExistant != null) {
                    throw new NomUtilisateurExistantException();
                }
            }
            utilisateur.setNomUtilisateur(nouveauNom);
        }

        if (requete.getPrenom() != null) utilisateur.setPrenom(requete.getPrenom());
        if (requete.getNom() != null) utilisateur.setNom(requete.getNom());

        return this.save(utilisateur);
    }

    public Utilisateur save(Utilisateur utilisateur) {
        return repository.save(utilisateur);
    }
}