package com.covoiturage.backend.utilisateur.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.covoiturage.backend.utilisateur.model.Utilisateur;


public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Utilisateur findByPrenomAndNom(String prenom, String nom);
}