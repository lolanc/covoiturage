package com.covoiturage.backend.trajet.model;

import com.covoiturage.backend.reservation.model.Reservation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "trajet")
public class Trajet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_reservation_acceptee", nullable = false)
    private Reservation reservationAcceptee;

    @Column(nullable = false)
    private String statutTrajet;

    @Column(nullable = true)
    private Integer evaluationNoteConducteur;

    @Column(nullable = true)
    private String evaluationCommentaireConducteur;

    @Column(nullable = true)
    private Integer evaluationNotePassager;

    @Column(nullable = true)
    private String evaluationCommentairePassager;

    public Trajet() {
    }

    public Long getId() {
        return id;
    }

    public Reservation getReservationAcceptee() {
        return reservationAcceptee;
    }

    public String getStatutTrajet() {
        return statutTrajet;
    }

    public Integer getEvaluationNoteConducteur() {
        return evaluationNoteConducteur;
    }

    public String getEvaluationCommentaireConducteur() {
        return evaluationCommentaireConducteur;
    }

    public Integer getEvaluationNotePassager() {
        return evaluationNotePassager;
    }

    public String getEvaluationCommentairePassager() {
        return evaluationCommentairePassager;
    }

    public void setStatutTrajet(String statutTrajet) {
        this.statutTrajet = statutTrajet;
    }

    public void setEvaluationNoteConducteur(Integer evaluationNoteConducteur) {
        this.evaluationNoteConducteur = evaluationNoteConducteur;
    }

    public void setEvaluationCommentaireConducteur(
        String evaluationCommentaireConducteur) {
        this.evaluationCommentaireConducteur = evaluationCommentaireConducteur;
    }

    public void setEvaluationNotePassager(Integer evaluationNotePassager) {
        this.evaluationNotePassager = evaluationNotePassager;
    }

    public void setEvaluationCommentairePassager(
        String evaluationCommentairePassager) {
        this.evaluationCommentairePassager = evaluationCommentairePassager;
    }

}
