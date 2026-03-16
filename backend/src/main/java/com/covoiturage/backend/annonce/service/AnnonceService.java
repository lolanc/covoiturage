package com.covoiturage.backend.annonce.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.DatePasseeException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@Service
public class AnnonceService {
    private final UtilisateurService utilisateurService;
    private final AnnonceRepository annonceRepository;
    private final ReservationRepository reservationRepository;

    public AnnonceService(
        AnnonceRepository annonceRepository,
        UtilisateurService utilisateurService,
        ReservationRepository reservationRepository) {
        this.annonceRepository = annonceRepository;
        this.utilisateurService = utilisateurService;
        this.reservationRepository = reservationRepository;
    }

    /**
     * Crée une annonce après validation des lieux et vérification de
     * chevauchement des trajets du conducteur.
     *
     * @param annonce annonce à créer
     * @param prenom  prénom du conducteur
     * @param nom     nom du conducteur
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
     * @param lieuDepart  lieu de départ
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
     * @param annonce    annonce à vérifier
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
     * @param lieuDepart  lieu de départ recherché
     * @param lieuArrivee lieu d'arrivée recherché
     * @param date        date minimale de départ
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
     * @param idAnnonce identifiant de l'annonce
     * @return annonce trouvée
     */
    public Annonce getAnnonceById(Long idAnnonce) {
        return annonceRepository.findById(idAnnonce)
            .orElseThrow(() -> new RuntimeException("Annonce non trouvée"));
    }

    /**
     * Modifie une annonce existante si la modification est faite
     * au moins 72 heures avant la date de départ.
     *
     * Si le nouveau nombre de places est inférieur aux places déjà acceptées,
     * le système refuse les dernières réservations acceptées jusqu'à ce que le
     * total des places acceptées soit compatible avec le nouveau total.
     *
     * @param idAnnonce identifiant de l'annonce à modifier
     * @param annonceModifiee nouvelles informations de l'annonce
     */
    @Transactional
    public void modifierAnnonce(Long idAnnonce, Annonce annonceModifiee) {
        Annonce annonceExistante = annonceRepository.findById(idAnnonce)
            .orElseThrow(() -> new RuntimeException("Annonce introuvable"));

        LocalDateTime dateLimiteModification = annonceExistante
            .getDateHeureDepart()
            .minusHours(72);

        if (LocalDateTime.now().isAfter(dateLimiteModification)) {
            throw new RuntimeException(
                "Modification impossible a moins de 72h du depart"
            );
        }

        int nouveauNombrePlaces = annonceModifiee.getNombrePlacesTotal();

        List<Reservation> reservationsAcceptees = reservationRepository
            .findReservationsAccepteesParAnnoncePourReduction(idAnnonce);

        int placesAcceptees = 0;
        for (Reservation reservation : reservationsAcceptees) {
            placesAcceptees += reservation.getNombrePlaces();
        }

        if (placesAcceptees > nouveauNombrePlaces) {
            int placesAAnnuler = placesAcceptees - nouveauNombrePlaces;

            for (Reservation reservation : reservationsAcceptees) {
                if (placesAAnnuler <= 0) {
                    break;
                }

                reservation.setStatut("REFUSEE");
                reservation.setDateHeureDecision(LocalDateTime.now());
                reservationRepository.save(reservation);

                placesAAnnuler -= reservation.getNombrePlaces();
            }
        }

        int nouvellesPlacesAcceptees = 0;
        List<Reservation> reservationsAccepteesApresReduction =
            reservationRepository
                .findReservationsAccepteesParAnnoncePourReduction(idAnnonce);

        for (Reservation reservation : reservationsAccepteesApresReduction) {
            nouvellesPlacesAcceptees += reservation.getNombrePlaces();
        }

        annonceExistante.setLieuDepart(annonceModifiee.getLieuDepart());
        annonceExistante.setLieuArrivee(annonceModifiee.getLieuArrivee());
        annonceExistante.setDateHeureDepart(
            annonceModifiee.getDateHeureDepart()
        );
        annonceExistante.setPrixParPlace(annonceModifiee.getPrixParPlace());
        annonceExistante.setNombrePlacesTotal(nouveauNombrePlaces);
        annonceExistante.setNombrePlacesRestantes(
            nouveauNombrePlaces - nouvellesPlacesAcceptees
        );

        annonceRepository.save(annonceExistante);
    }

    @Transactional
    public void supprimerAnnonce(Long idAnnonce) {
        Annonce annonce = annonceRepository.findById(idAnnonce)
            .orElseThrow(() -> new RuntimeException("Annonce introuvable"));

        List<Reservation> reservations = reservationRepository
            .findByAnnonceId(idAnnonce);

        for (Reservation reservation : reservations) {
            reservation.setStatut("REFUSEE");
            reservation.setDateHeureDecision(LocalDateTime.now());
            reservationRepository.save(reservation);
        }

        reservationRepository.deleteAll(reservations);
        annonceRepository.delete(annonce);
    }
}