package com.covoiturage.backend.messagerie.model;

/**
 * Requête d'envoi d'un message.
 */
public class MessageRequest {

    private String contenu;

    /**
     * Constructeur par défaut.
     */
    public MessageRequest() {
        // Constructeur par défaut
    }

    /**
     * Retourne le contenu du message.
     *
     * @return contenu du message
     */
    public String getContenu() {
        return contenu;
    }

    /**
     * Définit le contenu du message.
     *
     * @param contenu contenu du message
     */
    public void setContenu(String contenu) {
        this.contenu = contenu;
    }
}