package com.covoiturage.backend.annonce.model;

import java.time.LocalDateTime;

import com.covoiturage.backend.config.ConvertisseurDateHeureLocaleEnTexte;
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
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Entité JPA représentant une annonce de covoiturage.
 * 
 * Une annonce est publiée par un conducteur qui propose un trajet avec un
 * certain nombre de places disponibles. Les passagers peuvent réserver des
 * places dans cette annonce. Le nombre de places restantes diminue à chaque
 * réservation acceptée.
 * 
 * @see com.covoiturage.backend.utilisateur.model.Utilisateur
 * @see com.covoiturage.backend.reservation.model.Reservation
 */
@Entity
@Table(name = "annonce")
public class Annonce {

    /**
     * Identifiant unique de l'annonce. Généré automatiquement par la base de
     * données.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Conducteur ayant publié cette annonce. Relation Many-to-One : un
     * utilisateur peut avoir plusieurs annonces.
     */
    @ManyToOne
    @JoinColumn(name = "id_conducteur", nullable = false)
    private Utilisateur conducteur;

    /**
     * Lieu de départ du trajet. Ce champ est obligatoire et ne peut pas être
     * vide.
     */
    @Column(nullable = false)
    @NotBlank(message = "Erreur: Le lieu de départ est obligatoire.")
    private String lieuDepart;

    /**
     * Lieu d'arrivée du trajet. Ce champ est obligatoire et ne peut pas être
     * vide.
     */
    @Column(nullable = false)
    @NotBlank(message = "Erreur: Le lieu d'arrivée est obligatoire.")
    private String lieuArrivee;

    /**
     * Date et heure de départ du trajet. Convertie automatiquement au format
     * SQLite via le convertisseur personnalisé.
     */
    @Column(nullable = false)
    @Convert(converter = ConvertisseurDateHeureLocaleEnTexte.class)
    @NotNull(message = "Erreur: La date et l'heure "
        + "de départ sont obligatoires.")
    private LocalDateTime dateHeureDepart;

    /**
     * Nombre total de places disponibles dans le véhicule. Doit être au minimum
     * de 1 place.
     */
    @Column(nullable = false)
    @Min(value = 1, message = "Erreur: Le nombre de places "
        + "doit être au moins égal à 1.")
    private int nombrePlacesTotal;

    /**
     * Nombre de places encore disponibles pour réservation. Ce compteur diminue
     * à chaque réservation acceptée et augmente lors d'annulations.
     */
    @Column(nullable = false)
    private int nombrePlacesRestantes;

    /**
     * Prix demandé par le conducteur pour une place. Doit être supérieur ou
     * égal à 0.
     */
    @Column(nullable = false)
    @DecimalMin(value = "0", message = "Erreur: Le prix par place "
        + "doit être strictement positif.")
    private double prixParPlace;

    /**
     * Date et heure de création de l'annonce. Automatiquement définie lors de
     * la publication de l'annonce.
     */
    @Column(nullable = false)
    @Convert(converter = ConvertisseurDateHeureLocaleEnTexte.class)
    private LocalDateTime dateHeureCreation;

    /**
     * Description optionnelle du trajet. Peut contenir des informations
     * supplémentaires comme les arrêts prévus, les préférences du conducteur,
     * etc.
     */
    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Constructeur par défaut requis par JPA. Ne doit pas être utilisé
     * directement dans le code métier.
     */
    public Annonce() {
        // Constructeur par défaut requis par JPA
    }

    /**
     * Construit une nouvelle annonce avec les informations du trajet.
     * 
     * @param lieuDepart        le lieu de départ du trajet
     * @param lieuArrivee       le lieu d'arrivée du trajet
     * @param dateHeureDepart   la date et l'heure de départ
     * @param nombrePlacesTotal le nombre total de places disponibles
     * @param prixParPlace      le prix demandé par place
     * @param description       description optionnelle du trajet
     */
    public Annonce(String lieuDepart, String lieuArrivee,
        LocalDateTime dateHeureDepart, int nombrePlacesTotal,
        double prixParPlace, String description) {
        this.lieuDepart = lieuDepart;
        this.lieuArrivee = lieuArrivee;
        this.dateHeureDepart = dateHeureDepart;
        this.nombrePlacesTotal = nombrePlacesTotal;
        this.prixParPlace = prixParPlace;
        this.description = description;
    }

