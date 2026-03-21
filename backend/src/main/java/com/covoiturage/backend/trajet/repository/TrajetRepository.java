package com.covoiturage.backend.trajet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.covoiturage.backend.trajet.model.Trajet;

/**
 * Repository pour l'accès aux données des trajets.
 *
 * @see com.covoiturage.backend.trajet.model.Trajet
 */
@Repository
public interface TrajetRepository extends JpaRepository<Trajet, Long> {

    /**
     * Trouve tous les trajets terminés d'un conducteur.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets terminés
     */
    @Query("SELECT t FROM Trajet t "
            + "JOIN FETCH t.reservationAcceptee r "
            + "JOIN FETCH r.annonce a "
            + "JOIN FETCH a.conducteur "
            + "JOIN FETCH r.passager "
            + "WHERE a.conducteur.id = :conducteurId "
            + "AND (t.statutTrajet = 'TERMINE' OR t.statutTrajet = 'ABSENT') "
            + "ORDER BY a.dateHeureDepart DESC")
    List<Trajet>
            findTrajetsTerminesParAnnonceConducteur(
                    @Param("conducteurId") Long conducteurId);

    /**
     * Récupère tous les trajets d'un conducteur, triés par date décroissante.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets du conducteur
     */
    @Query(
            "SELECT t FROM Trajet t "
            + "WHERE "
            + "t.reservationAcceptee.annonce.conducteur.id "
            + "= :conducteurId "
            + "ORDER BY "
            + "t.reservationAcceptee.annonce.dateHeureDepart "
            + "DESC"
    )
    List<Trajet> findTrajetsConducteur(
            @Param("conducteurId") Long conducteurId);

    /**
     * Récupère tous les trajets d'un passager, triés par date décroissante.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des trajets du passager
     */
    @Query(
            "SELECT t FROM Trajet t "
            + "WHERE t.reservationAcceptee.passager.id = :passagerId "
            + "ORDER BY "
            + "t.reservationAcceptee.annonce.dateHeureDepart DESC"
    )
    List<Trajet> findTrajetsPassager(
            @Param("passagerId") Long passagerId);

    /**
     * Récupère tous les trajets d'une annonce spécifique.
     *
     * @param annonceId l'identifiant de l'annonce
     * @return la liste des trajets pour cette annonce
     */
    @Query("SELECT t FROM Trajet t "
            + "WHERE t.reservationAcceptee.annonce.id = :annonceId")
    List<Trajet> findTrajetsByAnnonce(@Param("annonceId") Long annonceId);

    /**
     * Récupère tous les trajets en cours d'un conducteur.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets en cours
     */
    @Query(
            "SELECT t FROM Trajet t "
            + "WHERE "
            + "t.reservationAcceptee.annonce.conducteur.id "
            + "= :conducteurId "
            + "AND t.statutTrajet = 'EN_COURS' "
            + "ORDER BY "
            + "t.reservationAcceptee.annonce.dateHeureDepart "
            + "DESC"
    )
    List<Trajet> findTrajetsEnCoursConducteur(
            @Param("conducteurId") Long conducteurId);

    /**
     * Récupère tous les trajets en cours d'un passager.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des trajets en cours
     */
    @Query(
            "SELECT t FROM Trajet t "
            + "WHERE t.reservationAcceptee.passager.id = :passagerId "
            + "AND t.statutTrajet = 'EN_COURS' "
            + "ORDER BY "
            + "t.reservationAcceptee.annonce.dateHeureDepart DESC"
    )
    List<Trajet> findTrajetsEnCoursPassager(
            @Param("passagerId") Long passagerId);

    /**
     * Récupère tous les trajets terminés ou absents d'un conducteur.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets terminés ou absents
     */
    @Query("SELECT t FROM Trajet t "
            + "JOIN FETCH t.reservationAcceptee r "
            + "JOIN FETCH r.annonce a "
            + "JOIN FETCH a.conducteur "
            + "JOIN FETCH r.passager "
            + "WHERE a.conducteur.id = :conducteurId "
            + "AND (t.statutTrajet = 'TERMINE' OR t.statutTrajet = 'ABSENT') "
            + "ORDER BY a.dateHeureDepart DESC")
    List<Trajet> findTrajetsTerminesConducteur(
            @Param("conducteurId") Long conducteurId);

    /**
     * Récupère tous les trajets terminés ou absents d'un passager.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des trajets terminés ou absents
     */
    @Query("SELECT t FROM Trajet t "
            + "JOIN FETCH t.reservationAcceptee r "
            + "JOIN FETCH r.annonce a "
            + "JOIN FETCH a.conducteur "
            + "JOIN FETCH r.passager "
            + "WHERE r.passager.id = :passagerId "
            + "AND (t.statutTrajet = 'TERMINE' OR t.statutTrajet = 'ABSENT') "
            + "ORDER BY a.dateHeureDepart DESC")
    List<Trajet> findTrajetsTerminesPassager(
            @Param("passagerId") Long passagerId);

    /**
     * Récupère le trajet associé à une réservation spécifique.
     *
     * @param reservationId l'identifiant de la réservation
     * @return le trajet trouvé, ou null
     */
    @Query(
            "SELECT t FROM Trajet t "
            + "WHERE t.reservationAcceptee.idReservation "
            + "= :reservationId"
    )
    Trajet findTrajetByReservation(
            @Param("reservationId") Long reservationId);
}
