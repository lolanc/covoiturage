package com.covoiturage.backend.reservation.model;

/**
 * DTO représentant une demande de réservation de covoiturage.
 * 
 * Ce record encapsule les informations nécessaires pour créer une nouvelle
 * réservation. Il est utilisé comme corps de requête HTTP lors de l'appel à
 * l'endpoint de création de réservation.
 * 
 * @param annonceId     identifiant de l'annonce de covoiturage concernée
 * @param utilisateurId identifiant du passager effectuant la réservation
 * @param nombrePlaces  nombre de places à réserver (doit être supérieur ou égal
 *                      à 1)
 * 
 * @see com.covoiturage.backend.reservation.controller.ReservationController
 * @see com.covoiturage.backend.reservation.service.ReservationService
 */
public record ReservationRequest(Long annonceId, Long utilisateurId,
        int nombrePlaces) {
}