package com.covoiturage.backend.messagerie.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.covoiturage.backend.messagerie.model.Message;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    /**
     * Retourne les messages d'une messagerie triés par date d'envoi.
     *
     * @param messagerieId identifiant de la messagerie
     * @return liste des messages
     */
    List<Message> findByMessagerieIdOrderByDateHeureEnvoiAsc(Long messagerieId);
}