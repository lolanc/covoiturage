package com.covoiturage.backend.authentification.repository;

import org.springframework.stereotype.Repository;
import com.covoiturage.backend.authentification.model.Reinitialisation;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface ReinitialisationRepository
    extends JpaRepository<Reinitialisation, Long> {

    Optional<Reinitialisation> findByToken(String token);
}
