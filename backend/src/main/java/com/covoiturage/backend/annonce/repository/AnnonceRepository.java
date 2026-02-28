package com.covoiturage.backend.annonce.repository;

import com.covoiturage.backend.annonce.model.Annonce;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnonceRepository extends JpaRepository<Annonce, Long> {

    // Combinaison : trajet + date + places disponibles
    List<Annonce> findByLieuDepartAndLieuArriveeAndDateHeureDepartAfterAndNombrePlacesRestantesGreaterThan(
            String lieuDepart,
            String lieuArrivee,
            LocalDateTime date,
            int placesMin);

    // Récupérer les annonces d’un conducteur
    List<Annonce> findByConducteurId(Long conducteurId);

    List<Annonce> findByConducteur_IdAndDateHeureDepartBetween(Long idConducteur, LocalDateTime dateHeureDepartDebut,
            LocalDateTime dateHeureDepartFin);
}