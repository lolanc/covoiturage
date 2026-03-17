package com.covoiturage.backend.annonce.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.DatePasseeException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;
import com.covoiturage.backend.trajet.model.Trajet;
import com.covoiturage.backend.trajet.repository.TrajetRepository;

/**
 * Service métier responsable de la gestion des annonces de covoiturage.
 *
 * Cette classe contient la logique de création, de validation et de
 * récupération des annonces.
 */
@Service
public class AnnonceService {

    private final UtilisateurService utilisateurService;
    private final AnnonceRepository annonceRepository;
    private final TrajetRepository trajetRepository;

    /**
     * Constructeur du service Annonce.
     *
     * @param annonceRepository   repository des annonces
     * @param utilisateurService  service de gestion des utilisateurs
     * @param trajetRepository    repository des trajets
     */
    public AnnonceService(AnnonceRepository annonceRepository,
                          UtilisateurService utilisateurService, 
                          TrajetRepository trajetRepository){
        this.annonceRepository = annonceRepository;
        this.utilisateurService = utilisateurService;
        this.trajetRepository = trajetRepository; 
    }

    /**
     * Crée une annonce après validation des données métier :
     * <ul>
     *     <li>Les lieux de départ et d'arrivée doivent être différents</li>
     *     <li>La date ne doit pas être passée</li>
     *     <li>Le conducteur ne doit pas avoir de trajet en conflit horaire</li>
     * </ul>
     *
     * @param annonce annonce à créer
     * @param prenom  prénom du conducteur
     * @param nom     nom du conducteur
     * @throws LieuxIdentiquesException        si les lieux sont identiques
     * @throws DatePasseeException             si la date est passée
     * @throws ChevauchementTrajetsException   si un conflit de trajet existe
     */
    public void creerAnnonce(Annonce annonce, String prenom, String nom) {

        if (annonce.getLieuDepart()
                .equalsIgnoreCase(annonce.getLieuArrivee())) {
            throw new LieuxIdentiquesException();
        }

        if (annonce.getDateHeureDepart().isBefore(LocalDateTime.now())) {
            throw new DatePasseeException();
        }

        if (!validerLieuxTrajet(
                annonce.getLieuDepart(),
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
     * @param lieuDepart  lieu de départ
     * @param lieuArrivee lieu d'arrivée
     * @return true si les lieux sont différents, sinon false
     */
    private boolean validerLieuxTrajet(String lieuDepart,
                                       String lieuArrivee) {
        return !lieuDepart.equalsIgnoreCase(lieuArrivee);
    }

    /**
     * Vérifie l'absence de chevauchement de trajets pour un conducteur.
     * <p>
     * La vérification est faite dans une fenêtre de ±2 heures autour
     * de la date de départ de l'annonce.
     *
     * @param annonce    annonce à vérifier
     * @param conducteur conducteur concerné
     * @return true si aucun chevauchement n'est détecté, sinon false
     */
    private boolean verifierChevauchementTrajets(Annonce annonce,
                                                 Utilisateur conducteur) {
        return this.annonceRepository
                .findByConducteurIdAndDateHeureDepartBetween(
                        conducteur.getId(),
                        annonce.getDateHeureDepart().minusHours(2),
                        annonce.getDateHeureDepart().plusHours(2))
                .isEmpty();
    }

    /**
     * Recherche des annonces selon les critères de trajet et de date.
     *
     * @param lieuDepart  lieu de départ
     * @param lieuArrivee lieu d'arrivée
     * @param date        date minimale de départ
     * @return liste des annonces correspondantes
     */
    public List<Annonce> rechercherAnnonces(String lieuDepart,
                                            String lieuArrivee,
                                            LocalDateTime date) {
        return annonceRepository
                .findByLieuDepartAndLieuArriveeAndDateHeureDepartAfter(
                        lieuDepart, lieuArrivee, date);
    }

    /**
     * Récupère toutes les annonces d'un conducteur.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des annonces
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
     * Récupère une annonce à partir de son identifiant.
     *
     * @param idAnnonce identifiant de l'annonce
     * @return l'annonce trouvée
     * @throws RuntimeException si aucune annonce n'est trouvée
     */
    public Annonce getAnnonceById(Long idAnnonce) {
        return annonceRepository.findById(idAnnonce)
                .orElseThrow(() ->
                        new RuntimeException("Annonce non trouvée"));
    }

    /**
    * Récupère les annonces actives d'un conducteur.
    * Une annonce est active si elle n'a pas de trajets terminés.
    *
    * @param conducteurId identifiant du conducteur
    * @return liste des annonces actives
    */
    public List<Annonce> getAnnoncesActivesDuConducteur(Long conducteurId) {

        List<Annonce> annonces = annonceRepository
                .findByConducteurId(conducteurId);

        List<Trajet> trajetsTermines = trajetRepository
                .findTrajetsTerminesParAnnonceConducteur(conducteurId);

        Set<Long> idsAnnoncesTerminees = trajetsTermines.stream()
                .map(t -> t.getReservationAcceptee().getAnnonce().getId())
                .collect(Collectors.toSet());

        return annonces.stream()
                .filter(a -> !idsAnnoncesTerminees.contains(a.getId()))
                .toList();
    }
}