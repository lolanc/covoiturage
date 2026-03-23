package com.covoiturage.backend.utilisateur.service;

import org.springframework.stereotype.Service;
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
}