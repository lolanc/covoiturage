package com.covoiturage.backend.authentification.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RequeteInscription {
    @NotBlank(message = "Erreur : Le prénom est obligatoire")
    private String prenom;

    @NotBlank(message = "Erreur : Le nom est obligatoire")
    private String nom;

    @NotBlank(message = "Erreur : L'adresse courriel est obligatoire")
    @Email(message = "Erreur : Format d'adresse courriel invalide")
    private String courriel;

    @NotBlank(message = "Erreur : Le mot de passe est obligatoire")
    @Size(min = 8, message = "Erreur : Le mot de passe doit contenir"
        + " au moins 8 caractères")
    private String motDePasse;

    @NotBlank(message = "Erreur : Le nom d'utilisateur est obligatoire")
    @Size(min = 2, max = 10, message = "Erreur : Le nom"
        + " d'utilisateur doit comporter entre 2 et 10 caractères.")
    private String nomUtilisateur;

    public RequeteInscription(String prenom, String nom, String courriel,
        String motDePasse, String nomUtilisateur) {
        this.prenom = prenom;
        this.nom = nom;
        this.courriel = courriel;
        this.motDePasse = motDePasse;
        this.nomUtilisateur = nomUtilisateur;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNom() {
        return nom;
    }

    public String getCourriel() {
        return courriel;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }
}