    /**
     * Retourne l'identifiant unique de l'annonce.
     * 
     * @return l'identifiant de l'annonce, ou null si l'entité n'a pas encore
     *         été persistée
     */
    public Long getId() {
        return id;
    }

    /**
     * Retourne le conducteur ayant publié cette annonce.
     * 
     * @return l'utilisateur conducteur
     */
    public Utilisateur getConducteur() {
        return conducteur;
    }

    /**
     * Modifie le conducteur de cette annonce.
     * 
     * @param conducteur le nouveau conducteur
     */
    public void setConducteur(Utilisateur conducteur) {
        this.conducteur = conducteur;
    }

    /**
     * Retourne le lieu de départ du trajet.
     * 
     * @return le lieu de départ
     */
    public String getLieuDepart() {
        return lieuDepart;
    }

    /**
     * Modifie le lieu de départ du trajet.
     * 
     * @param lieuDepart le nouveau lieu de départ
     */
    public void setLieuDepart(String lieuDepart) {
        this.lieuDepart = lieuDepart;
    }

    /**
     * Retourne le lieu d'arrivée du trajet.
     * 
     * @return le lieu d'arrivée
     */
    public String getLieuArrivee() {
        return lieuArrivee;
    }

    /**
     * Modifie le lieu d'arrivée du trajet.
     * 
     * @param lieuArrivee le nouveau lieu d'arrivée
     */
    public void setLieuArrivee(String lieuArrivee) {
        this.lieuArrivee = lieuArrivee;
    }

    /**
     * Retourne la date et l'heure de départ du trajet.
     * 
     * @return la date et l'heure de départ
     */
    public LocalDateTime getDateHeureDepart() {
        return dateHeureDepart;
    }

    /**
     * Modifie la date et l'heure de départ du trajet.
     * 
     * @param dateHeureDepart la nouvelle date et heure de départ
     */
    public void setDateHeureDepart(LocalDateTime dateHeureDepart) {
        this.dateHeureDepart = dateHeureDepart;
    }

    /**
     * Retourne le nombre total de places dans le véhicule.
     * 
     * @return le nombre total de places
     */
    public int getNombrePlacesTotal() {
        return nombrePlacesTotal;
    }

    /**
     * Modifie le nombre total de places.
     * 
     * @param nombrePlacesTotal le nouveau nombre total de places
     */
    public void setNombrePlacesTotal(int nombrePlacesTotal) {
        this.nombrePlacesTotal = nombrePlacesTotal;
    }

    /**
     * Retourne le nombre de places encore disponibles pour réservation.
     * 
     * @return le nombre de places restantes
     */
    public int getNombrePlacesRestantes() {
        return nombrePlacesRestantes;
    }

    /**
     * Modifie l'identifiant de l'annonce. Cette méthode est principalement
     * utilisée dans les tests.
     * 
     * @param newId le nouvel identifiant
     */
    public void setId(Long newId) {
        this.id = newId;
    }

    /**
     * Modifie le nombre de places restantes. Ce nombre diminue lors de
     * l'acceptation de réservations et augmente lors d'annulations.
     * 
     * @param nombrePlacesRestantes le nouveau nombre de places restantes
     */
    public void setNombrePlacesRestantes(int nombrePlacesRestantes) {
        this.nombrePlacesRestantes = nombrePlacesRestantes;
    }

    /**
     * Retourne le prix par place.
     * 
     * @return le prix par place
     */
    public double getPrixParPlace() {
        return prixParPlace;
    }

    /**
     * Modifie le prix par place.
     * 
     * @param prixParPlace le nouveau prix par place
     */
    public void setPrixParPlace(double prixParPlace) {
        this.prixParPlace = prixParPlace;
    }

    /**
     * Retourne la date et l'heure de création de l'annonce.
     * 
     * @return la date et l'heure de création
     */
    public LocalDateTime getDateHeureCreation() {
        return dateHeureCreation;
    }

    /**
     * Modifie la date et l'heure de création de l'annonce.
     * 
     * @param dateHeureCreation la nouvelle date et heure de création
     */
    public void setDateHeureCreation(LocalDateTime dateHeureCreation) {
        this.dateHeureCreation = dateHeureCreation;
    }

    /**
     * Retourne la description optionnelle du trajet.
     * 
     * @return la description, ou null si aucune description n'a été fournie
     */
    public String getDescription() {
        return description;
    }

    /**
     * Modifie la description du trajet.
     * 
     * @param description la nouvelle description
     */
    public void setDescription(String description) {
        this.description = description;
    }
}