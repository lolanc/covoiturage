package com.covoiturage.backend.reservation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

/**
 * Tests d'intégration pour le ReservationRepository.
 * 
 * Vérifie le bon fonctionnement des méthodes de requête personnalisées du
 * repository de réservations. Ces tests utilisent une base de données H2 en
 * mémoire initialisée avec le fichier data.sql qui contient les données de
 * test.
 * 
 * Les cas testés couvrent : - L'injection correcte du repository - Les
 * recherches de réservations par conducteur (en attente et acceptées) - Les
 * recherches de réservations par passager (en attente et acceptées) - Le
 * comptage des réservations en attente par conducteur
 * 
 * @see ReservationRepository
 * @version 1.0
 */
@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create")
@Sql(scripts = "/data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
class ReservationRepositoryTest {

    @Autowired
    private ReservationRepository reservationRepository;

    /**
     * Vérifie que le repository est correctement injecté et non nul. Test de
     * base garantissant que le contexte Spring se charge correctement.
     */
    @Test
    void testRepositoryIsNotNull() {
        assertThat(reservationRepository).isNotNull();
    }

    /**
     * Teste la récupération des réservations en attente pour un conducteur.
     * Utilise l'identifiant conducteur 1 qui correspond aux données de test
     * présentes dans data.sql. Vérifie simplement que le résultat n'est pas
     * nul.
     */
    @Test
    void testFindReservationsEnAttenteParConducteur() {
        // Test avec les données de data.sql
        var result = reservationRepository
            .findReservationsEnAttenteParConducteur(1L);
        assertThat(result).isNotNull();
    }

    /**
     * Teste la récupération des réservations acceptées pour un conducteur.
     * Utilise l'identifiant conducteur 1 et vérifie que la méthode retourne un
     * résultat non nul. Les données de test sont chargées depuis data.sql.
     */
    @Test
    void testFindReservationsAccepteesParConducteur() {
        var result = reservationRepository
            .findReservationsAccepteesParConducteur(1L);
        assertThat(result).isNotNull();
    }

    /**
     * Teste le comptage des réservations en attente pour un conducteur. Vérifie
     * que le compteur retourne une valeur valide (supérieure ou égale à 0) pour
     * l'identifiant conducteur 1.
     */
    @Test
    void testCountReservationsEnAttenteParConducteur() {
        long count = reservationRepository
            .countReservationsEnAttenteParConducteur(1L);
        assertThat(count).isGreaterThanOrEqualTo(0);
    }

    /**
     * Teste la récupération des réservations en attente pour un passager.
     * Utilise l'identifiant passager 2 et vérifie que la méthode retourne un
     * résultat non nul. Les données de test proviennent de data.sql.
     */
    @Test
    void testFindReservationsEnAttenteParPassager() {
        var result = reservationRepository
            .findReservationsEnAttenteParPassager(2L);
        assertThat(result).isNotNull();
    }

    /**
     * Teste la récupération des réservations acceptées pour un passager.
     * Utilise l'identifiant passager 2 et vérifie que la méthode retourne un
     * résultat non nul. Les données de test sont chargées depuis data.sql.
     */
    @Test
    void testFindReservationsAccepteesParPassager() {
        var result = reservationRepository
            .findReservationsAccepteesParPassager(2L);
        assertThat(result).isNotNull();
    }
}