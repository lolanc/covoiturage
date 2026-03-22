package com.covoiturage.backend.utilisateur.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.covoiturage.backend.utilisateur.model.Utilisateur;

public interface UtilisateurRepository
    extends JpaRepository<Utilisateur, Long> {

    Utilisateur findByEmail(String email);

    Utilisateur findByNomUtilisateur(String nomUtilisateur);
}