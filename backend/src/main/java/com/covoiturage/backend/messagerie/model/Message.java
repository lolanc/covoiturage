package com.covoiturage.backend.messagerie.model;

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

/**
 * Représente un message envoyé dans une messagerie liée à un trajet.
 */
@Entity
@Table(name = "messages")
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "messagerie_id", nullable = false)
    private Messagerie messagerie;

    @ManyToOne
    @JoinColumn(name = "expediteur_id", nullable = false)
    private Utilisateur expediteur;

    @Column(nullable = false, length = 1000)
    private String contenu;

    @Column(name = "date_heure_envoi", nullable = false)
    private LocalDateTime dateHeureEnvoi;

    @Column(nullable = false)
    private boolean lu;

    /**
     * Constructeur par défaut requis par JPA.
     */
    public Message() {
        // Constructeur par défaut requis par JPA
    }

    /**
     * Retourne l'identifiant du message.
     *
     * @return identifiant du message
     */
    public Long getId() {
        return id;
    }

    /**
     * Définit l'identifiant du message.
     *
     * @param id identifiant du message
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retourne la messagerie liée à ce message.
     *
     * @return messagerie liée
     */
    public Messagerie getMessagerie() {
        return messagerie;
    }

    /**
     * Définit la messagerie liée à ce message.
     *
     * @param messagerie messagerie liée
     */
    public void setMessagerie(Messagerie messagerie) {
        this.messagerie = messagerie;
    }

    /**
     * Retourne l'expéditeur du message.
     *
     * @return expéditeur du message
     */
    public Utilisateur getExpediteur() {
        return expediteur;
    }

    /**
     * Définit l'expéditeur du message.
     *
     * @param expediteur expéditeur du message
     */
    public void setExpediteur(Utilisateur expediteur) {
        this.expediteur = expediteur;
    }

    /**
     * Retourne le contenu du message.
     *
     * @return contenu du message
     */
    public String getContenu() {
        return contenu;
    }

    /**
     * Définit le contenu du message.
     *
     * @param contenu contenu du message
     */
    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    /**
     * Retourne la date et l'heure d'envoi.
     *
     * @return date et heure d'envoi
     */
    public LocalDateTime getDateHeureEnvoi() {
        return dateHeureEnvoi;
    }

    /**
     * Définit la date et l'heure d'envoi.
     *
     * @param dateHeureEnvoi date et heure d'envoi
     */
    public void setDateHeureEnvoi(LocalDateTime dateHeureEnvoi) {
        this.dateHeureEnvoi = dateHeureEnvoi;
    }

    /**
     * Indique si le message a été lu.
     *
     * @return true si le message a été lu, false sinon
     */
    public boolean isLu() {
        return lu;
    }

    /**
     * Définit l'état de lecture du message.
     *
     * @param lu état de lecture
     */
    public void setLu(boolean lu) {
        this.lu = lu;
    }
}