package com.covoiturage.backend.authentification.model;


public class ReponseUtilisateur {
    private Long id;
    private String prenom;
    private String nom;
    private String courriel;
    private String nomUtilisateur; 

    public ReponseUtilisateur(Long id, String prenom, String nom, String courriel, String nomUtilisateur) {
        this.id = id;
        this.prenom = prenom;
        this.nom = nom;
        this.courriel = courriel;
        this.nomUtilisateur = nomUtilisateur;
    }

    public Long getId() { 
        return id; 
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
    public String getNomUtilisateur() {
        return nomUtilisateur; 
    }
} 

