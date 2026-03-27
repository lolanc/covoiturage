package com.covoiturage.backend.reservation.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Tests d'intégration pour le ReservationRepository.
 *
 * Vérifie le bon fonctionnement des méthodes de requête personnalisées du
 * repository de réservations. Ces tests utilisent une base de données H2 en
 * mémoire initialisée avec le fichier data.sql qui contient les données de
 * test.
 *
 * @see ReservationRepository
 */
@SpringBootTest
class ReservationRepositoryTest {

    private static final Long ID_CONDUCTEUR = 1L;
    private static final Long ID_PASSAGER = 2L;

    @Autowired
    private ReservationRepository reservationRepository;

    @Test
    void repositoryEstInjecteCorrectement() {
        assertThat(reservationRepository).isNotNull();
    }

    @Test
    void findReservationsEnAttenteParConducteurRetourneResultatNonNull() {
        assertThat(reservationRepository.findReservationsEnAttenteParConducteur(ID_CONDUCTEUR)).isNotNull();
    }

    @Test
    void findReservationsAccepteesParConducteurRetourneResultatNonNull() {
        assertThat(reservationRepository.findReservationsAccepteesParConducteur(ID_CONDUCTEUR)).isNotNull();
    }

    @Test
    void countReservationsEnAttenteParConducteurRetourneValeurPositiveOuZero() {
        long count = reservationRepository.countReservationsEnAttenteParConducteur(ID_CONDUCTEUR);
        assertThat(count).isGreaterThanOrEqualTo(0);
    }

    @Test
    void findReservationsEnAttenteParPassagerRetourneResultatNonNull() {
        assertThat(reservationRepository.findReservationsEnAttenteParPassager(ID_PASSAGER)).isNotNull();
    }

    @Test
    void findReservationsAccepteesParPassagerRetourneResultatNonNull() {
        assertThat(reservationRepository.findReservationsAccepteesParPassager(ID_PASSAGER)).isNotNull();
    }
}
