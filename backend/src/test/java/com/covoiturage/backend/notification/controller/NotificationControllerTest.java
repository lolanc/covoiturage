package com.covoiturage.backend.notification.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import com.covoiturage.backend.notification.model.Notification;
import com.covoiturage.backend.notification.service.NotificationService;

class NotificationControllerTest {

    private NotificationService notificationService;
    private NotificationController notificationController;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        notificationController = new NotificationController(notificationService);
    }

    /**
     * Test récupération des notifications d’un utilisateur
     */
    @Test
    void testGetNotificationsUtilisateur() {
        Long utilisateurId = 1L;
        Notification notification = new Notification();
        List<Notification> notifications = List.of(notification);

        when(notificationService.getNotificationsUtilisateur(utilisateurId))
                .thenReturn(notifications);

        ResponseEntity<List<Notification>> response = notificationController.getNotificationsUtilisateur(utilisateurId);

        assertEquals(200, response.getStatusCode().value());
        assertSame(notifications, response.getBody());

        verify(notificationService).getNotificationsUtilisateur(utilisateurId);
    }

    /**
     * Test compter les notifications non lues
     */
    @Test
    void testCountNotificationsNonLues() {
        Long utilisateurId = 1L;
        long count = 5;

        when(notificationService.compterNotificationsNonLues(utilisateurId))
                .thenReturn(count);

        ResponseEntity<Map<String, Long>> response = notificationController.countNotificationsNonLues(utilisateurId);

        assertEquals(200, response.getStatusCode().value());
        assertEquals(count, response.getBody().get("count"));

        verify(notificationService).compterNotificationsNonLues(utilisateurId);
    }

    /**
     * Test marquer notification comme lue
     */
    @Test
    void testMarquerCommeLue() {
        Long notificationId = 10L;

        ResponseEntity<Void> response = notificationController.marquerCommeLue(notificationId);

        assertEquals(200, response.getStatusCode().value());

        verify(notificationService).marquerCommeLue(notificationId);
    }
}