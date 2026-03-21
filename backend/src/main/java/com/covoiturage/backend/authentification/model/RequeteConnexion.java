package com.covoiturage.backend.authentification.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class RequeteConnexion {

    @NotBlank(message = "Le courriel est obligatoire")
    @Email(message = "Courriel invalide")
    private String courriel;

    @NotBlank(message = "Le mot de passe est obligatoire")
    private String motDePasse;

    public RequeteConnexion() {
    }

    public RequeteConnexion(String courriel, String motDePasse) {
        this.courriel = courriel;
        this.motDePasse = motDePasse;
    }

    public String getCourriel() {
        return courriel;
    }

    public String getMotDePasse() {
        return motDePasse;
    }
}