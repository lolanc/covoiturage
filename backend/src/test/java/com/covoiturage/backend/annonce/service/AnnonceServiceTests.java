package com.covoiturage.backend.annonce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.DatePasseeException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.messagerie.service.MessagerieService;
import com.covoiturage.backend.notification.service.NotificationService;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.reservation.service.ReservationService;
import com.covoiturage.backend.trajet.repository.TrajetRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class AnnonceServiceTests {

        @Mock
        private AnnonceRepository annonceRepositoryMock;

        @Mock
        private TrajetRepository trajetRepositoryMock;

        @Mock
        private UtilisateurRepository utilisateurRepositoryMock;

        @Mock
        private ReservationRepository reservationRepositoryMock;

        @Mock
        private MessagerieService messagerieServiceMock;

        @Mock
        private NotificationService notificationServiceMock;

        @InjectMocks
        private AnnonceService annonceService;

        private Utilisateur olivierDesjardins;

        private static final String PRENOM_OLIVIER = "Olivier";
        private static final String NOM_DESJARDINS = "Desjardins";
        private static final String EMAIL_OLIVIER = "olivier.desjardins@gmail.com";
        private static final String MONTREAL = "Montréal";
        private static final String QUEBEC = "Québec";
        private static final String LAVAL_STATION = "Laval, Station Cartier";
        private static final int QUATRE_PLACES = 4;
        private static final double PRIX_25 = 25.0;

        @BeforeEach
        void setUp() {
                olivierDesjardins = new Utilisateur();
                olivierDesjardins.setPrenom(PRENOM_OLIVIER);
                olivierDesjardins.setNom(NOM_DESJARDINS);
                olivierDesjardins.setEmail(EMAIL_OLIVIER);
                olivierDesjardins.setId(1L);
        }

        @Test
        void testCreerAnnonceSucces() {
                when(utilisateurRepositoryMock.findByEmail(EMAIL_OLIVIER))
                                .thenReturn(olivierDesjardins);
                when(annonceRepositoryMock
                                .findByConducteurIdAndDateHeureDepartBetween(
                                                anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                                .thenReturn(List.of());

                Annonce annonce = new Annonce();
                annonce.setLieuDepart("Montréal, Station square-Victoria");
                annonce.setLieuArrivee("Chicoutimi, Gare");
                annonce.setDateHeureDepart(LocalDateTime.of(2027, 3, 4, 7, 0));
                annonce.setNombrePlacesTotal(QUATRE_PLACES);
                annonce.setPrixParPlace(27.0);
                annonce.setDescription(null);

                annonceService.creerAnnonce(annonce, EMAIL_OLIVIER);

                verify(annonceRepositoryMock).save(annonce);
        }

        @Test
        void testCreerAnnonceLanceExceptionSiLieuxIdentiques() {
                Annonce annonce = new Annonce();
                annonce.setLieuDepart(LAVAL_STATION);
                annonce.setLieuArrivee(LAVAL_STATION);
                annonce.setDateHeureDepart(LocalDateTime.of(2027, 4, 4, 8, 0));
                annonce.setNombrePlacesTotal(QUATRE_PLACES);
                annonce.setPrixParPlace(15.0);
                annonce.setDescription(null);

                assertThrows(LieuxIdentiquesException.class,
                                () -> annonceService.creerAnnonce(annonce, EMAIL_OLIVIER));

                verifyNoInteractions(annonceRepositoryMock);
        }

        @Test
        void testCreerAnnonceLanceExceptionSiChevauchement() {
                when(utilisateurRepositoryMock.findByEmail(EMAIL_OLIVIER))
                                .thenReturn(olivierDesjardins);
                when(annonceRepositoryMock
                                .findByConducteurIdAndDateHeureDepartBetween(
                                                anyLong(), any(LocalDateTime.class), any(LocalDateTime.class)))
                                .thenReturn(List.of(new Annonce()));

                Annonce annonce = new Annonce();
                annonce.setLieuDepart(MONTREAL);
                annonce.setLieuArrivee(QUEBEC);
                annonce.setDateHeureDepart(LocalDateTime.of(2027, 3, 1, 8, 0));
                annonce.setNombrePlacesTotal(QUATRE_PLACES);
                annonce.setPrixParPlace(PRIX_25);
                annonce.setDescription(null);

                assertThrows(ChevauchementTrajetsException.class,
                                () -> annonceService.creerAnnonce(annonce, EMAIL_OLIVIER));

                verify(annonceRepositoryMock, never()).save(any(Annonce.class));
        }

        @Test
        void testCreerAnnonceDatePassee() {
                Annonce annonce = new Annonce();
                annonce.setLieuDepart(MONTREAL);
                annonce.setLieuArrivee(QUEBEC);
                annonce.setDateHeureDepart(LocalDateTime.now().minusDays(1));
                annonce.setNombrePlacesTotal(QUATRE_PLACES);
                annonce.setPrixParPlace(PRIX_25);

                assertThrows(DatePasseeException.class,
                                () -> annonceService.creerAnnonce(annonce, EMAIL_OLIVIER));

                verify(annonceRepositoryMock, never()).save(any());
        }

        @Test
        void testLieuxIdentiques() {
                Annonce annonce = new Annonce();
                annonce.setLieuDepart(MONTREAL);
                annonce.setLieuArrivee(MONTREAL);
                annonce.setDateHeureDepart(LocalDateTime.now().plusDays(1));
                annonce.setNombrePlacesTotal(QUATRE_PLACES);
                annonce.setPrixParPlace(PRIX_25);

                assertThrows(LieuxIdentiquesException.class,
                                () -> annonceService.creerAnnonce(annonce, EMAIL_OLIVIER));

                verify(annonceRepositoryMock, never()).save(any());
        }

        @Test
        void testGetAll() {
                List<Annonce> mockAnnonces = Arrays.asList(new Annonce(), new Annonce());
                when(annonceRepositoryMock.findAll()).thenReturn(mockAnnonces);

                List<Annonce> result = annonceService.getAll();

                assertNotNull(result);
                assertEquals(2, result.size());
                verify(annonceRepositoryMock).findAll();
        }

        @Test
        void testGetAnnoncesDuConducteur() {
                List<Annonce> mockAnnonces = Arrays.asList(new Annonce());
                when(annonceRepositoryMock.findByConducteurId(1L))
                                .thenReturn(mockAnnonces);

                List<Annonce> result = annonceService.getAnnoncesDuConducteur(1L);

                assertNotNull(result);
                assertEquals(1, result.size());
                verify(annonceRepositoryMock).findByConducteurId(1L);
        }

        @Test
        void testRechercherAnnonces() {
                List<Annonce> mockAnnonces = Arrays.asList(new Annonce());

                when(annonceRepositoryMock.rechercherFlexible(
                                any(String.class),
                                any(String.class),
                                any(LocalDateTime.class),
                                any(LocalDateTime.class)))
                                .thenReturn(mockAnnonces);

                List<Annonce> result = annonceService.rechercherAnnonces(
                                MONTREAL,
                                QUEBEC,
                                LocalDate.now().plusDays(1));

                assertNotNull(result);
                assertEquals(1, result.size());
        }

        @Test
        void testGetAnnonceByIdExiste() {
                Annonce annonce = new Annonce();
                annonce.setId(1L);
                when(annonceRepositoryMock.findById(1L))
                                .thenReturn(Optional.of(annonce));

                Annonce result = annonceService.getAnnonceById(1L);

                assertNotNull(result);
                assertEquals(1L, result.getId());
        }

        @Test
        void testGetAnnonceByIdNonTrouvee() {
                when(annonceRepositoryMock.findById(999L)).thenReturn(Optional.empty());

                assertThrows(RuntimeException.class,
                                () -> annonceService.getAnnonceById(999L));
        }

        @Test
        void supprimerAnnonceSupprimeReservationsEtAnnonce() {
                Utilisateur passager = new Utilisateur();
                passager.setEmail("passager@test.com");

                Annonce annonce = new Annonce();
                annonce.setId(1L);
                annonce.setLieuDepart(MONTREAL);
                annonce.setLieuArrivee(QUEBEC);

                Reservation reservation = new Reservation();
                reservation.setStatut("ACCEPTEE");
                reservation.setAnnonce(annonce);
                reservation.setPassager(passager);

                when(annonceRepositoryMock.findById(1L))
                                .thenReturn(Optional.of(annonce));
                when(reservationRepositoryMock.findByAnnonceId(1L))
                                .thenReturn(List.of(reservation));

                annonceService.supprimerAnnonce(1L);

                verify(reservationRepositoryMock).deleteAll(anyList());
                verify(annonceRepositoryMock).delete(annonce);
        }

        @Test
        void modifierAnnonceSucces() {
                Annonce annonceExistante = new Annonce();
                annonceExistante.setId(1L);
                annonceExistante.setLieuDepart("Montreal");
                annonceExistante.setLieuArrivee("Quebec");
                annonceExistante.setDateHeureDepart(LocalDateTime.now().plusDays(5));
                annonceExistante.setNombrePlacesTotal(4);

                Annonce annonceModifiee = new Annonce();
                annonceModifiee.setLieuDepart("Montreal");
                annonceModifiee.setLieuArrivee("Toronto");
                annonceModifiee.setDateHeureDepart(LocalDateTime.now().plusDays(6));
                annonceModifiee.setNombrePlacesTotal(4);
                annonceModifiee.setPrixParPlace(20);

                when(annonceRepositoryMock.findById(1L))
                                .thenReturn(Optional.of(annonceExistante));
                when(reservationRepositoryMock
                                .findReservationsAccepteesParAnnoncePourReduction(1L))
                                .thenReturn(List.of());

                annonceService.modifierAnnonce(1L, annonceModifiee);

                verify(annonceRepositoryMock).save(any(Annonce.class));
        }
}