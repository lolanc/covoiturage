package com.covoiturage.backend.messagerie.model;

import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

/**
 * Représente une messagerie liée à une réservation acceptée.
 *
 * Une messagerie relie un conducteur et un passager pour une réservation
 * précise. Elle peut être active ou désactivée selon l'état de la réservation.
 */
@Entity
@Table(name = "messageries")
public class Messagerie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "reservation_id", nullable = false, unique = true)
    private Reservation reservation;

    @ManyToOne
    @JoinColumn(name = "conducteur_id", nullable = false)
    private Utilisateur conducteur;

    @ManyToOne
    @JoinColumn(name = "passager_id", nullable = false)
    private Utilisateur passager;

    private boolean active;

    /**
     * Retourne l'identifiant de la messagerie.
     *
     * @return identifiant de la messagerie
     */
    public Long getId() {
        return id;
    }

    /**
     * Définit l'identifiant de la messagerie.
     *
     * @param id identifiant de la messagerie
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Retourne la réservation liée à la messagerie.
     *
     * @return réservation liée
     */
    public Reservation getReservation() {
        return reservation;
    }

    /**
     * Définit la réservation liée à la messagerie.
     *
     * @param reservation réservation liée
     */
    public void setReservation(Reservation reservation) {
        this.reservation = reservation;
    }

    /**
     * Retourne le conducteur associé à la messagerie.
     *
     * @return conducteur associé
     */
    public Utilisateur getConducteur() {
        return conducteur;
    }

    /**
     * Définit le conducteur associé à la messagerie.
     *
     * @param conducteur conducteur associé
     */
    public void setConducteur(Utilisateur conducteur) {
        this.conducteur = conducteur;
    }

    /**
     * Retourne le passager associé à la messagerie.
     *
     * @return passager associé
     */
    public Utilisateur getPassager() {
        return passager;
    }

    /**
     * Définit le passager associé à la messagerie.
     *
     * @param passager passager associé
     */
    public void setPassager(Utilisateur passager) {
        this.passager = passager;
    }

    /**
     * Indique si la messagerie est active.
     *
     * @return true si active, false sinon
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Définit l'état d'activité de la messagerie.
     *
     * @param active état d'activité
     */
    public void setActive(boolean active) {
        this.active = active;
    }
}