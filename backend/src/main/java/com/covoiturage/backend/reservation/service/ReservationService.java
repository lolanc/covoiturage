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
import com.covoiturage.backend.messagerie.service.MessagerieService;
import com.covoiturage.backend.notification.service.NotificationService;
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
 * données et l'application des règles métier.
 *
 * Les opérations sont transactionnelles pour garantir l'intégrité des données
 * lors des modifications simultanées.
 */
@Service
public class ReservationService {

    private final AnnonceRepository annonceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ReservationRepository reservationRepository;
    private final MessagerieService messagerieService;
    private final NotificationService notificationService;

    private static final String STATUT_EN_ATTENTE = "EN ATTENTE";
    private static final String STATUT_ACCEPTEE = "ACCEPTEE";
    private static final String STATUT_REFUSEE = "REFUSEE";
    private static final String STATUT_ANNULEE = "ANNULEE";

    /**
     * Constructeur du service avec injection des dépendances.
     *
     * @param reservationRepository repository des réservations
     * @param annonceRepository     repository des annonces
     * @param utilisateurRepository repository des utilisateurs
     * @param messagerieService     service de messagerie
     * @param notificationService   service de notifications
     */
    public ReservationService(
            ReservationRepository reservationRepository,
            AnnonceRepository annonceRepository,
            UtilisateurRepository utilisateurRepository,
            MessagerieService messagerieService,
            NotificationService notificationService) {
        this.reservationRepository = reservationRepository;
        this.annonceRepository = annonceRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.messagerieService = messagerieService;
        this.notificationService = notificationService;
    }

    /**
     * Récupère toutes les réservations en attente pour un conducteur donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des réservations en attente liées à ses annonces
     */
    public List<Reservation> getReservationsEnAttente(Long conducteurId) {
        return reservationRepository
                .findReservationsEnAttenteParConducteur(conducteurId);
    }

    /**
     * Récupère toutes les réservations acceptées pour un conducteur donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des réservations acceptées pour ses annonces
     */
    public List<Reservation> getReservationsAcceptees(Long conducteurId) {
        return reservationRepository
                .findReservationsAccepteesParConducteur(conducteurId);
    }

    /**
     * Compte le nombre de réservations en attente pour un conducteur.
     *
     * @param conducteurId identifiant du conducteur
     * @return nombre de réservations en attente
     */
    public long countReservationsEnAttente(Long conducteurId) {
        return reservationRepository
                .countReservationsEnAttenteParConducteur(conducteurId);
    }

    /**
     * Récupère toutes les réservations en attente pour un passager donné.
     *
     * @param passagerId identifiant du passager
     * @return liste des réservations en attente effectuées par ce passager
     */
    public List<Reservation> getReservationsEnAttentePassager(
            Long passagerId) {
        return reservationRepository
                .findReservationsEnAttenteParPassager(passagerId);
    }

    /**
     * Récupère toutes les réservations acceptées pour un passager donné.
     *
     * @param passagerId identifiant du passager
     * @return liste des réservations acceptées pour ce passager
     */
    public List<Reservation> getReservationsAccepteesPassager(
            Long passagerId) {
        return reservationRepository
                .findReservationsAccepteesParPassager(passagerId);
    }

