package com.covoiturage.backend.annonce.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.DatePasseeException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.exception.LimiteModificationException;
import com.covoiturage.backend.messagerie.service.MessagerieService;
import com.covoiturage.backend.notification.service.NotificationService;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.trajet.model.Trajet;
import com.covoiturage.backend.trajet.repository.TrajetRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

/**
 * Service métier responsable de la gestion des annonces de covoiturage.
 *
 * Cette classe contient la logique de création, de validation et de
 * récupération des annonces.
 */
@Service
public class AnnonceService {

    private final UtilisateurRepository utilisateurRepository;
    private final AnnonceRepository annonceRepository;
    private final TrajetRepository trajetRepository;
    private final ReservationRepository reservationRepository;
    private final MessagerieService messagerieService;
    private final NotificationService notificationService;

    /**
     * Constructeur du service Annonce.
     *
     * @param annonceRepository repository des annonces
     * @param trajetRepository repository des trajets
     * @param utilisateurRepository repository de gestion des utilisateurs
     * @param reservationRepository repository des réservations
     * @param messagerieService service de messagerie
     * @param notificationService service de notifications
     */
    public AnnonceService(
            AnnonceRepository annonceRepository,
            TrajetRepository trajetRepository,
            UtilisateurRepository utilisateurRepository,
            ReservationRepository reservationRepository,
            MessagerieService messagerieService,
            NotificationService notificationService) {
        this.annonceRepository = annonceRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.trajetRepository = trajetRepository;
        this.reservationRepository = reservationRepository;
        this.messagerieService = messagerieService;
        this.notificationService = notificationService;
    }

