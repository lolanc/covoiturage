package com.covoiturage.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GestionnaireExceptionGlobal {

    /**
     * Gère les exceptions de lieux identiques et retourne une réponse HTTP 400.
     *
     * @param e exception capturée
     * @return réponse d'erreur contenant le message associé
     */
    @ExceptionHandler(LieuxIdentiquesException.class)
    public ResponseEntity<ErreurReponse> gererExceptionLieuxIdentiques(
        LieuxIdentiquesException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ErreurReponse(e.getMessage()));
    }

    /**
     * Gère les exceptions de chevauchement de trajets et retourne une réponse
     * HTTP 409.
     *
     * @param e exception capturée
     * @return réponse d'erreur contenant le message associé
     */
    @ExceptionHandler(ChevauchementTrajetsException.class)
    public ResponseEntity<ErreurReponse> gererExceptionChevauchementTrajets(
        ChevauchementTrajetsException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(new ErreurReponse(e.getMessage()));
    }

    /**
     * Gère les erreurs de validation des arguments de requête et retourne une
     * réponse HTTP 400.
     *
     * @param e exception de validation capturée
     * @return réponse d'erreur contenant le premier message de validation
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> gererExceptionValidation(
        MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getAllErrors().get(0)
            .getDefaultMessage();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new ErreurReponse(message));
    }

    /**
     * Gère les exceptions de dates passée.
     *
     * @param e exception de date capturée
     * @return réponse d'erreur contenant le message associéß
     */
    @ExceptionHandler(DatePasseeException.class)
    public ResponseEntity<ErreurReponse> gererDatePassee(
        DatePasseeException ex) {
        ErreurReponse erreur = new ErreurReponse(ex.getMessage());
        return new ResponseEntity<>(erreur, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CourrielExistantException.class)
    public ResponseEntity<ErreurReponse> gererCourrielExistant(
        CourrielExistantException ex) {
        return new ResponseEntity<>(new ErreurReponse(ex.getMessage()),
            HttpStatus.CONFLICT);
    }

    @ExceptionHandler(NomUtilisateurExistantException.class)
    public ResponseEntity<ErreurReponse> gererNomUtilisateurExistant(
        NomUtilisateurExistantException ex) {
        return new ResponseEntity<>(new ErreurReponse(ex.getMessage()),
            HttpStatus.CONFLICT);
    }

    @ExceptionHandler(IdentifiantsInvalidesException.class)
    public ResponseEntity<ErreurReponse> gererIdentifiantsInvalides(
        IdentifiantsInvalidesException ex) {
        return new ResponseEntity<>(new ErreurReponse(ex.getMessage()),
            HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(UtilisateurNonTrouveException.class)
    public ResponseEntity<ErreurReponse> gererUtilisateurNonTrouve(
        UtilisateurNonTrouveException ex) {
        return new ResponseEntity<>(new ErreurReponse(ex.getMessage()),
            HttpStatus.NOT_FOUND);
    }
}