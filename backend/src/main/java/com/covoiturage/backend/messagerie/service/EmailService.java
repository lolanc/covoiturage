package com.covoiturage.backend.messagerie.service;

import jakarta.mail.internet.MimeMessage;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * Service responsable de l'envoi des courriels.
 */
@Service
public class EmailService {

    private final JavaMailSender mailSender;

    /**
     * Constructeur du service d'envoi des courriels.
     *
     * @param mailSender composant Spring d'envoi des courriels
     */
    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Envoie un courriel HTML.
     *
     * @param destinataire adresse du destinataire
     * @param sujet sujet du courriel
     * @param contenuHtml contenu HTML du courriel
     */
    public void envoyerCourriel(
            String destinataire,
            String sujet,
            String contenuHtml) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    true,
                    "UTF-8");

            helper.setTo(destinataire);
            helper.setSubject(sujet);
            helper.setText(contenuHtml, true);
            helper.setFrom("GoRide <noreply.goride@gmail.com>");

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException(
                    "Erreur lors de l'envoi du courriel.",
                    e);
        }
    }
}