    /**
     * Crée une annonce après validation des données métier : les lieux de
     * départ et d'arrivée doivent être différents, la date ne doit pas être
     * passée, le conducteur ne doit pas avoir de trajet en conflit horaire.
     *
     * @param annonce annonce à créer
     * @param courrielConducteur courriel du conducteur publiant l'annonce
     * @throws LieuxIdentiquesException si les lieux sont identiques
     * @throws DatePasseeException si la date est passée
     * @throws ChevauchementTrajetsException si un conflit de trajet existe
     */
    public void creerAnnonce(Annonce annonce, String courrielConducteur) {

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

        Utilisateur conducteur = this.utilisateurRepository
                .findByEmail(courrielConducteur);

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
    private boolean validerLieuxTrajet(
            String lieuDepart,
            String lieuArrivee) {
        return !lieuDepart.equalsIgnoreCase(lieuArrivee);
    }

    /**
     * Vérifie l'absence de chevauchement de trajets pour un conducteur.
     * <p>
     * La vérification est faite dans une fenêtre de ±2 heures autour de la date
     * de départ de l'annonce.
     *
     * @param annonce annonce à vérifier
     * @param conducteur conducteur concerné
     * @return true si aucun chevauchement n'est détecté, sinon false
     */
    private boolean verifierChevauchementTrajets(
            Annonce annonce,
            Utilisateur conducteur) {
        return this.annonceRepository
                .findByConducteurIdAndDateHeureDepartBetween(
                        conducteur.getId(),
                        annonce.getDateHeureDepart().minusHours(2),
                        annonce.getDateHeureDepart().plusHours(2))
                .isEmpty();
    }

    /**
     * Recherche des annonces selon les critères de trajet et de date, en
     * excluant les annonces sans places disponibles.
     *
     * @param lieuDepart lieu de départ
     * @param lieuArrivee lieu d'arrivée
     * @param date date minimale de départ
     * @return liste des annonces correspondantes avec des places disponibles
     */
    public List<Annonce> rechercherAnnonces(
            String lieuDepart,
            String lieuArrivee,
            LocalDate date) {

        String villeDepart = extraireVille(lieuDepart);
        String villeArrivee = extraireVille(lieuArrivee);

        LocalDateTime debut = date.atStartOfDay();
        LocalDateTime fin = date.atTime(23, 59, 59);

        return annonceRepository
                .rechercherFlexible(villeDepart, villeArrivee, debut, fin);
    }

    /**
     * Extrait le nom de la ville à partir d'un label Photon ou d'une saisie
     * libre. Si la valeur contient une virgule, seul le segment avant la
     * première virgule est retourné. Sinon la valeur originale est retournée.
     *
     * @param label label potentiellement composé
     * @return nom de la ville seul
     */
    private String extraireVille(String label) {
        if (label == null) {
            return null;
        }
        int virgule = label.indexOf(',');
        return (virgule >= 0
                ? label.substring(0, virgule)
                : label).trim();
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
                .orElseThrow(() -> new RuntimeException("Annonce non trouvée"));
    }

    /**
     * Récupère les annonces actives d'un conducteur. Une annonce est active si
     * elle n'a pas de trajets terminés.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des annonces actives
     */
    public List<Annonce> getAnnoncesActivesDuConducteur(
            Long conducteurId) {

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

    /**
     * Modifie une annonce existante si la modification est faite au moins 72
     * heures avant la date de départ.
     *
     * Cette méthode met également à jour les réservations acceptées si la
     * capacité change, puis envoie un courriel et crée une notification pour
     * les passagers concernés afin de les informer que l'annonce a été
     * modifiée.
     *
     * @param idAnnonce identifiant de l'annonce à modifier
     * @param annonceModifiee nouvelles informations de l'annonce
     */
    @Transactional
    public void modifierAnnonce(
            Long idAnnonce,
            Annonce annonceModifiee) {

        Annonce annonceExistante = annonceRepository.findById(idAnnonce)
                .orElseThrow(
                        () -> new RuntimeException("Annonce introuvable"));

        LocalDateTime dateLimiteModification = annonceExistante
                .getDateHeureDepart()
                .minusHours(72);

        if (LocalDateTime.now().isAfter(dateLimiteModification)) {
            throw new LimiteModificationException();
        }

        if (annonceModifiee.getLieuDepart().equalsIgnoreCase(
                annonceModifiee.getLieuArrivee())) {
            throw new LieuxIdentiquesException();
        }

        if (annonceModifiee.getDateHeureDepart().isBefore(
                LocalDateTime.now())) {
            throw new DatePasseeException();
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

                int placesReservation = reservation.getNombrePlaces();

                if (placesReservation <= placesAAnnuler) {
                    reservation.setStatut("REFUSEE");
                    reservation.setDateHeureDecision(LocalDateTime.now());
                    reservationRepository.save(reservation);
                    placesAAnnuler -= placesReservation;
                } else {
                    reservation.setNombrePlaces(
                            placesReservation - placesAAnnuler);
                    reservationRepository.save(reservation);
                    placesAAnnuler = 0;
                }
            }
        }

        int nouvellesPlacesAcceptees = 0;

        List<Reservation> reservationsApres = reservationRepository
                .findReservationsAccepteesParAnnoncePourReduction(idAnnonce);

        for (Reservation reservation : reservationsApres) {
            nouvellesPlacesAcceptees += reservation.getNombrePlaces();
        }

        annonceExistante.setLieuDepart(annonceModifiee.getLieuDepart());
        annonceExistante.setLieuArrivee(annonceModifiee.getLieuArrivee());
        annonceExistante.setDateHeureDepart(
                annonceModifiee.getDateHeureDepart());
        annonceExistante.setPrixParPlace(
                annonceModifiee.getPrixParPlace());
        annonceExistante.setNombrePlacesTotal(nouveauNombrePlaces);
        annonceExistante.setNombrePlacesRestantes(
                nouveauNombrePlaces - nouvellesPlacesAcceptees);
        annonceExistante.setDescription(
                annonceModifiee.getDescription());

        annonceRepository.save(annonceExistante);

        for (Reservation reservation : reservationsApres) {
            messagerieService.envoyerEmailAnnonceModifiee(reservation);
            notificationService.creerNotificationAnnonceModifiee(
                    reservation.getPassager(),
                    reservation.getAnnonce());
        }
    }

    /**
     * Supprime une annonce et refuse toutes ses réservations associées.
     *
     * Cette méthode envoie également un courriel et crée une notification pour
     * les passagers concernés afin de les informer que l'annonce a été
     * supprimée.
     *
     * @param idAnnonce identifiant de l'annonce à supprimer
     */
    @Transactional
    public void supprimerAnnonce(Long idAnnonce) {

        Annonce annonce = annonceRepository.findById(idAnnonce)
                .orElseThrow(
                        () -> new RuntimeException("Annonce introuvable"));

        List<Reservation> reservations = reservationRepository
                .findByAnnonceId(idAnnonce);

        for (Reservation reservation : reservations) {
            reservation.setStatut("REFUSEE");
            reservation.setDateHeureDecision(LocalDateTime.now());
            reservationRepository.save(reservation);

            messagerieService.envoyerEmailAnnonceSupprimee(reservation);
            notificationService.creerNotificationAnnonceSupprimee(
                    reservation.getPassager(),
                    reservation.getAnnonce());
        }

        reservationRepository.deleteAll(reservations);
        annonceRepository.delete(annonce);
    }

    /**
     * Récupère les annonces futures avec des places encore disponibles.
     *
     * @return liste des annonces futures
     */
    public List<Annonce> getFutureAnnonces() {
        LocalDateTime debutAujourdhui = LocalDate.now().atStartOfDay();
        return annonceRepository.findAll().stream()
                .filter(a -> !a.getDateHeureDepart().isBefore(
                        debutAujourdhui))
                .filter(a -> a.getNombrePlacesRestantes() > 0)
                .toList();
    }
}