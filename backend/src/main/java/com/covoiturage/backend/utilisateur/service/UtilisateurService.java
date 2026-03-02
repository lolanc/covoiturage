package com.covoiturage.backend.utilisateur.service;

import org.springframework.stereotype.Service;

import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@Service
public class UtilisateurService {
    private UtilisateurRepository utilisateurRepository;

    public UtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    public Utilisateur rechercherOuCreerUtilisateur(String prenom, String nom) {
        Utilisateur utilisateur = this.utilisateurRepository.findByPrenomAndNom(prenom, nom);
        if (utilisateur == null) {
            String email = prenom.toLowerCase() + "." + nom.toLowerCase() + "@gmail.com";
            utilisateur = new Utilisateur(prenom, nom, email);
            this.utilisateurRepository.save(utilisateur);
        }
        return utilisateur;
    }

}