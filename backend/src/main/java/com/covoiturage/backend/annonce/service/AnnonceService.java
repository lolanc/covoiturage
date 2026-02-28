package com.covoiturage.backend.annonce.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@Service
public class AnnonceService {

    private AnnonceRepository annonceRepository;
    private UtilisateurService utilisateurService;

    public AnnonceService(AnnonceRepository annonceRepository,
            UtilisateurService utilisateurService) {
        this.annonceRepository = annonceRepository;
        this.utilisateurService = utilisateurService;
    }

    public void creerAnnonce(Annonce annonce, String prenom, String nom) {
        if (!validerLieuxTrajet(annonce.getLieuDepart(), annonce.getLieuArrivee())) {
            throw new LieuxIdentiquesException();
        }
        Utilisateur conducteur = this.utilisateurService.rechercherOuCreerUtilisateur(prenom, nom);

        if (!verifierChevauchementTrajets(annonce, conducteur)) {
            throw new ChevauchementTrajetsException();
        }

        annonce.setConducteur(conducteur);
        annonce.setDateHeureCreation(LocalDateTime.now());
        annonce.setNombrePlacesRestantes(annonce.getNombrePlacesTotal());
        this.annonceRepository.save(annonce);
    }

    private boolean validerLieuxTrajet(String lieuDepart, String lieuArrivee) {
        return !lieuDepart.equals(lieuArrivee);
    }

    private boolean verifierChevauchementTrajets(Annonce annonce, Utilisateur conducteur) {
        return this.annonceRepository
                .findByConducteur_IdAndDateHeureDepartBetween(conducteur.getId(),
                        annonce.getDateHeureDepart().minusHours(2),
                        annonce.getDateHeureDepart().plusHours(2))
                .isEmpty();
    }

}