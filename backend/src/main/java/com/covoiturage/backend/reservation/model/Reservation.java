package com.covoiturage.backend.reservation.model;

import java.time.LocalDateTime;
import com.covoiturage.backend.annonce.model.Annonce;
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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Entité JPA représentant une réservation de covoiturage.
 * 
 * Une réservation est créée par un passager sur une annonce publiée par un
 * conducteur. Elle traverse différents statuts (EN ATTENTE, ACCEPTEE, REFUSEE)
 * au fil du temps et peut être annulée. Le nombre de places réservées impacte
 * le compteur de places disponibles de l'annonce associée.
 * 
 */
@Entity
@Table(name = "reservation")
public class Reservation {

    /**
     * Identifiant unique de la réservation. Généré automatiquement par la base
     * de données.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idReservation;

    /**
     * Annonce de covoiturage concernée par cette réservation. Relation
     * Many-to-One : une annonce peut avoir plusieurs réservations. La colonne
     * id_annonce ne peut pas être nulle.
     */
    @ManyToOne
    @JoinColumn(name = "id_annonce", nullable = false)
    private Annonce annonce;

    /**
     * Passager effectuant la réservation. Relation Many-to-One : un utilisateur
     * peut avoir plusieurs réservations. La colonne id_passager ne peut pas
     * être nulle.
     */
    @ManyToOne
    @JoinColumn(name = "id_passager", nullable = false)
    private Utilisateur passager;

    /**
     * Statut actuel de la réservation. Valeurs possibles : "EN ATTENTE",
     * "ACCEPTEE", "REFUSEE". Ne peut pas être nul.
     */
    @Column(nullable = false)
    private String statut;

    /**
     * Nombre de places réservées dans cette réservation. Doit être supérieur à
     * 0 et inférieur ou égal au nombre de places disponibles dans l'annonce au
     * moment de la réservation.
     */
    @Column(nullable = false)
    @Positive(message = "Vous devez réserver au moins une place.")
    private int nombrePlaces;

    /**
     * Date et heure de création de la réservation. Correspond au moment où le
     * passager a effectué sa demande.
     */
    @Column(nullable = false)
    @NotNull(message = "La date et l'heure de la réservation sont requises.")
    @Convert(converter = ConvertisseurDateHeureLocaleEnTexte.class)
    private LocalDateTime dateHeureReservation;

    /**
     * Date et heure de la décision du conducteur. Renseigné uniquement lorsque
     * la réservation est acceptée ou refusée. Peut être nul si la réservation
     * est toujours en attente.
     */
    @Convert(converter = ConvertisseurDateHeureLocaleEnTexte.class)
    private LocalDateTime dateHeureDecision;

    /**
     * Constructeur par défaut
     */
    public Reservation() {
        // Constructeur par défaut nécessaire pour JPA
    }

    /**
     * Retourne l'identifiant unique de la réservation.
     * 
     * @return l'identifiant de la réservation
     */
    public Long getIdReservation() {
        return idReservation;
    }

    /**
     * Modifie l'identifiant de la réservation. Utilisé principalement pour les
     * tests.
     * 
     * @param idReservation le nouvel identifiant
     */
    public void setIdReservation(Long idReservation) {
        this.idReservation = idReservation;
    }

    /**
     * Retourne l'annonce associée à cette réservation.
     * 
     * @return l'annonce de covoiturage concernée
     */
    public Annonce getAnnonce() {
        return annonce;
    }

    /**
     * Modifie l'annonce associée à cette réservation.
     * 
     * @param annonce la nouvelle annonce à associer
     */
    public void setAnnonce(Annonce annonce) {
        this.annonce = annonce;
    }

    /**
     * Retourne le passager ayant effectué la réservation.
     * 
     * @return l'utilisateur passager
     */
    public Utilisateur getPassager() {
        return passager;
    }

    /**
     * Modifie le passager associé à cette réservation.
     * 
     * @param passager le nouveau passager
     */
    public void setPassager(Utilisateur passager) {
        this.passager = passager;
    }

    /**
     * Retourne le statut actuel de la réservation.
     * 
     * @return le statut (EN ATTENTE, ACCEPTEE, REFUSEE)
     */
    public String getStatut() {
        return statut;
    }

    /**
     * Modifie le statut de la réservation.
     * 
     * @param statut le nouveau statut à attribuer
     */
    public void setStatut(String statut) {
        this.statut = statut;
    }

    /**
     * Retourne le nombre de places réservées.
     * 
     * @return le nombre de places
     */
    public int getNombrePlaces() {
        return nombrePlaces;
    }

    /**
     * Modifie le nombre de places réservées.
     * 
     * @param nombrePlaces le nouveau nombre de places
     */
    public void setNombrePlaces(int nombrePlaces) {
        this.nombrePlaces = nombrePlaces;
    }

    /**
     * Retourne la date et heure de création de la réservation.
     * 
     * @return le moment de la réservation
     */
    public LocalDateTime getDateHeureReservation() {
        return dateHeureReservation;
    }

    /**
     * Modifie la date et heure de création de la réservation.
     * 
     * @param dateHeureReservation la nouvelle date de réservation
     */
    public void setDateHeureReservation(LocalDateTime dateHeureReservation) {
        this.dateHeureReservation = dateHeureReservation;
    }

    /**
     * Retourne la date et heure de décision du conducteur.
     * 
     * @return le moment de l'acceptation ou du refus, ou null si en attente
     */
    public LocalDateTime getDateHeureDecision() {
        return dateHeureDecision;
    }

    /**
     * Modifie la date et heure de décision du conducteur.
     * 
     * @param dateHeureDecision la nouvelle date de décision
     */
    public void setDateHeureDecision(LocalDateTime dateHeureDecision) {
        this.dateHeureDecision = dateHeureDecision;
    }

    public void setId(Long reservationId) {
        this.idReservation = reservationId;
    }
}