package com.covoiturage.backend.annonce.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.DatePasseeException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@Service
public class AnnonceService {

    private final UtilisateurService utilisateurService;
    private final AnnonceRepository annonceRepository;

    public AnnonceService(AnnonceRepository annonceRepository,
            UtilisateurService utilisateurService) {
        this.annonceRepository = annonceRepository;
        this.utilisateurService = utilisateurService;
    }

    /**
     * Crée une annonce après validation des lieux et vérification de
     * chevauchement des trajets du conducteur.
     *
     * @param annonce annonce à créer
     * @param prenom prénom du conducteur
     * @param nom nom du conducteur
     */
    public void creerAnnonce(Annonce annonce, String prenom, String nom) {

        if (annonce.getLieuDepart()
                .equalsIgnoreCase(annonce.getLieuArrivee())) {
            throw new LieuxIdentiquesException();
        }

        if (annonce.getDateHeureDepart().isBefore(LocalDateTime.now())) {
            throw new DatePasseeException();
        }

        if (!validerLieuxTrajet(annonce.getLieuDepart(),
                annonce.getLieuArrivee())) {
            throw new LieuxIdentiquesException();
        }
        Utilisateur conducteur = this.utilisateurService
                .rechercherOuCreerUtilisateur(prenom, nom);

        if (!verifierChevauchementTrajets(annonce, conducteur)) {
            throw new ChevauchementTrajetsException();
        }

        annonce.setConducteur(conducteur);
        annonce.setDateHeureCreation(LocalDateTime.now());
        annonce.setNombrePlacesRestantes(annonce.getNombrePlacesTotal());
        this.annonceRepository.save(annonce);
    }

    /**
     * Vérifie que le lieu de départ et le lieu d'arrivée sont différents.
     *
     * @param lieuDepart lieu de départ
     * @param lieuArrivee lieu d'arrivée
     * @return true si les lieux sont différents, sinon false
     */
    private boolean validerLieuxTrajet(String lieuDepart, String lieuArrivee) {
        return !lieuDepart.equals(lieuArrivee);
    }

    /**
     * Vérifie l'absence de chevauchement horaire de trajet pour le conducteur
     * dans une fenêtre de ±2 heures autour du départ de l'annonce.
     *
     * @param annonce annonce à vérifier
     * @param conducteur conducteur associé
     * @return true si aucun chevauchement n'est détecté, sinon false
     */
    private boolean verifierChevauchementTrajets(Annonce annonce,
            Utilisateur conducteur) {
        return this.annonceRepository
                .findByConducteurIdAndDateHeureDepartBetween(conducteur.getId(),
                        annonce.getDateHeureDepart().minusHours(2),
                        annonce.getDateHeureDepart().plusHours(2))
                .isEmpty();
    }

    /**
     * Recherche des annonces selon les critères de trajet et de date de départ.
     *
     * @param lieuDepart lieu de départ recherché
     * @param lieuArrivee lieu d'arrivée recherché
     * @param date date minimale de départ
     * @return liste des annonces correspondant à la recherche
     */
    public List<Annonce> rechercherAnnonces(String lieuDepart,
            String lieuArrivee, LocalDateTime date) {
        return annonceRepository
                .findByLieuDepartAndLieuArriveeAndDateHeureDepartAfterAndNombrePlacesRestantesGreaterThan(
                        lieuDepart, lieuArrivee, date, 0);
    }

    /**
     * Récupère les annonces d'un conducteur.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des annonces du conducteur
     */
    public List<Annonce> getAnnoncesDuConducteur(Long conducteurId) {
        return annonceRepository.findByConducteurId(conducteurId);
    }

    /**
     * Récupère toutes les annonces enregistrées.
     *
     * @return liste complète des annonces
     */
    public List<Annonce> getAll() {
        return annonceRepository.findAll();
    }

    /**
     * Récupère une annonce selon l'identifiant fourni
     *
     * @param idAnnonce
     * @return
     */
    public Annonce getAnnonceById(Long idAnnonce) {
        return annonceRepository.findById(idAnnonce)
                .orElseThrow(() -> new RuntimeException("Annonce non trouvée"));
    }
}
