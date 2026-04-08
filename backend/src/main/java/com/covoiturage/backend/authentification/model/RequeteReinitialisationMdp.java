package com.covoiturage.backend.authentification.model;

import jakarta.validation.constraints.Size;

public class RequeteReinitialisationMdp {

    @Size(min = 8, message = "Le mot de passe doit comporter au moins 8 caractères.")
    private String motDePasse;
    private String confirmationMotDePasse;

    public RequeteReinitialisationMdp() {
    }

    public RequeteReinitialisationMdp(String motDePasse,
        String confirmationMotDePasse) {
        this.motDePasse = motDePasse;
        this.confirmationMotDePasse = confirmationMotDePasse;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getConfirmationMotDePasse() {
        return confirmationMotDePasse;
    }

    public void setConfirmationMotDePasse(String confirmationMotDePasse) {
        this.confirmationMotDePasse = confirmationMotDePasse;
    }
}
