package com.covoiturage.backend.messagerie.service;

import org.springframework.stereotype.Service;

/**
 * Service responsable de l’envoi des courriels.
 */
@Service
public class EmailService {

    /**
     * Envoie un courriel simple.
     *
     * @param destinataire adresse du destinataire
     * @param sujet sujet du courriel
     * @param contenu contenu du courriel
     */
    public void envoyerCourriel(
        String destinataire,
        String sujet,
        String contenu) {

        System.out.println("====== EMAIL ======");
        System.out.println("À : " + destinataire);
        System.out.println("Sujet : " + sujet);
        System.out.println("Contenu : " + contenu);
        System.out.println("==================");
    }
}