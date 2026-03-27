package com.covoiturage.backend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class ConvertisseurDateHeureLocaleEnTexteTest {

    private final ConvertisseurDateHeureLocaleEnTexte convertisseur = new ConvertisseurDateHeureLocaleEnTexte();

    @Test
    void convertirVersBaseDeDonneesAvecNullRetourneNull() {
        assertNull(convertisseur.convertToDatabaseColumn(null));
    }

    @Test
    void convertirVersBaseDeDonneesAvecDateValideRetourneChaine() {
        LocalDateTime dateHeure = LocalDateTime.of(2026, 3, 18, 12, 0);

        String resultat = convertisseur.convertToDatabaseColumn(dateHeure);

        assertEquals("2026-03-18 12:00:00", resultat);
    }

    @Test
    void convertirDepuisBaseDeDonneesAvecNullRetourneNull() {
        assertNull(convertisseur.convertToEntityAttribute(null));
    }

    @Test
    void convertirDepuisBaseDeDonneesAvecChaineVideRetourneNull() {
        assertNull(convertisseur.convertToEntityAttribute(""));
    }

    @Test
    void convertirDepuisBaseDeDonneesAvecChaineValideRetourneDateHeure() {
        LocalDateTime resultat = convertisseur.convertToEntityAttribute("2026-03-20 10:00:00");

        assertEquals(LocalDateTime.of(2026, 3, 20, 10, 0), resultat);
    }
}
