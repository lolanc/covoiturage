package com.covoiturage.backend.reservation.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.exception.DatePasseeException;
import com.covoiturage.backend.reservation.exception.ConducteurNonAutoriseException;
import com.covoiturage.backend.reservation.exception.PlacesInsuffisantesException;
import com.covoiturage.backend.reservation.exception.ReservationNotFoundException;
import com.covoiturage.backend.reservation.exception.ReservationStatutInvalideException;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

/**
 * Service métier gérant les opérations liées aux réservations de covoiturage.
 *
 * Ce service encapsule toute la logique de gestion des réservations :
 * consultation, acceptation, refus et annulation. Il assure la cohérence des
 * données et l'application des règles métier (vérification des droits, gestion
 * des places disponibles, transitions de statut valides).
 *
 * Les opérations sont transactionnelles pour garantir l'intégrité des données
 * lors des modifications simultanées.
 *
 */
@Service
public class ReservationService {

    private final AnnonceRepository annonceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ReservationRepository reservationRepository;

    private static final String STATUT_EN_ATTENTE = "EN ATTENTE";
    private static final String STATUT_ACCEPTEE = "ACCEPTEE";
    private static final String STATUT_REFUSEE = "REFUSEE";

    /**
     * Constructeur du service avec injection des dépendances.
     *
     * @param reservationRepository le repository pour les réservations
     * @param annonceRepository le repository pour les annonces
     * @param utilisateurRepository le repository pour les utilisateurs
     */
    public ReservationService(
            ReservationRepository reservationRepository,
            AnnonceRepository annonceRepository,
            UtilisateurRepository utilisateurRepository) {
        this.reservationRepository = reservationRepository;
        this.annonceRepository = annonceRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    // ========== POUR LE CONDUCTEUR ==========
    /**
     * Récupère toutes les réservations en attente pour un conducteur donné.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des réservations en attente liées à ses annonces
     */
    public List<Reservation> getReservationsEnAttente(Long conducteurId) {
        return reservationRepository
                .findReservationsEnAttenteParConducteur(conducteurId);
    }

    /**
     * Récupère toutes les réservations acceptées pour un conducteur donné.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des réservations acceptées pour ses annonces
     */
    public List<Reservation> getReservationsAcceptees(Long conducteurId) {
        return reservationRepository
                .findReservationsAccepteesParConducteur(conducteurId);
    }

    /**
     * Compte le nombre de réservations en attente pour un conducteur.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return le nombre de réservations en attente
     */
    public long countReservationsEnAttente(Long conducteurId) {
        return reservationRepository
                .countReservationsEnAttenteParConducteur(conducteurId);
    }

    // ========== POUR LE PASSAGER ==========
    /**
     * Récupère toutes les réservations en attente pour un passager donné.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des réservations en attente effectuées par ce passager
     */
    public List<Reservation> getReservationsEnAttentePassager(
            Long passagerId) {
        return reservationRepository
                .findReservationsEnAttenteParPassager(passagerId);
    }

    /**
     * Récupère toutes les réservations acceptées pour un passager donné.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des réservations acceptées pour ce passager
     */
    public List<Reservation> getReservationsAccepteesPassager(
            Long passagerId) {
        return reservationRepository
                .findReservationsAccepteesParPassager(passagerId);
    }

    // ========== ACTIONS SUR LES RÉSERVATIONS ==========
    /**
     * Accepte une réservation en attente.
     *
     * Cette méthode transactionnelle vérifie que : - Le conducteur est bien le
     * propriétaire de l'annonce - La réservation est bien en statut "EN
     * ATTENTE" - Il reste suffisamment de places disponibles
     *
     * En cas de succès, elle met à jour le statut de la réservation et
     * décrémente le nombre de places restantes de l'annonce.
     *
     * @param reservationId l'identifiant de la réservation à accepter
     * @param conducteurId l'identifiant du conducteur qui accepte
     * @return la réservation mise à jour avec le statut ACCEPTEE
     * @throws ReservationNotFoundException si la réservation n'existe pas
     * @throws ConducteurNonAutoriseException si l'utilisateur n'est pas le
     * conducteur
     * @throws ReservationStatutInvalideException si la réservation n'est plus
     * en attente
     * @throws PlacesInsuffisantesException s'il n'y a pas assez de places
     * disponibles
     */
    @Transactional
    public Reservation accepterReservation(Long reservationId,
            Long conducteurId) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(ReservationNotFoundException::new);

        if (!reservation.getAnnonce().getConducteur().getId()
                .equals(conducteurId)) {
            throw new ConducteurNonAutoriseException();
        }

        if (!STATUT_EN_ATTENTE.equals(reservation.getStatut())) {
            throw new ReservationStatutInvalideException();
        }

        Annonce annonce = reservation.getAnnonce();

        if (annonce.getDateHeureDepart().isBefore(LocalDateTime.now())) {
            throw new DatePasseeException(
                    "Impossible d'accepter"
                    + "une réservation pour un trajet passé.");
        }

        if (annonce.getNombrePlacesRestantes() < reservation
                .getNombrePlaces()) {
            throw new PlacesInsuffisantesException();
        }

        reservation.setStatut(STATUT_ACCEPTEE);
        reservation.setDateHeureDecision(LocalDateTime.now());

        annonce.setNombrePlacesRestantes(
                annonce.getNombrePlacesRestantes()
                - reservation.getNombrePlaces());

        annonceRepository.save(annonce);

        return reservationRepository.save(reservation);
    }

