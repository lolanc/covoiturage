package com.covoiturage.backend.reservation.exception;


/**
 * Exception levée lorsqu'une réservation demandée n'existe pas dans le système.
 * 
 * Cette exception métier est utilisée lors de la recherche d'une réservation
 * par son identifiant ou lors de tentatives d'accès à une réservation qui
 * a été supprimée ou qui n'a jamais été créée. Elle permet de distinguer
 * les cas où une ressource est absente des autres types d'erreurs.
 * 
 */
public class ReservationNotFoundException extends RuntimeException {

    private static final String MESSAGE = "Réservation non trouvée";

    public ReservationNotFoundException() {
        super(MESSAGE);
    }
}