package com.covoiturage.backend.annonce.model;

import java.time.LocalDateTime;

import com.covoiturage.backend.utilisateur.model.Utilisateur;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "annonce")
public class Annonce {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_conducteur", nullable = false)
    private Utilisateur conducteur;

    @Column(nullable = false)
    private String lieuDepart;

    @Column(nullable = false)
    private String lieuArrivee;

    @Column(nullable = false)
    private LocalDateTime dateHeureDepart;

    @Column(nullable = false)
    private int nombrePlacesTotal;

    @Column(nullable = false)
    private int nombrePlacesRestantes;

    @Column(nullable = false)
    private double prixParPlace;

    @Column(nullable = false)
    private LocalDateTime dateHeureCreation;

    @Column(columnDefinition = "TEXT")
    private String description;

    public Long getId() {
        return id;
    }

    public Utilisateur getConducteur() {
        return conducteur;
    }

    public void setConducteur(Utilisateur conducteur) {
        this.conducteur = conducteur;
    }

    public String getLieuDepart() {
        return lieuDepart;
    }

    public void setLieuDepart(String lieuDepart) {
        this.lieuDepart = lieuDepart;
    }

    public String getLieuArrivee() {
        return lieuArrivee;
    }

    public void setLieuArrivee(String lieuArrivee) {
        this.lieuArrivee = lieuArrivee;
    }

    public LocalDateTime getDateHeureDepart() {
        return dateHeureDepart;
    }

    public void setDateHeureDepart(LocalDateTime dateHeureDepart) {
        this.dateHeureDepart = dateHeureDepart;
    }

    public int getNombrePlacesTotal() {
        return nombrePlacesTotal;
    }

    public void setNombrePlacesTotal(int nombrePlacesTotal) {
        this.nombrePlacesTotal = nombrePlacesTotal;
    }

    public int getNombrePlacesRestantes() {
        return nombrePlacesRestantes;
    }

    public void setId(Long newId){
        this.id = newId;
    }

    public void setNombrePlacesRestantes(int nombrePlacesRestantes) {
        this.nombrePlacesRestantes = nombrePlacesRestantes;
    }

    public double getPrixParPlace() {
        return prixParPlace;
    }

    public void setPrixParPlace(double prixParPlace) {
        this.prixParPlace = prixParPlace;
    }

    public LocalDateTime getDateHeureCreation() {
        return dateHeureCreation;
    }

    public void setDateHeureCreation(LocalDateTime dateHeureCreation) {
        this.dateHeureCreation = dateHeureCreation;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

}
