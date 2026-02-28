package com.covoiturage.backend.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.reservation.service.ReservationService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

import jakarta.transaction.Transactional;

/**
 * Tests unitaires pour le ReservationService.
 * 
 * Ces tests utilisent Mockito pour isoler le service de sa dépendance
 * vers ReservationRepository. Chaque test vérifie le comportement du
 * service sans accéder à la base de données réelle.
 * 
 * Les scénarios testés couvrent toutes les méthodes du service liées
 * à la gestion des réservations pour les conducteurs et les passagers,
 * en distinguant les réservations en attente et les réservations acceptées.
 * 
 * @see ReservationService
 * @see ReservationRepository
 * @version 1.0
 */

class ReservationServiceTest {

    @Mock
    private  ReservationRepository reservationRepository;

    @Mock 
    private AnnonceRepository annonceRepository;

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @InjectMocks
    private ReservationService reservationService;

    @Transactional
    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * Teste la récupération des réservations en attente pour un conducteur.
     * 
     * Simule le comportement du repository pour retourner une liste vide
     * et vérifie que le service transmet correctement l'appel et retourne
     * un résultat non nul.
     */
    @Test
    void testGetReservationsEnAttente() {
        List<Reservation> mockReservations = new ArrayList<>();
        when(reservationRepository.findReservationsEnAttenteParConducteur(1L))
                .thenReturn(mockReservations);

        List<Reservation> result = reservationService.getReservationsEnAttente(1L);

        assertThat(result).isNotNull();
    }

    /**
     * Teste la récupération des réservations acceptées pour un conducteur.
     * 
     * Vérifie que le service appelle correctement la méthode du repository
     * pour les réservations acceptées et retourne le résultat attendu.
     */
    @Test
    void testGetReservationsAcceptees() {
        List<Reservation> mockReservations = new ArrayList<>();
        when(reservationRepository.findReservationsAccepteesParConducteur(1L))
                .thenReturn(mockReservations);

        List<Reservation> result = reservationService.getReservationsAcceptees(1L);

        assertThat(result).isNotNull();
    }

    /**
     * Teste le comptage des réservations en attente pour un conducteur.
     * 
     * Simule un retour de 3 réservations du repository et vérifie que
     * le service retourne exactement cette valeur sans modification.
     */
    @Test
    void testCountReservationsEnAttente() {
        when(reservationRepository.countReservationsEnAttenteParConducteur(1L))
                .thenReturn(3L);

        long count = reservationService.countReservationsEnAttente(1L);

        assertThat(count).isEqualTo(3L);
    }

    /**
     * Teste la récupération des réservations en attente pour un passager.
     * 
     * Vérifie que le service délègue correctement l'appel au repository
     * avec l'identifiant du passager et retourne le résultat attendu.
     */
    @Test
    void testGetReservationsEnAttentePassager() {
        List<Reservation> mockReservations = new ArrayList<>();
        when(reservationRepository.findReservationsEnAttenteParPassager(2L))
                .thenReturn(mockReservations);

        List<Reservation> result = reservationService.getReservationsEnAttentePassager(2L);

        assertThat(result).isNotNull();
    }

    /**
     * Teste la récupération des réservations acceptées pour un passager.
     * 
     * Simule le comportement du repository pour les réservations acceptées
     * d'un passager et vérifie que le service retourne bien le résultat.
     */
    @Test
    void testGetReservationsAccepteesPassager() {
        List<Reservation> mockReservations = new ArrayList<>();
        when(reservationRepository.findReservationsAccepteesParPassager(2L))
                .thenReturn(mockReservations);

        List<Reservation> result = reservationService.getReservationsAccepteesPassager(2L);

        assertThat(result).isNotNull();
    }

    @Test
    void creerUneReservationValideTest(){
        Long utilisateurId = 1L;
        Long annonceId = 2L;

        Annonce annonce = new Annonce();
        annonce.setId(annonceId);
        annonce.setNombrePlacesRestantes(3);
        
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(utilisateurId);
        
        when(annonceRepository.findById(annonceId)).thenReturn(Optional.of(annonce));
        when(utilisateurRepository.findById(utilisateurId)).thenReturn(Optional.of(utilisateur));
        when(reservationRepository.save(any(Reservation.class))).thenAnswer(i -> i.getArguments()[0]);

        Reservation reservation = reservationService.reserver(utilisateurId,2, annonceId);
        assertNotNull(reservation);
        assertEquals(1, annonce.getNombrePlacesRestantes());
        verify(reservationRepository).save(any());
    }
        
    @Test
    void nombreDePlacesInsuffisantesTest(){
        Long annonceId = 2L;
        Long utilisateurId = 1L;
        
        Annonce annonce = new Annonce();
        annonce.setNombrePlacesRestantes(1);
        annonce.setId(annonceId);

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(utilisateurId);
        
    
        when(annonceRepository.findById(annonceId)).thenReturn(Optional.of(annonce));
        when(utilisateurRepository.findById(utilisateurId)).thenReturn(Optional.of(utilisateur));

        ResponseStatusException  responseStatusException = assertThrows(ResponseStatusException.class
            , () -> reservationService.reserver(1L, 2, annonceId));

        assertEquals(HttpStatus.BAD_REQUEST,responseStatusException.getStatusCode());
        assertEquals(1, annonce.getNombrePlacesRestantes());
        verify(reservationRepository,never()).save(any());
    }

    @Test
    void utilisateurNonTrouveTest(){

        when(utilisateurRepository.findById(any())).thenReturn(Optional.empty());

        ResponseStatusException responseStatusException = assertThrows(ResponseStatusException.class,
             () -> reservationService.reserver(999L, 1, 1L));
        assertEquals( HttpStatus.NOT_FOUND,responseStatusException.getStatusCode());
        verify(reservationRepository,never()).save(any());    
    }

    @Test
    void annonceNonTrouverTest(){
        Long utilisateurId = 2L;
    
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(utilisateurId);
    
        when(utilisateurRepository.findById(utilisateurId)).thenReturn(Optional.of(utilisateur));
        
        ResponseStatusException  responseStatusException = assertThrows(ResponseStatusException.class
            , () -> reservationService.reserver(2L, 2,999L));

        assertEquals((HttpStatus.NOT_FOUND),responseStatusException.getStatusCode());
        verify(reservationRepository,never()).save(any());
    }
}
