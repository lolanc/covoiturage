package com.covoiturage.backend.annonce.repository;

import com.covoiturage.backend.annonce.model.Annonce;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnonceRepository extends JpaRepository<Annonce, Long> {
    List<Annonce> findByConducteur_IdAndDateHeureDepartBetween(Long idConducteur, LocalDateTime dateHeureDepartDebut,
            LocalDateTime dateHeureDepartFin);
}