package com.covoiturage.backend.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.reservation.service.ReservationService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    private static final Long ID_CONDUCTEUR = 10L;
    private static final Long ID_PASSAGER = 2L;
    private static final Long ID_RESERVATION = 1L;
    private static final String STATUT_EN_ATTENTE = "EN ATTENTE";
    private static final String STATUT_ACCEPTEE = "ACCEPTEE";
    private static final String STATUT_REFUSEE = "REFUSEE";

    @Mock
    private AnnonceRepository annonceRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void getReservationsEnAttenteRetourneListeNonNull() {
        when(reservationRepository.findReservationsEnAttenteParConducteur(ID_CONDUCTEUR))
            .thenReturn(new ArrayList<>());

        assertThat(reservationService.getReservationsEnAttente(ID_CONDUCTEUR)).isNotNull();
    }

    @Test
    void getReservationsAccepteesRetourneListeNonNull() {
        when(reservationRepository.findReservationsAccepteesParConducteur(ID_CONDUCTEUR))
            .thenReturn(new ArrayList<>());

        assertThat(reservationService.getReservationsAcceptees(ID_CONDUCTEUR)).isNotNull();
    }

    @Test
    void countReservationsEnAttenteRetourneCompte() {
        when(reservationRepository.countReservationsEnAttenteParConducteur(ID_CONDUCTEUR)).thenReturn(3L);

        assertThat(reservationService.countReservationsEnAttente(ID_CONDUCTEUR)).isEqualTo(3L);
    }

    @Test
    void getReservationsEnAttentePassagerRetourneListeNonNull() {
        when(reservationRepository.findReservationsEnAttenteParPassager(ID_PASSAGER))
            .thenReturn(new ArrayList<>());

        assertThat(reservationService.getReservationsEnAttentePassager(ID_PASSAGER)).isNotNull();
    }

    @Test
    void getReservationsAccepteesPassagerRetourneListeNonNull() {
        when(reservationRepository.findReservationsAccepteesParPassager(ID_PASSAGER))
            .thenReturn(new ArrayList<>());

        assertThat(reservationService.getReservationsAccepteesPassager(ID_PASSAGER)).isNotNull();
    }

    @Test
    void accepterReservationSuccesMetAJourStatutEtPlaces() {
        Utilisateur conducteur = new Utilisateur();
        conducteur.setId(ID_CONDUCTEUR);

        Annonce annonce = new Annonce();
        annonce.setConducteur(conducteur);
        annonce.setNombrePlacesRestantes(4);
        annonce.setDateHeureDepart(LocalDateTime.now().plusDays(1));

        Reservation reservation = new Reservation();
        reservation.setId(ID_RESERVATION);
        reservation.setAnnonce(annonce);
        reservation.setStatut(STATUT_EN_ATTENTE);
        reservation.setNombrePlaces(2);

        when(reservationRepository.findById(ID_RESERVATION)).thenReturn(Optional.of(reservation));
        when(annonceRepository.save(annonce)).thenReturn(annonce);
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        Reservation result = reservationService.accepterReservation(ID_RESERVATION, ID_CONDUCTEUR);

        assertThat(result.getStatut()).isEqualTo(STATUT_ACCEPTEE);
        assertThat(annonce.getNombrePlacesRestantes()).isEqualTo(2);
        assertThat(result.getDateHeureDecision()).isNotNull();
    }

    @Test
    void refuserReservationSuccesMetAJourStatut() {
        Utilisateur conducteur = new Utilisateur();
        conducteur.setId(ID_CONDUCTEUR);

        Annonce annonce = new Annonce();
        annonce.setConducteur(conducteur);

        Reservation reservation = new Reservation();
        reservation.setAnnonce(annonce);
        reservation.setStatut(STATUT_EN_ATTENTE);

        when(reservationRepository.findById(ID_RESERVATION)).thenReturn(Optional.of(reservation));
        when(reservationRepository.save(reservation)).thenReturn(reservation);

        Reservation result = reservationService.refuserReservation(ID_RESERVATION, ID_CONDUCTEUR);

        assertThat(result.getStatut()).isEqualTo(STATUT_REFUSEE);
    }

    @Test
    void annulerReservationAccepteeRedonneLesSieges() {
        Annonce annonce = new Annonce();
        annonce.setNombrePlacesRestantes(2);

        Reservation reservation = new Reservation();
        reservation.setAnnonce(annonce);
        reservation.setStatut(STATUT_ACCEPTEE);
        reservation.setNombrePlaces(2);

        when(reservationRepository.findById(ID_RESERVATION)).thenReturn(Optional.of(reservation));

        reservationService.annulerReservation(ID_RESERVATION);

        assertThat(annonce.getNombrePlacesRestantes()).isEqualTo(4);
        verify(reservationRepository).delete(reservation);
    }

    @Test
    void reserverSuccesCreeLaReservation() {
        Long utilisateurId = 1L;
        Long annonceId = 2L;
        int nbPlaces = 2;

        Utilisateur passager = new Utilisateur();
        Annonce annonce = new Annonce();
        annonce.setNombrePlacesRestantes(5);

        when(annonceRepository.findById(annonceId)).thenReturn(Optional.of(annonce));
        when(utilisateurRepository.findById(utilisateurId)).thenReturn(Optional.of(passager));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArguments()[0]);

        Reservation result = reservationService.reserver(utilisateurId, nbPlaces, annonceId);

        assertThat(result).isNotNull();
        assertThat(result.getStatut()).isEqualTo(STATUT_EN_ATTENTE);
        assertThat(result.getNombrePlaces()).isEqualTo(nbPlaces);
        assertThat(result.getPassager()).isEqualTo(passager);
    }
}
