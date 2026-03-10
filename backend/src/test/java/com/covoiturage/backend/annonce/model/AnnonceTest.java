package com.covoiturage.backend.annonce.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.utilisateur.model.Utilisateur;

class AnnonceTest {

    // ========== CONSTANTES ==========
    private static final String MONTREAL = "Montréal";
    private static final String QUEBEC = "Québec";
    private static final String LAVAL = "Laval";
    private static final String TROIS_RIVIERES = "Trois-Rivières";
    private static final String TRAJET_CONFORTABLE = "Trajet confortable";
    private static final String VOYAGE_AGREABLE = "Voyage agréable";
    private static final int QUATRE_PLACES = 4;
    private static final int TROIS_PLACES = 3;
    private static final int DEUX_PLACES = 2;
    private static final double PRIX_25 = 25.0;
    private static final double PRIX_20 = 20.0;
    private static final LocalDateTime DATE_TEST = LocalDateTime.of(2027, 4, 15, 8, 0);

    // ========== TESTS CONSTRUCTEURS ==========

    @Test
    void testConstructeurParDefaut() {
        Annonce annonce = new Annonce();

        assertNotNull(annonce);
        assertNull(annonce.getId());
        assertNull(annonce.getLieuDepart());
        assertNull(annonce.getLieuArrivee());
        assertNull(annonce.getDateHeureDepart());
        assertEquals(0, annonce.getNombrePlacesTotal());
        assertEquals(0, annonce.getNombrePlacesRestantes());
        assertEquals(0.0, annonce.getPrixParPlace());
        assertNull(annonce.getDescription());
    }

    @Test
    void testConstructeurAvecParametres() {
        Annonce annonce = new Annonce(
            MONTREAL,
            QUEBEC,
            DATE_TEST,
            QUATRE_PLACES,
            PRIX_25,
            TRAJET_CONFORTABLE
        );

        assertNotNull(annonce);
        assertEquals(MONTREAL, annonce.getLieuDepart());
        assertEquals(QUEBEC, annonce.getLieuArrivee());
        assertEquals(DATE_TEST, annonce.getDateHeureDepart());
        assertEquals(QUATRE_PLACES, annonce.getNombrePlacesTotal());
        assertEquals(PRIX_25, annonce.getPrixParPlace());
        assertEquals(TRAJET_CONFORTABLE, annonce.getDescription());
    }

    @Test
    void testConstructeurAvecDescriptionNull() {
        Annonce annonce = new Annonce(
            MONTREAL,
            QUEBEC,
            DATE_TEST,
            QUATRE_PLACES,
            PRIX_25,
            null
        );

        assertNotNull(annonce);
        assertNull(annonce.getDescription());
    }

    // ========== TESTS GETTERS/SETTERS ==========

    @Test
    void testGettersSetters() {
        Annonce annonce = new Annonce();
        LocalDateTime dateCreation = LocalDateTime.now();
        LocalDateTime dateDepart = LocalDateTime.now().plusDays(1);
        Utilisateur conducteur = new Utilisateur();

        annonce.setId(1L);
        annonce.setLieuDepart(LAVAL);
        annonce.setLieuArrivee(TROIS_RIVIERES);
        annonce.setDateHeureDepart(dateDepart);
        annonce.setNombrePlacesTotal(TROIS_PLACES);
        annonce.setNombrePlacesRestantes(DEUX_PLACES);
        annonce.setPrixParPlace(PRIX_20);
        annonce.setDateHeureCreation(dateCreation);
        annonce.setDescription(VOYAGE_AGREABLE);
        annonce.setConducteur(conducteur);

        assertEquals(1L, annonce.getId());
        assertEquals(LAVAL, annonce.getLieuDepart());
        assertEquals(TROIS_RIVIERES, annonce.getLieuArrivee());
        assertEquals(dateDepart, annonce.getDateHeureDepart());
        assertEquals(TROIS_PLACES, annonce.getNombrePlacesTotal());
        assertEquals(DEUX_PLACES, annonce.getNombrePlacesRestantes());
        assertEquals(PRIX_20, annonce.getPrixParPlace());
        assertEquals(dateCreation, annonce.getDateHeureCreation());
        assertEquals(VOYAGE_AGREABLE, annonce.getDescription());
        assertEquals(conducteur, annonce.getConducteur());
    }
}