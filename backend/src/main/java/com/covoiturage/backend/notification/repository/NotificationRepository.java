package com.covoiturage.backend.notification.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.covoiturage.backend.notification.model.Notification;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    /**
     * Récupère toutes les notifications d'un utilisateur, triées de la plus
     * récente à la plus ancienne.
     *
     * @param utilisateurId identifiant de l'utilisateur
     * @return liste des notifications
     */
    List<Notification> findByUtilisateurIdOrderByDateHeureCreationDesc(
            Long utilisateurId);

    /**
     * Compte le nombre de notifications non lues d'un utilisateur.
     *
     * @param utilisateurId identifiant de l'utilisateur
     * @return nombre de notifications non lues
     */
    long countByUtilisateurIdAndLueFalse(Long utilisateurId);
}