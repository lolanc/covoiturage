package com.covoiturage.backend.authentification.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class RequeteReinitialisation {

    @Email(message = "Erreur: Le format du courriel est invalide.")
    @NotBlank(message = "Erreur: Le courriel est obligatoire.")
    private String courriel;

    public RequeteReinitialisation(String courriel) {
        this.courriel = courriel;
    }

    public String getCourriel() {
        return courriel;
    }

    public void setCourriel(String courriel) {
        this.courriel = courriel;
    }
}
