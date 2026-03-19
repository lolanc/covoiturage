package com.covoiturage.backend.utilisateur.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.covoiturage.backend.utilisateur.model.Utilisateur;

public interface UtilisateurRepository
    extends JpaRepository<Utilisateur, Long> {

    /**
     * Recherche un utilisateur par prénom et nom.
     *
     * @param prenom prénom de l'utilisateur
     * @param nom    nom de famille de l'utilisateur
     * @return utilisateur correspondant, ou null si aucun résultat
     */
    Utilisateur findByPrenomAndNom(String prenom, String nom);

    Utilisateur findByEmail(String email);

    //Utilisateur findByNomUtilisateur(String nomUtilisateur);
}