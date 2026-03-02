package com.covoiturage.backend.annonce.repository;

import com.covoiturage.backend.annonce.model.Annonce;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnonceRepository extends JpaRepository<Annonce, Long> {

        /**
         * Recherche les annonces par lieu de départ, lieu d'arrivée, date minimale de
         * départ et nombre minimum de places restantes.
         *
         * @param lieuDepart  lieu de départ du trajet
         * @param lieuArrivee lieu d'arrivée du trajet
         * @param date        date avec heure de départ minimale
         * @param placesMin   nombre minimum de places restantes
         * @return liste des annonces correspondant aux critères
         */
        List<Annonce> findByLieuDepartAndLieuArriveeAndDateHeureDepartAfterAndNombrePlacesRestantesGreaterThan(
                        String lieuDepart,
                        String lieuArrivee,
                        LocalDateTime date,
                        int placesMin);

        /**
         * Récupère toutes les annonces associées à un conducteur donné.
         *
         * @param conducteurId identifiant du conducteur
         * @return liste des annonces du conducteur
         */
        List<Annonce> findByConducteurId(Long conducteurId);

        /**
         * Récupère les annonces d'un conducteur comprises dans une plage de dates de
         * départ.
         *
         * @param idConducteur         identifiant du conducteur
         * @param dateHeureDepartDebut borne basse incluse de la plage
         * @param dateHeureDepartFin   borne haute incluse de la plage
         * @return liste des annonces dans la plage spécifiée
         */
        List<Annonce> findByConducteur_IdAndDateHeureDepartBetween(Long idConducteur,
                        LocalDateTime dateHeureDepartDebut,
                        LocalDateTime dateHeureDepartFin);
}