package com.covoiturage.backend.reservation.model;

import java.time.LocalDateTime;
import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "reservation")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReservation;

    @ManyToOne
    @JoinColumn(name = "id_annonce", nullable = false)
    private Annonce annonce;

    @ManyToOne
    @JoinColumn(name = "id_passager", nullable = false)
    private Utilisateur passager;

    @Column(name = "statut", nullable = false)
    private String statut = "EN ATTENTE";

    @Column(name = "nombre_places", nullable = false)
    private int nombrePlaces;

    @Column(name ="date_heure_reservation",columnDefinition = "TEXT", nullable = false)
    private LocalDateTime dateHeureReservation;

    @Column(name ="date_heure_decision")
    private LocalDateTime dateHeureDecision;

    @PrePersist
    protected void onCreate() {
        if (dateHeureReservation == null) {
            dateHeureReservation = LocalDateTime.now();
        }
    }

    public Long getIdReservation() {
        return idReservation;
    }

    public Annonce getAnnonce() {
        return annonce;
    }

    public void setAnnonce(Annonce annonce) {
        this.annonce = annonce;
    }

    public Utilisateur getPassager() {
        return passager;
    }

    public void setPassager(Utilisateur passager) {
        this.passager = passager;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getNombrePlaces() {
        return nombrePlaces;
    }

    public void setNombrePlaces(int nombrePlaces) {
        this.nombrePlaces = nombrePlaces;
    }

    public LocalDateTime getDateHeureReservation() {
        return dateHeureReservation;
    }

    public void setDateHeureReservation(LocalDateTime dateHeureReservation) {
        this.dateHeureReservation = dateHeureReservation;
    }

    public LocalDateTime getDateHeureDecision() {
        return dateHeureDecision;
    }

    public void setDateHeureDecision(LocalDateTime dateHeureDecision) {
        this.dateHeureDecision = dateHeureDecision;
    }

}
