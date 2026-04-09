package com.covoiturage.backend.messagerie.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.covoiturage.backend.messagerie.model.Messagerie;

@Repository
public interface MessagerieRepository extends JpaRepository<Messagerie, Long> {

    /**
     * Vérifie si une messagerie existe déjà pour une réservation.
     *
     * @param reservationId identifiant de la réservation
     * @return true si une messagerie existe, false sinon
     */
    boolean existsByReservationId(Long reservationId);

    /**
     * Recherche la messagerie liée à une réservation.
     *
     * @param reservationId identifiant de la réservation
     * @return messagerie trouvée, si elle existe
     */
    Optional<Messagerie> findByReservationId(Long reservationId);
}