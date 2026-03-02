package com.covoiturage.backend.annonce.model;

import java.time.LocalDateTime;

import com.covoiturage.backend.utilisateur.model.Utilisateur;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;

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
    @NotBlank(message = "Erreur: Le lieu de départ est obligatoire.")
    private String lieuDepart;

    @Column(nullable = false)
    @NotBlank(message = "Erreur: Le lieu d'arrivée est obligatoire.")
    private String lieuArrivee;

    @Column(nullable = false)
    @Convert(converter = ConvertisseurDateHeureLocaleEnTexte.class)
    @NotNull(message = "Erreur: La date et l'heure de départ sont obligatoires.")
    @Future(message = "Erreur: La date et l'heure de départ doivent être postérieure à maintenant.")
    private LocalDateTime dateHeureDepart;

    @Column(nullable = false)
    @Min(value = 1, message = "Erreur: Le nombre de places doit être au moins égal à 1.")
    private int nombrePlacesTotal;

    @Column(nullable = false)
    private int nombrePlacesRestantes;

    @Column(nullable = false)
    @DecimalMin(value = "0", message = "Erreur: Le prix par place doit être strictement positif.")
    private double prixParPlace;

    @Column(nullable = false)
    @Convert(converter = ConvertisseurDateHeureLocaleEnTexte.class)
    private LocalDateTime dateHeureCreation;

    @Column(columnDefinition = "TEXT")
    private String description;

    public Annonce() {
        // Constructeur par défaut requis par JPA
    }

    public Annonce(String lieuDepart, String lieuArrivee, LocalDateTime dateHeureDepart, int nombrePlacesTotal,
            double prixParPlace, String description) {
        this.lieuDepart = lieuDepart;
        this.lieuArrivee = lieuArrivee;
        this.dateHeureDepart = dateHeureDepart;
        this.nombrePlacesTotal = nombrePlacesTotal;
        this.prixParPlace = prixParPlace;
        this.description = description;
    }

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

    public void setId(Long newId) {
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