    /**
     * Refuse une réservation en attente.
     *
     * Cette méthode transactionnelle vérifie que le conducteur est bien le
     * propriétaire de l'annonce et que la réservation est en attente. Aucune
     * modification des places disponibles n'est effectuée.
     *
     * @param reservationId l'identifiant de la réservation à refuser
     * @param conducteurId l'identifiant du conducteur qui refuse
     * @return la réservation mise à jour avec le statut REFUSEE
     * @throws ReservationNotFoundException si la réservation n'existe pas
     * @throws ConducteurNonAutoriseException si l'utilisateur n'est pas le
     * conducteur
     * @throws ReservationStatutInvalideException si la réservation n'est plus
     * en attente
     */
    @Transactional
    public Reservation refuserReservation(Long reservationId,
            Long conducteurId) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(ReservationNotFoundException::new);

        if (!reservation.getAnnonce().getConducteur().getId()
                .equals(conducteurId)) {
            throw new ConducteurNonAutoriseException();
        }

        if (!STATUT_EN_ATTENTE.equals(reservation.getStatut())) {
            throw new ReservationStatutInvalideException();
        }

        reservation.setStatut(STATUT_REFUSEE);
        reservation.setDateHeureDecision(LocalDateTime.now());

        return reservationRepository.save(reservation);
    }

    /**
     * Annule une réservation.
     *
     * Cette méthode transactionnelle supprime définitivement la réservation. Si
     * la réservation était acceptée, elle restitue les places réservées au
     * nombre de places disponibles de l'annonce avant suppression.
     *
     * @param reservationId l'identifiant de la réservation à annuler
     * @throws ReservationNotFoundException si la réservation n'existe pas
     */
    @Transactional
    public void annulerReservation(Long reservationId) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(ReservationNotFoundException::new);

        if (STATUT_ACCEPTEE.equals(reservation.getStatut())) {
            Annonce annonce = reservation.getAnnonce();
            annonce.setNombrePlacesRestantes(annonce.getNombrePlacesRestantes()
                    + reservation.getNombrePlaces());
            annonceRepository.save(annonce);
        }

        reservationRepository.delete(reservation);
    }

    /**
     * Récupère une réservation par son identifiant.
     *
     * @param idReservation l'identifiant de la réservation
     * @return la réservation si elle existe
     */
    public Optional<Reservation> obtenirReservationParId(Long idReservation) {
        return reservationRepository.findById(idReservation);

    }

    /**
     * Cette fonction permet de créer une réservation pour une offre de
     * covoiturage.
     *
     * @param utilisateurId numéro d'authentification (ID) de l'utilisateur
     * @param nombrePlaces le nombre de place à réserver
     * @param annonceId l'identifiant de l'annonce
     * @return une réservation
     * @throws ResponseStatusException si l'annonce n'existe pas, ou
     * l'utilisateur ne peut être trouvé ou bien le nombre le nombre de places
     * pour un trajet est insuffisant
     */
    @Transactional
    public Reservation reserver(Long utilisateurId, int nombrePlaces,
            Long annonceId) {

        Annonce annonce = annonceRepository.findById(annonceId)
                .orElseThrow(()
                        -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Annonce non trouvée"));

        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(()
                        -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Utilisateur non trouvé"));

        if (annonce.getNombrePlacesRestantes() < nombrePlaces) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Nombre de places insuffisantes pour ce trajet.");
        }

        Reservation reservation = new Reservation();
        reservation.setDateHeureReservation(LocalDateTime.now());
        reservation.setAnnonce(annonce);
        reservation.setPassager(utilisateur);
        reservation.setNombrePlaces(nombrePlaces);
        reservation.setStatut(STATUT_EN_ATTENTE);

        return reservationRepository.save(reservation);

    }
}