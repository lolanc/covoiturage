package com.covoiturage.backend.reservation.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.PutMapping;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.model.ReservationRequest;
import com.covoiturage.backend.reservation.service.ReservationService;

/**
 * Contrôleur REST responsable de la gestion des réservations.
 *
 * Cette classe expose les endpoints permettant : - d'afficher les détails d'une
 * réservation - de consulter les réservations d’un conducteur (en attente,
 * acceptées) - de consulter les réservations d’un passager (en attente,
 * acceptées) - de compter les réservations en attente pour un conducteur
 *
 * URL de base : /api/reservations
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService reservationService;

    /*
     * Constructeur du contrôleur de réservation.
     *
     * @param reservationService service métier de gestion des réservations
     */
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    /**
     * Récupère les détails d'une réservation à partir de son identifiant.
     *
     * @param idReservation identifiant unique de la réservation
     * @return ResponseEntity contenant la réservation si elle existe, sinon une
     *         réponse 404 Not Found
     */
    @GetMapping("/{idReservation}")
    public ResponseEntity<Reservation> afficherDetailsReservation(
        @PathVariable Long idReservation) {
        Optional<Reservation> reservation = reservationService
            .obtenirReservationParId(idReservation);

        if (reservation.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(reservation.get());
    }

    // ========== ENDPOINTS POUR LE CONDUCTEUR ==========

    /**
     * Récupère la liste des réservations en attente pour un conducteur donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des réservations en attente
     */
    @GetMapping("/conducteurs/{conducteurId}/en-attente")
    public ResponseEntity<List<Reservation>> getReservationsEnAttente(
        @PathVariable Long conducteurId) {
        List<Reservation> reservations = reservationService
            .getReservationsEnAttente(conducteurId);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Récupère la liste des réservations acceptées pour un conducteur donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return liste des réservations acceptées
     */
    @GetMapping("/conducteurs/{conducteurId}/acceptees")
    public ResponseEntity<List<Reservation>> getReservationsAcceptees(
        @PathVariable Long conducteurId) {
        List<Reservation> reservations = reservationService
            .getReservationsAcceptees(conducteurId);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Compte le nombre de réservations en attente pour un conducteur.
     *
     * @param conducteurId identifiant du conducteur
     * @return ResponseEntity contenant une clé "count" avec le nombre de
     *         réservations en attente
     */
    @GetMapping("/conducteurs/{conducteurId}/count")
    public ResponseEntity<Map<String, Long>> countReservationsEnAttente(
        @PathVariable Long conducteurId) {
        long count = reservationService
            .countReservationsEnAttente(conducteurId);
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

    // ========== ENDPOINTS POUR LE PASSAGER ==========

    /**
     * Récupère la liste des réservations en attente pour un passager donné.
     *
     * @param passagerId identifiant du passager
     * @return liste des réservations en attente
     */
    @GetMapping("/passagers/{passagerId}/en-attente")
    public ResponseEntity<List<Reservation>> getReservationsEnAttentePassager(
        @PathVariable Long passagerId) {
        List<Reservation> reservations = reservationService
            .getReservationsEnAttentePassager(passagerId);
        return ResponseEntity.ok(reservations);
    }

    /**
     * Récupère la liste des réservations acceptées pour un passager donné.
     *
     * @param passagerId identifiant du passager
     * @return liste des réservations acceptées
     */
    @GetMapping("/passagers/{passagerId}/acceptees")
    public ResponseEntity<List<Reservation>> getReservationsAccepteesPassager(
        @PathVariable Long passagerId) {
        List<Reservation> reservations = reservationService
            .getReservationsAccepteesPassager(passagerId);
        return ResponseEntity.ok(reservations);
    }

    // ========== ACTIONS SUR LES RÉSERVATIONS ==========

    /**
     * Accepte une réservation pour un conducteur.
     * 
     * @param id           identifiant de la réservation
     * @param conducteurId identifiant du conducteur (passé en paramètre de
     *                     requête)
     * @return la réservation acceptée ou une erreur 400 avec un message
     */
    @PutMapping("/{id}/accepter")
    public ResponseEntity<?> accepterReservation(@PathVariable Long id,
        @RequestParam Long conducteurId) {
        try {
            Reservation reservation = reservationService.accepterReservation(id,
                conducteurId);
            return ResponseEntity.ok(reservation);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    /**
     * Refuse une réservation pour un conducteur.
     * 
     * @param id           identifiant de la réservation
     * @param conducteurId identifiant du conducteur (passé en paramètre de
     *                     requête)
     * @return la réservation refusée ou une erreur 400 avec un message
     */
    @PutMapping("/{id}/refuser")
    public ResponseEntity<?> refuserReservation(@PathVariable Long id,
        @RequestParam Long conducteurId) {
        try {
            Reservation reservation = reservationService.refuserReservation(id,
                conducteurId);
            return ResponseEntity.ok(reservation);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
        }
    }

    /**
     * Annule une réservation (suppression).
     * 
     * @param id identifiant de la réservation à annuler
     * @return réponse vide avec statut 204 No Content
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> annulerReservation(@PathVariable Long id) {
        try {
            reservationService.annulerReservation(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Créer une réservation pour une annonce
     * 
     * @param idAnnonce l'identifiant de l'annonce extrait du numéro contenu
     *                  dans l'URL,
     * @param requete   la requete de réservation
     * @return une réponse ok si la réservation a belle et bien été créee
     */
    @PostMapping("/{idAnnonce}/reserver")
    public ResponseEntity<Reservation> creerReservation(
        @PathVariable Long idAnnonce, @RequestBody ReservationRequest requete) {

        return ResponseEntity.ok(reservationService.reserver(
            requete.utilisateurId(), requete.nombrePlaces(), idAnnonce));
    }
}