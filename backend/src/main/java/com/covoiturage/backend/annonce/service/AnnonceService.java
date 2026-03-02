package com.covoiturage.backend.annonce.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;

import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@Service
public class AnnonceService {
    private UtilisateurService utilisateurService;
    private final AnnonceRepository annonceRepository;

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

    public List<Annonce> rechercherAnnonces(String lieuDepart, String lieuArrivee, LocalDateTime date) {
        return annonceRepository
                .findByLieuDepartAndLieuArriveeAndDateHeureDepartAfterAndNombrePlacesRestantesGreaterThan(
                        lieuDepart, lieuArrivee, date, 0);
    }

    // méthode pour afficher les annonces du conducteur
    public List<Annonce> getAnnoncesDuConducteur(Long conducteurId) {
        return annonceRepository.findByConducteurId(conducteurId);
    }
    public List<Annonce> getAll() {
        return annonceRepository.findAll();
    }
    public Annonce getAnnonceById( Long idAnnonce){
        return annonceRepository.findById(idAnnonce)
            .orElseThrow(() -> new RuntimeException("Annonce non trouvée"));
    }
}