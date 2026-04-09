package com.covoiturage.backend.notification.model;

import java.time.LocalDateTime;

import com.covoiturage.backend.config.ConvertisseurDateHeureLocaleEnTexte;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Représente une notification interne envoyée à un utilisateur.
 *
 * Une notification contient un titre, un message, un type, une date de création
 * et un indicateur permettant de savoir si elle a été lue.
 */
@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    private String message;

    private String type;

    @Convert(converter = ConvertisseurDateHeureLocaleEnTexte.class)
    private LocalDateTime dateHeureCreation;

    private boolean lue;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    /**
     * Retourne l'identifiant de la notification.
     *
     * @return identifiant de la notification
     */
    public Long getId() {
        return id;
    }

    /**
     * Définit l'identifiant de la notification.
     *
     * @param id identifiant de la notification
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retourne le titre de la notification.
     *
     * @return titre de la notification
     */
    public String getTitre() {
        return titre;
    }

    /**
     * Définit le titre de la notification.
     *
     * @param titre titre de la notification
     */
    public void setTitre(String titre) {
        this.titre = titre;
    }

    /**
     * Retourne le message de la notification.
     *
     * @return message de la notification
     */
    public String getMessage() {
        return message;
    }

    /**
     * Définit le message de la notification.
     *
     * @param message message de la notification
     */
    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Retourne le type de la notification.
     *
     * @return type de la notification
     */
    public String getType() {
        return type;
    }

    /**
     * Définit le type de la notification.
     *
     * @param type type de la notification
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Retourne la date de création de la notification.
     *
     * @return date de création
     */
    public LocalDateTime getDateHeureCreation() {
        return dateHeureCreation;
    }

    /**
     * Définit la date de création de la notification.
     *
     * @param dateHeureCreation date de création
     */
    public void setDateHeureCreation(LocalDateTime dateHeureCreation) {
        this.dateHeureCreation = dateHeureCreation;
    }

    /**
     * Indique si la notification a été lue.
     *
     * @return true si la notification est lue, sinon false
     */
    public boolean isLue() {
        return lue;
    }

    /**
     * Définit l'état de lecture de la notification.
     *
     * @param lue état de lecture
     */
    public void setLue(boolean lue) {
        this.lue = lue;
    }

    /**
     * Retourne l'utilisateur destinataire de la notification.
     *
     * @return utilisateur destinataire
     */
    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    /**
     * Définit l'utilisateur destinataire de la notification.
     *
     * @param utilisateur utilisateur destinataire
     */
    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }
}