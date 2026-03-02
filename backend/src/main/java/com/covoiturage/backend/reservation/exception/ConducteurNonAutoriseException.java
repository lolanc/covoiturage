package com.covoiturage.backend.reservation.exception;


/**
 * Exception levée lorsqu'un utilisateur tente d'effectuer une action
 * réservée au conducteur d'une annonce sans en être le propriétaire.
 * 
 * Cette exception métier est utilisée pour sécuriser les opérations
 * sensibles liées à la gestion des réservations (validation, refus,
 * modification) qui ne peuvent être effectuées que par le conducteur
 * ayant créé l'annonce de covoiturage.
 * 
 */
public class ConducteurNonAutoriseException extends RuntimeException {

    private static final String MESSAGE =
            "Vous n'êtes pas le conducteur de cette annonce";

    public ConducteurNonAutoriseException() {
        super(MESSAGE);
    }
}