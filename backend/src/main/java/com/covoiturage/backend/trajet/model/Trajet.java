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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Entité JPA représentant un trajet effectué dans l'application de covoiturage.
 *
 * Un trajet est créé à partir d'une réservation acceptée lorsque le voyage est
 * effectué. Il permet de conserver l'historique des trajets passés et de gérer
 * les évaluations mutuelles entre conducteur et passager.
 *
 * @see com.covoiturage.backend.reservation.model.Reservation
 */
@Entity
@Table(name = "trajet")
public class Trajet {

    /**
     * Identifiant unique du trajet. Généré automatiquement par la base de
     * données.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Réservation acceptée ayant donné lieu à ce trajet. Relation Many-to-One :
     * une réservation génère un seul trajet. Contient toutes les informations
     * sur l'annonce, le conducteur et le passager.
     */
    @ManyToOne(optional = false)
    @JoinColumn(
            name = "id_reservation_acceptee",
            nullable = false
    )
    private Reservation reservationAcceptee;

    /**
     * Statut actuel du trajet. Valeurs possibles : EN_COURS, TERMINE, ANNULE.
     */
    @Column(nullable = false)
    private String statutTrajet;

    /**
     * Note attribuée par le passager au conducteur. Échelle de 1 à 5 étoiles.
     * Null si le passager n'a pas encore évalué le conducteur.
     */
    @Column(nullable = true)
    @Min(value = 1, message = "La note doit être au minimum de 1")
    @Max(value = 5, message = "La note doit être au maximum de 5")
    private Integer evaluationNoteConducteur;

    /**
     * Commentaire laissé par le passager sur le conducteur. Optionnel, peut
     * être null.
     */
    @Column(nullable = true, columnDefinition = "TEXT")
    private String evaluationCommentaireConducteur;

    /**
     * Note attribuée par le conducteur au passager. Échelle de 1 à 5 étoiles.
     * Null si le conducteur n'a pas encore évalué le passager.
     */
    @Column(nullable = true)
    @Min(value = 1, message = "La note doit être au minimum de 1")
    @Max(value = 5, message = "La note doit être au maximum de 5")
    private Integer evaluationNotePassager;

    /**
     * Commentaire laissé par le conducteur sur le passager. Optionnel, peut
     * être null.
     */
    @Column(nullable = true, columnDefinition = "TEXT")
    private String evaluationCommentairePassager;

    /**
     * Constructeur par défaut requis par JPA.
     */
    public Trajet() {
        // Constructeur par défaut requis par JPA
    }

    /**
     * Construit un nouveau trajet à partir d'une réservation acceptée.
     *
     * @param reservationAcceptee la réservation acceptée
     * @param statutTrajet le statut initial du trajet
     */
    public Trajet(
            Reservation reservationAcceptee,
            String statutTrajet) {

        this.reservationAcceptee = reservationAcceptee;
        this.statutTrajet = statutTrajet;
    }

    /**
     * Retourne l'identifiant unique du trajet.
     *
     * @return l'identifiant du trajet
     */
    public Long getId() {
        return id;
    }

    /**
     * Modifie l'identifiant du trajet. Utilisé principalement pour les tests.
     *
     * @param id le nouvel identifiant
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retourne la réservation acceptée associée à ce trajet.
     *
     * @return la réservation acceptée
     */
    public Reservation getReservationAcceptee() {
        return reservationAcceptee;
    }

    /**
     * Modifie la réservation acceptée associée à ce trajet.
     *
     * @param reservationAcceptee la nouvelle réservation
     */
    public void setReservationAcceptee(
            Reservation reservationAcceptee) {

        this.reservationAcceptee = reservationAcceptee;
    }

    /**
     * Retourne le statut actuel du trajet.
     *
     * @return le statut du trajet (EN_COURS, TERMINE, ANNULE)
     */
    public String getStatutTrajet() {
        return statutTrajet;
    }

    /**
     * Modifie le statut du trajet.
     *
     * @param statutTrajet le nouveau statut
     */
    public void setStatutTrajet(String statutTrajet) {
        this.statutTrajet = statutTrajet;
    }

    /**
     * Retourne la note attribuée par le passager au conducteur.
     *
     * @return la note (1-5), ou null si non évalué
     */
    public Integer getEvaluationNoteConducteur() {
        return evaluationNoteConducteur;
    }

    /**
     * Modifie la note attribuée par le passager au conducteur.
     *
     * @param evaluationNoteConducteur la note (1-5)
     */
    public void setEvaluationNoteConducteur(
            Integer evaluationNoteConducteur) {

        this.evaluationNoteConducteur
                = evaluationNoteConducteur;
    }

    /**
     * Retourne le commentaire laissé par le passager sur le conducteur.
     *
     * @return le commentaire, ou null si non renseigné
     */
    public String getEvaluationCommentaireConducteur() {
        return evaluationCommentaireConducteur;
    }

    /**
     * Modifie le commentaire laissé par le passager sur le conducteur.
     *
     * @param evaluationCommentaireConducteur le nouveau commentaire
     */
    public void setEvaluationCommentaireConducteur(
            String evaluationCommentaireConducteur) {

        this.evaluationCommentaireConducteur
                = evaluationCommentaireConducteur;
    }

    /**
     * Retourne la note attribuée par le conducteur au passager.
     *
     * @return la note (1-5), ou null si non évalué
     */
    public Integer getEvaluationNotePassager() {
        return evaluationNotePassager;
    }

    /**
     * Modifie la note attribuée par le conducteur au passager.
     *
     * @param evaluationNotePassager la note (1-5)
     */
    public void setEvaluationNotePassager(
            Integer evaluationNotePassager) {

        this.evaluationNotePassager
                = evaluationNotePassager;
    }

    /**
     * Retourne le commentaire laissé par le conducteur sur le passager.
     *
     * @return le commentaire, ou null si non renseigné
     */
    public String getEvaluationCommentairePassager() {
        return evaluationCommentairePassager;
    }

    /**
     * Modifie le commentaire laissé par le conducteur sur le passager.
     *
     * @param evaluationCommentairePassager le nouveau commentaire
     */
    public void setEvaluationCommentairePassager(
            String evaluationCommentairePassager) {

        this.evaluationCommentairePassager
                = evaluationCommentairePassager;
    }
}
