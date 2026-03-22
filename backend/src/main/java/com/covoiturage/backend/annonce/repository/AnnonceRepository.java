package com.covoiturage.backend.annonce.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.covoiturage.backend.annonce.model.Annonce;

@Repository
public interface AnnonceRepository extends JpaRepository<Annonce, Long> {

    /**
     * Recherche flexible des annonces par lieu de départ, lieu d'arrivée
     * et plage de dates. La comparaison est insensible à la casse et
     * utilise une correspondance partielle sur les lieux (LIKE %valeur%).
     * Seules les annonces avec au moins une place restante sont retournées.
     *
     * @param depart  fragment du lieu de départ (peut être null)
     * @param arrivee fragment du lieu d'arrivée (peut être null)
     * @param debut   borne inférieure de la plage horaire
     * @param fin     borne supérieure de la plage horaire
     * @return liste des annonces triées par date de départ croissante
     */
    @Query("""
            SELECT a FROM Annonce a
            WHERE (:depart IS NULL
                OR LOWER(a.lieuDepart)
                    LIKE LOWER(CONCAT('%', :depart, '%')))
            AND (:arrivee IS NULL
                OR LOWER(a.lieuArrivee)
                    LIKE LOWER(CONCAT('%', :arrivee, '%')))
            AND a.dateHeureDepart BETWEEN :debut AND :fin
            AND a.nombrePlacesRestantes > 0
            ORDER BY a.dateHeureDepart ASC
            """)
    List<Annonce> rechercherFlexible(
            @Param("depart") String depart,
            @Param("arrivee") String arrivee,
            @Param("debut") LocalDateTime debut,
            @Param("fin") LocalDateTime fin
    );

    /**
     * Récupère toutes les annonces associées à un conducteur donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des annonces du conducteur
     */
    List<Annonce> findByConducteurId(Long conducteurId);

    /**
     * Récupère les annonces d'un conducteur comprises dans une plage
     * de dates de départ.
     *
     * @param idConducteur         identifiant du conducteur
     * @param dateHeureDepartDebut borne basse incluse de la plage
     * @param dateHeureDepartFin   borne haute incluse de la plage
     * @return liste des annonces dans la plage spécifiée
     */
    List<Annonce> findByConducteurIdAndDateHeureDepartBetween(
            Long idConducteur,
            LocalDateTime dateHeureDepartDebut,
            LocalDateTime dateHeureDepartFin
    );
}