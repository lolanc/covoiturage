package com.covoiturage.backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GestionnaireExceptionGlobal {

    @ExceptionHandler(LieuxIdentiquesException.class)
    public ResponseEntity<ErreurReponse> gererExceptionLieuxIdentiques(LieuxIdentiquesException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErreurReponse(e.getMessage()));
    }

    @ExceptionHandler(ChevauchementTrajetsException.class)
    public ResponseEntity<ErreurReponse> gererExceptionChevauchementTrajets(ChevauchementTrajetsException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErreurReponse(e.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErreurReponse> gererExceptionValidation(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getAllErrors().get(0).getDefaultMessage();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErreurReponse(message));
    }

}