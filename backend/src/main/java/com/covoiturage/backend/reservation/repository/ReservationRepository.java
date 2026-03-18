package com.covoiturage.backend.reservation.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.covoiturage.backend.reservation.model.Reservation;

/**
 * Repository responsable de l'accès aux données des réservations.
 *
 * Étend JpaRepository afin de fournir les opérations CRUD de base ainsi que des
 * requêtes personnalisées liées aux conducteurs et passagers.
 */
@Repository
public interface ReservationRepository
    extends JpaRepository<Reservation, Long> {

    /**
     * Récupère les réservations ayant le statut "EN ATTENTE" pour un conducteur
     * donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des réservations en attente
     */
    @Query("""
            SELECT r FROM Reservation r WHERE
            r.annonce.conducteur.id = :conducteurId
            AND r.statut = 'EN ATTENTE' ORDER BY
            r.dateHeureReservation DESC
        """)
    List<Reservation> findReservationsEnAttenteParConducteur(
        @Param("conducteurId")
        Long conducteurId);

    /**
     * Récupère les réservations ayant le statut "ACCEPTEE" pour un conducteur
     * donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des réservations acceptées
     */
    @Query("""
            SELECT r FROM Reservation r WHERE
            r.annonce.conducteur.id = :conducteurId
            AND r.statut = 'ACCEPTEE' ORDER BY
            r.annonce.dateHeureDepart ASC
        """)
    List<Reservation> findReservationsAccepteesParConducteur(
        @Param("conducteurId")
        Long conducteurId);

    /**
     * Compte le nombre de réservations en attente pour un conducteur donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return nombre de réservations ayant le statut "EN ATTENTE"
     */
    @Query("""
            SELECT COUNT(r) FROM Reservation r WHERE
            r.annonce.conducteur.id = :conducteurId
            AND r.statut = 'EN ATTENTE'
        """)
    long countReservationsEnAttenteParConducteur(
        @Param("conducteurId")
        Long conducteurId);

    /**
     * Récupère les réservations acceptées pour une annonce donnée.
     *
     * @param annonceId identifiant de l'annonce
     * @return liste des réservations acceptées
     */
    @Query("""
            SELECT r FROM Reservation r
            WHERE r.annonce.id = :annonceId
            AND r.statut = 'ACCEPTEE'
        """)
    List<Reservation> findReservationsAccepteesParAnnonce(
        @Param("annonceId") Long annonceId);

    /**
     * Récupère les réservations acceptées d'une annonce, des plus récentes aux
     * plus anciennes.
     *
     * @param annonceId identifiant de l'annonce
     * @return liste des réservations acceptées triées par décision décroissante
     */
    @Query("""
            SELECT r FROM Reservation r WHERE
            r.annonce.id = :annonceId
            AND r.statut = 'ACCEPTEE' ORDER BY
            r.dateHeureDecision DESC
        """)
    List<Reservation> findReservationsAccepteesParAnnoncePourReduction(
        @Param("annonceId")
        Long annonceId);

    // ========== REQUÊTES POUR LE PASSAGER ==========

    /**
     * Récupère les réservations ayant le statut "EN ATTENTE" faites par un
     * passager donné.
     *
     * @param passagerId identifiant du passager
     * @return liste des réservations en attente du passager
     */
    @Query("""
            SELECT r FROM Reservation r WHERE r.passager.id = :passagerId
            AND r.statut = 'EN ATTENTE' ORDER BY
            r.dateHeureReservation DESC
        """)
    List<Reservation> findReservationsEnAttenteParPassager(
        @Param("passagerId")
        Long passagerId);

    /**
     * Récupère les réservations ayant le statut "ACCEPTEE" faites par un
     * passager donné.
     *
     * @param passagerId identifiant du passager
     * @return liste des réservations acceptées du passager
     */
    @Query("""
            SELECT r FROM Reservation r WHERE r.passager.id = :passagerId
            AND r.statut = 'ACCEPTEE' ORDER BY
            r.annonce.dateHeureDepart ASC
        """)
    List<Reservation> findReservationsAccepteesParPassager(
        @Param("passagerId")
        Long passagerId);

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.annonce.id = :annonceId
        """)
    List<Reservation> findByAnnonceId(
        @Param("annonceId")
        Long annonceId);

    @Modifying
    @Transactional
    @Query("""
            DELETE FROM Reservation r
            WHERE r.annonce.id = :annonceId
        """)
    void deleteByAnnonceId(
        @Param("annonceId")
        Long annonceId);
}
