package com.covoiturage.backend.reservation.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;

/**
 * Service métier responsable de la gestion des réservations.
 *
 * Cette classe contient la logique applicative liée aux réservations
 * et agit comme intermédiaire entre le contrôleur et le repository.
 *
 * Elle permet :
 * - de récupérer une réservation par son identifiant
 * - de consulter les réservations d’un conducteur
 * - de consulter les réservations d’un passager
 * - de compter les réservations en attente d’un conducteur
 */
@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final AnnonceRepository annonceRepository;

    /**
     * Constructeur du service de réservation.
     *
     * @param reservationRepository repository permettant l’accès aux données des
     *                              réservations
     */
    public ReservationService(ReservationRepository reservationRepository,
            AnnonceRepository annonceRepository) {
        this.reservationRepository = reservationRepository;
        this.annonceRepository = annonceRepository;
    }

    /**
     * Récupère une réservation à partir de son identifiant.
     *
     * @param idReservation identifiant unique de la réservation
     * @return Optional contenant la réservation si elle existe,
     *         sinon Optional vide
     */
    public Optional<Reservation> obtenirReservationParId(Long idReservation) {
        return reservationRepository.findById(idReservation);
    }

    // ========== POUR LE CONDUCTEUR ==========

    /**
     * Récupère la liste des réservations en attente pour un conducteur donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des réservations en attente
     */
    public List<Reservation> getReservationsEnAttente(Long conducteurId) {
        return reservationRepository.findReservationsEnAttenteParConducteur(conducteurId);
    }

    /**
     * Récupère la liste des réservations acceptées pour un conducteur donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des réservations acceptées
     */
    public List<Reservation> getReservationsAcceptees(Long conducteurId) {
        return reservationRepository.findReservationsAccepteesParConducteur(conducteurId);
    }

    /**
     * Compte le nombre de réservations en attente pour un conducteur.
     *
     * @param conducteurId identifiant du conducteur
     * @return nombre de réservations en attente
     */
    public long countReservationsEnAttente(Long conducteurId) {
        return reservationRepository.countReservationsEnAttenteParConducteur(conducteurId);
    }

    // ========== POUR LE PASSAGER ==========

    /**
     * Récupère la liste des réservations en attente pour un passager donné.
     *
     * @param passagerId identifiant du passager
     * @return liste des réservations en attente
     */
    public List<Reservation> getReservationsEnAttentePassager(Long passagerId) {
        return reservationRepository.findReservationsEnAttenteParPassager(passagerId);
    }

    /**
     * Récupère la liste des réservations acceptées pour un passager donné.
     *
     * @param passagerId identifiant du passager
     * @return liste des réservations acceptées
     */
    public List<Reservation> getReservationsAccepteesPassager(Long passagerId) {
        return reservationRepository.findReservationsAccepteesParPassager(passagerId);
    }

    // ========== ACTIONS SUR LES RÉSERVATIONS ==========

    /**
     * Accepte une réservation pour un conducteur.
     * 
     * Cette méthode vérifie que :
     * - la réservation existe
     * - le conducteur est bien celui de l'annonce
     * - la réservation est en attente
     * - il reste assez de places disponibles
     * 
     * Elle met ensuite à jour le statut de la réservation et décrémente
     * le nombre de places restantes dans l'annonce.
     *
     * @param reservationId identifiant de la réservation à accepter
     * @param conducteurId  identifiant du conducteur qui accepte
     * @return la réservation acceptée
     * @throws RuntimeException si la réservation n'existe pas, si le conducteur
     *                          n'est pas autorisé, si le statut n'est pas EN
     *                          ATTENTE,
     *                          ou s'il n'y a plus assez de places
     */
    @Transactional
    public Reservation accepterReservation(Long reservationId, Long conducteurId) {
        // 1. Récupérer la réservation
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        // 2. Vérifier que c'est bien le conducteur de l'annonce
        if (!reservation.getAnnonce().getConducteur().getId().equals(conducteurId)) {
            throw new RuntimeException("Vous n'êtes pas le conducteur de cette annonce");
        }

        // 3. Vérifier que la réservation est EN ATTENTE
        if (!"EN ATTENTE".equals(reservation.getStatut())) {
            throw new RuntimeException("Cette réservation n'est plus en attente");
        }

        // 4. Vérifier qu'il reste assez de places dans l'annonce
        Annonce annonce = reservation.getAnnonce();
        if (annonce.getNombrePlacesRestantes() < reservation.getNombrePlaces()) {
            throw new RuntimeException("Plus assez de places disponibles");
        }

        // 5. ACCEPTER la réservation
        reservation.setStatut("ACCEPTEE");
        reservation.setDateHeureDecision(LocalDateTime.now());

        // 6. Diminuer le nombre de places restantes dans l'annonce
        annonce.setNombrePlacesRestantes(
                annonce.getNombrePlacesRestantes() - reservation.getNombrePlaces());
        annonceRepository.save(annonce);

        // 7. Sauvegarder et retourner la réservation
        return reservationRepository.save(reservation);
    }

    /**
     * Refuse une réservation pour un conducteur.
     * 
     * Cette méthode vérifie que :
     * - la réservation existe
     * - le conducteur est bien celui de l'annonce
     * - la réservation est en attente
     * 
     * Elle met ensuite à jour le statut de la réservation à REFUSEE.
     *
     * @param reservationId identifiant de la réservation à refuser
     * @param conducteurId  identifiant du conducteur qui refuse
     * @return la réservation refusée
     * @throws RuntimeException si la réservation n'existe pas, si le conducteur
     *                          n'est pas autorisé, ou si le statut n'est pas EN
     *                          ATTENTE
     */
    @Transactional
    public Reservation refuserReservation(Long reservationId, Long conducteurId) {
        // 1. Récupérer la réservation
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));

        // 2. Vérifier que c'est bien le conducteur de l'annonce
        if (!reservation.getAnnonce().getConducteur().getId().equals(conducteurId)) {
            throw new RuntimeException("Vous n'êtes pas le conducteur de cette annonce");
        }

        // 3. Vérifier que la réservation est EN ATTENTE
        if (!"EN ATTENTE".equals(reservation.getStatut())) {
            throw new RuntimeException("Cette réservation n'est plus en attente");
        }

        // 4. REFUSER la réservation
        reservation.setStatut("REFUSEE");
        reservation.setDateHeureDecision(LocalDateTime.now());

        // 5. Sauvegarder et retourner la réservation
        return reservationRepository.save(reservation);
    }

    /**
     * Annule (supprime) une réservation.
     *
     * @param reservationId identifiant de la réservation à annuler
     * @throws RuntimeException si la réservation n'existe pas
     */
    @Transactional
    public void annulerReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Réservation non trouvée"));
        
        // Si la réservation était acceptée, il faut remettre les places disponibles
        if ("ACCEPTEE".equals(reservation.getStatut())) {
            Annonce annonce = reservation.getAnnonce();
            annonce.setNombrePlacesRestantes(
                annonce.getNombrePlacesRestantes() + reservation.getNombrePlaces()
            );
            annonceRepository.save(annonce);
        }
        
        // Supprimer la réservation
        reservationRepository.delete(reservation);
    }
}