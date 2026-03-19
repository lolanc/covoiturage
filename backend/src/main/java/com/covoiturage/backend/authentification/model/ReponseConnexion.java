
package com.covoiturage.backend.authentification.model;

public class ReponseConnexion {

    private String message;
    private String token;

    public ReponseConnexion(String message, String token) {
        this.message = message;
        this.token = token;
    }

    public String getMessage() {
        return message;
    }
    public String getToken() {
        return token;
    }
}