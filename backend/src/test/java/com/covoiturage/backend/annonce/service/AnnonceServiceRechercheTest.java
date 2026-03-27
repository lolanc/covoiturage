package com.covoiturage.backend.annonce.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.trajet.repository.TrajetRepository;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@ExtendWith(MockitoExtension.class)
class AnnonceServiceRechercheTest {

    private static final String MONTREAL = "Montréal";
    private static final String QUEBEC = "Québec";

    @Mock
    private AnnonceRepository annonceRepository;

    @Mock
    private UtilisateurService utilisateurService;

    @Mock
    private TrajetRepository trajetRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private AnnonceService annonceService;

    // ─── Helpers
    // ──────────────────────────────────────────────────────────────

    private Annonce creerAnnonce(String depart, String arrivee,
        LocalDateTime dateDepart, int placesRestantes) {
        Annonce a = new Annonce();
        a.setLieuDepart(depart);
        a.setLieuArrivee(arrivee);
        a.setDateHeureDepart(dateDepart);
        a.setNombrePlacesRestantes(placesRestantes);
        return a;
    }

    // ─── Tests extraction de ville
    // ────────────────────────────────────────────

    /**
     * Un label Photon complet doit être réduit à la ville seule avant d'être
     * transmis au repository.
     */
    @Test
    void rechercherAnnoncesLabelPhotonCompletExtraitVilleSeule() {
        LocalDate date = LocalDate.of(2026, 4, 10);
        when(annonceRepository.rechercherFlexible(
            eq(MONTREAL), eq(QUEBEC), any(), any()))
                .thenReturn(List.of());

        annonceService.rechercherAnnonces(
            "Montréal, Québec, Canada", "Québec, Québec, Canada", date);

        verify(annonceRepository).rechercherFlexible(
            eq(MONTREAL), eq(QUEBEC), any(), any());
    }

    /**
     * Une saisie sans virgule (ville seule) doit être transmise telle quelle.
     */
    @Test
    void rechercherAnnoncesSaisieSimpleTransmiseTelleQuelle() {
        LocalDate date = LocalDate.of(2026, 4, 10);
        when(annonceRepository.rechercherFlexible(
            eq(MONTREAL), eq(QUEBEC), any(), any()))
                .thenReturn(List.of());

        annonceService.rechercherAnnonces(MONTREAL, QUEBEC, date);

        verify(annonceRepository).rechercherFlexible(
            eq(MONTREAL), eq(QUEBEC), any(), any());
    }

    /**
     * Les espaces autour du nom de ville après découpe doivent être supprimés.
     * Ex : "Laval , Québec" → "Laval"
     */
    @Test
    void rechercherAnnoncesLabelAvecEspacesTrimmeCorrectement() {
        LocalDate date = LocalDate.of(2026, 4, 18);
        when(annonceRepository.rechercherFlexible(
            eq("Laval"), eq("Trois-Rivières"), any(), any()))
                .thenReturn(List.of());

        annonceService.rechercherAnnonces(
            "Laval , Québec, Canada", "Trois-Rivières , Québec, Canada", date);

        verify(annonceRepository).rechercherFlexible(
            eq("Laval"), eq("Trois-Rivières"), any(), any());
    }

    // ─── Tests plage horaire
    // ──────────────────────────────────────────────────

    /**
     * La recherche doit couvrir toute la journée : de 00:00:00 à 23:59:59.
     */
    @Test
    void rechercherAnnoncesPlageHoraireCorrecteSurJourneeComplete() {
        LocalDate date = LocalDate.of(2026, 4, 10);
        ArgumentCaptor<LocalDateTime> debutCaptor = ArgumentCaptor
            .forClass(LocalDateTime.class);
        ArgumentCaptor<LocalDateTime> finCaptor = ArgumentCaptor
            .forClass(LocalDateTime.class);

        when(annonceRepository.rechercherFlexible(
            any(), any(),
            debutCaptor.capture(),
            finCaptor.capture()))
                .thenReturn(List.of());

        annonceService.rechercherAnnonces(MONTREAL, QUEBEC, date);

        assertThat(debutCaptor.getValue())
            .isEqualTo(LocalDateTime.of(2026, 4, 10, 0, 0, 0));
        assertThat(finCaptor.getValue())
            .isEqualTo(LocalDateTime.of(2026, 4, 10, 23, 59, 59));
    }

    // ─── Tests résultats
    // ──────────────────────────────────────────────────────

    /**
     * Quand le repository retourne des annonces, le service doit les retourner
     * sans modification.
     */
    @Test
    void rechercherAnnoncesRepositoryRetourneAnnoncesRetourneListeComplete() {
        LocalDate date = LocalDate.of(2026, 4, 10);
        List<Annonce> annonces = List.of(
            creerAnnonce(MONTREAL, QUEBEC,
                LocalDateTime.of(2026, 4, 10, 8, 0), 3),
            creerAnnonce(MONTREAL, QUEBEC,
                LocalDateTime.of(2026, 4, 10, 14, 0), 2));
        when(annonceRepository.rechercherFlexible(any(), any(), any(), any()))
            .thenReturn(annonces);

        List<Annonce> resultats = annonceService
            .rechercherAnnonces(MONTREAL, QUEBEC, date);

        assertThat(resultats)
            .hasSize(2)
            .containsExactlyElementsOf(annonces);
    }

    /**
     * Quand aucune annonce ne correspond, le service doit retourner une liste
     * vide (pas null).
     */
    @Test
    void rechercherAnnoncesAucunResultatRetourneListeVide() {
        LocalDate date = LocalDate.of(2026, 5, 1);
        when(annonceRepository.rechercherFlexible(any(), any(), any(), any()))
            .thenReturn(List.of());

        List<Annonce> resultats = annonceService
            .rechercherAnnonces(MONTREAL, QUEBEC, date);

        assertThat(resultats).isEmpty();
    }

    /**
     * Le repository doit être appelé exactement une fois par recherche.
     */
    @Test
    void rechercherAnnoncesAppeleRepositoryExactementUneFois() {
        LocalDate date = LocalDate.of(2026, 4, 10);
        when(annonceRepository.rechercherFlexible(any(), any(), any(), any()))
            .thenReturn(List.of());

        annonceService.rechercherAnnonces(MONTREAL, QUEBEC, date);

        verify(annonceRepository).rechercherFlexible(any(), any(), any(),
            any());
    }

    /**
     * Une saisie en minuscules doit être transmise telle quelle au repository,
     * qui gère lui-même la casse via LOWER() dans la requête JPQL.
     */
    @Test
    void rechercherAnnoncesCasseDifferenteExtraitVilleCorrectement() {
        LocalDate date = LocalDate.of(2026, 4, 10);
        when(annonceRepository.rechercherFlexible(
            eq("montréal"), eq("québec"), any(), any()))
                .thenReturn(List.of());

        annonceService.rechercherAnnonces(
            "montréal, Québec, Canada", "québec, Québec, Canada", date);

        verify(annonceRepository).rechercherFlexible(
            eq("montréal"), eq("québec"), any(), any());
    }
}