    /**
     * Accepte une réservation en attente.
     *
     * Cette méthode vérifie que le conducteur est bien le propriétaire de
     * l'annonce, que la réservation est en attente et qu'il reste
     * suffisamment de places.
     *
     * En cas de succès, le statut de la réservation passe à ACCEPTEE,
     * le nombre de places restantes de l'annonce est décrémenté, un courriel
     * est envoyé au passager et une notification interne est créée.
     *
     * @param reservationId identifiant de la réservation à accepter
     * @param conducteurId  identifiant du conducteur qui accepte
     * @return réservation mise à jour avec le statut ACCEPTEE
     * @throws ReservationNotFoundException       si la réservation n'existe pas
     * @throws ConducteurNonAutoriseException     si l'utilisateur n'est pas
     *                                            le conducteur
     * @throws ReservationStatutInvalideException si la réservation n'est
     *                                            plus en attente
     * @throws PlacesInsuffisantesException       s'il n'y a pas assez de places
     *                                            disponibles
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
                    "Impossible d'accepter une réservation pour un trajet passé.");
        }

        if (annonce.getNombrePlacesRestantes() < reservation.getNombrePlaces()) {
            throw new PlacesInsuffisantesException();
        }

        reservation.setStatut(STATUT_ACCEPTEE);
        reservation.setDateHeureDecision(LocalDateTime.now());

        annonce.setNombrePlacesRestantes(
                annonce.getNombrePlacesRestantes()
                        - reservation.getNombrePlaces());

        annonceRepository.save(annonce);

        Reservation reservationSauvegardee = reservationRepository
                .save(reservation);
        messagerieService
                .creerMessageriePourReservation(reservationSauvegardee);

        messagerieService
                .envoyerEmailReservationAcceptee(reservationSauvegardee);

        notificationService
                .creerNotificationReservationAcceptee(
                        reservationSauvegardee);

        return reservationSauvegardee;
    }

    /**
     * Refuse une réservation en attente.
     *
     * Cette méthode vérifie que le conducteur est bien le propriétaire de
     * l'annonce et que la réservation est toujours en attente.
     *
     * En cas de succès, le statut passe à REFUSEE, un courriel est envoyé
     * au passager et une notification interne est créée.
     *
     * @param reservationId identifiant de la réservation à refuser
     * @param conducteurId  identifiant du conducteur qui refuse
     * @return réservation mise à jour avec le statut REFUSEE
     * @throws ReservationNotFoundException       si la réservation n'existe pas
     * @throws ConducteurNonAutoriseException     si l'utilisateur n'est pas
     *                                            le conducteur
     * @throws ReservationStatutInvalideException si la réservation n'est
     *                                            plus en attente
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

        Reservation reservationSauvegardee = reservationRepository
                .save(reservation);

        messagerieService
                .envoyerEmailReservationRefusee(reservationSauvegardee);

        notificationService
                .creerNotificationReservationRefusee(
                        reservationSauvegardee);

        return reservationSauvegardee;
    }

    /**
     * Annule une réservation.
     *
     * Si la réservation était acceptée, les places sont restituées à l'annonce
     * avant la suppression. Un courriel d'annulation est ensuite envoyé et une
     * notification interne est créée.
     *
     * @param reservationId identifiant de la réservation à annuler
     * @throws ReservationNotFoundException si la réservation n'existe pas
     */
    @Transactional
    public void annulerReservation(Long reservationId) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(ReservationNotFoundException::new);

        if (STATUT_ACCEPTEE.equals(reservation.getStatut())) {
            Annonce annonce = reservation.getAnnonce();
            annonce.setNombrePlacesRestantes(
                    annonce.getNombrePlacesRestantes()
                            + reservation.getNombrePlaces());
            annonceRepository.save(annonce);

            messagerieService
                    .desactiverMessageriePourReservation(reservation);

        }
        reservation.setStatut(STATUT_ANNULEE);
        reservation.setDateHeureDecision(LocalDateTime.now());

        messagerieService.envoyerEmailReservationAnnulee(reservation);

        notificationService
                .creerNotificationReservationAnnulee(reservation);

        messagerieService.envoyerEmailReservationAnnuleeConducteur(reservation);

        notificationService
                .creerNotificationReservationAnnuleeConducteur(reservation);

        reservationRepository.save(reservation);
    }

    /**
     * Récupère une réservation par son identifiant.
     *
     * @param idReservation identifiant de la réservation
     * @return réservation si elle existe
     */
    public Optional<Reservation> obtenirReservationParId(Long idReservation) {
        return reservationRepository.findById(idReservation);
    }

    /**
     * Crée une réservation pour une annonce de covoiturage.
     *
     * @param utilisateurId identifiant de l'utilisateur
     * @param nombrePlaces  nombre de places à réserver
     * @param annonceId     identifiant de l'annonce
     * @return réservation créée
     * @throws ResponseStatusException si l'annonce n'existe pas, si
     *                                 l'utilisateur est introuvable ou si le nombre
     *                                 de places est
     *                                 insuffisant
     */
    @Transactional
    public Reservation reserver(Long utilisateurId, int nombrePlaces,
            Long annonceId) {

        Annonce annonce = annonceRepository.findById(annonceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Annonce non trouvée"));

        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur non trouvé"));

        if (annonce.getNombrePlacesRestantes() < nombrePlaces) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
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