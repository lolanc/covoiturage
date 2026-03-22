package com.covoiturage.backend.authentification.model;


public class ReponseUtilisateur {
    private Long id;
    private String prenom;
    private String nom;
    private String courriel;

    public ReponseUtilisateur(Long id, String prenom, String nom, String courriel) {
        this.id = id;
        this.prenom = prenom;
        this.nom = nom;
        this.courriel = courriel;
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
} 

