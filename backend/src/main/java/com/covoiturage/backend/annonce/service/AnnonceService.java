package com.covoiturage.backend.annonce.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@Service
public class AnnonceService {

    private AnnonceRepository annonceRepository;
    private UtilisateurService utilisateurService;
    private static final String MESSAGE_SUCCES = "Votre annonce a été créée avec succès !";
    private static final String MESSAGE_ECHEC = "Erreur : Vous avez déjà une annonce avec la même date et dont l'heure de départ est prévu dans la même plage horaire !";
    private static final String MESSAGE_ECHEC_LIEU = "Erreur : Le lieu de départ et le lieu d'arrivée ne peuvent pas être les mêmes !";

    public AnnonceService(AnnonceRepository annonceRepository,
            UtilisateurService utilisateurService) {
        this.annonceRepository = annonceRepository;
        this.utilisateurService = utilisateurService;
    }

    public String creerAnnonce(Annonce annonce, String prenom, String nom) {
        Utilisateur conducteur = this.utilisateurService.rechercherOuCreerUtilisateur(prenom, nom);

        if (!validerLieuxTrajet(annonce.getLieuDepart(), annonce.getLieuArrivee())) {
            return MESSAGE_ECHEC_LIEU;
        } else if (verifierChevauchementTrajets(annonce, conducteur)) {
            annonce.setConducteur(conducteur);
            annonce.setDateHeureCreation(LocalDateTime.now());
            annonce.setNombrePlacesRestantes(annonce.getNombrePlacesTotal());
            this.annonceRepository.save(annonce);
            return MESSAGE_SUCCES;
        }
        return MESSAGE_ECHEC;
    }

    private boolean validerLieuxTrajet(String lieuDepart, String lieuArrivee) {
        return !lieuDepart.equals(lieuArrivee);
    }

    private boolean verifierChevauchementTrajets(Annonce annonce, Utilisateur conducteur) {
        LocalDateTime dateHeureDepartDebut = annonce.getDateHeureDepart().minusHours(2);
        LocalDateTime dateHeureDepartFin = annonce.getDateHeureDepart().plusHours(2);
        return this.annonceRepository
                .findByConducteur_IdAndDateHeureDepartBetween(conducteur.getId(), dateHeureDepartDebut,
                        dateHeureDepartFin)
                .isEmpty();
    }

}