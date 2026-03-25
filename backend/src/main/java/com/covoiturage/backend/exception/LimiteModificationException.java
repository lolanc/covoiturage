package com.covoiturage.backend.exception;

public class LimiteModificationException extends RuntimeException {

    public LimiteModificationException() {
        super("Modification impossible à moins de 72h du depart");
    }

}