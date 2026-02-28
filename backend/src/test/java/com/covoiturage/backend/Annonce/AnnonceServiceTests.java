package com.covoiturage.backend.Annonce;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.annonce.service.AnnonceService;
import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@ExtendWith(MockitoExtension.class)
class AnnonceServiceTests {

        @Mock
        private AnnonceRepository annonceRepositoryMock;

        @Mock
        private UtilisateurService utilisateurServiceMock;

        @InjectMocks
        private AnnonceService annonceService;

        private Utilisateur olivierDesjardins;
        private Utilisateur independanceNdiaye;

        @BeforeEach
        void setUp() {
                olivierDesjardins = new Utilisateur("Olivier", "Desjardins", "olivier.desjardins@gmail.com");
                independanceNdiaye = new Utilisateur("Independance", "Ndiaye", "independance.ndiaye@gmail.com");
        }

        @Test
        void testCreerAnnonce_Succes() {
                when(utilisateurServiceMock.rechercherOuCreerUtilisateur("Olivier", "Desjardins"))
                                .thenReturn(olivierDesjardins);
                when(annonceRepositoryMock.findByConducteur_IdAndDateHeureDepartBetween(any(), any(), any()))
                                .thenReturn(List.of());

                Annonce annonce = new Annonce();
                annonce.setLieuDepart("Montréal, Station square-Victoria");
                annonce.setLieuArrivee("Chicoutimi, Gare");
                annonce.setDateHeureDepart(LocalDateTime.of(2026, 03, 04, 7, 0));
                annonce.setNombrePlacesTotal(4);
                annonce.setPrixParPlace(27.0);
                annonce.setDescription(null);

                annonceService.creerAnnonce(annonce, "Olivier", "Desjardins");
                verify(annonceRepositoryMock).save(annonce);
        }

        @Test
        void testCreerAnnonce_LanceException_SiLieuxIdentiques() {
                Annonce annonce = new Annonce();
                annonce.setLieuDepart("Laval, Station Cartier");
                annonce.setLieuArrivee("Laval, Station Cartier");
                annonce.setDateHeureDepart(LocalDateTime.of(2026, 04, 04, 8, 0));
                annonce.setNombrePlacesTotal(4);
                annonce.setPrixParPlace(15.0);
                annonce.setDescription(null);

                assertThrows(LieuxIdentiquesException.class,
                                () -> annonceService.creerAnnonce(annonce, "Olivier", "Desjardins"));
                verifyNoInteractions(annonceRepositoryMock);
        }

        @Test
        void testCreerAnnonce_LanceException_SiChevauchement() {
                when(utilisateurServiceMock.rechercherOuCreerUtilisateur("Olivier", "Desjardins"))
                                .thenReturn(olivierDesjardins);
                when(annonceRepositoryMock.findByConducteur_IdAndDateHeureDepartBetween(any(), any(), any()))
                                .thenReturn(List.of(new Annonce()));

                Annonce annonce = new Annonce();
                annonce.setLieuDepart("Montréal");
                annonce.setLieuArrivee("Québec");
                annonce.setDateHeureDepart(LocalDateTime.of(2026, 03, 1, 8, 0));
                annonce.setNombrePlacesTotal(4);
                annonce.setPrixParPlace(25.0);
                annonce.setDescription(null);

                assertThrows(ChevauchementTrajetsException.class,
                                () -> annonceService.creerAnnonce(annonce, "Olivier", "Desjardins"));
                verify(annonceRepositoryMock, never()).save(any(Annonce.class));
        }

}
