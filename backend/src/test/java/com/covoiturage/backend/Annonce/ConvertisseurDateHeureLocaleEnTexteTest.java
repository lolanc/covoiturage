package com.covoiturage.backend.Annonce;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.covoiturage.backend.annonce.model.ConvertisseurDateHeureLocaleEnTexte;

class ConvertisseurDateHeureLocaleEnTexteTest {

    private ConvertisseurDateHeureLocaleEnTexte convertisseur = new ConvertisseurDateHeureLocaleEnTexte();

    @Test
    void testConvertirDateHeureLocaleEnTexte_AvecDateHeureNull() {
        String resultat = convertisseur.convertToDatabaseColumn(null);
        assertNull(resultat);
    }

    @Test
    void testConvertirDateHeureLocaleEnTexte_AvecDateHeureValide() {
        LocalDateTime dateHeure = LocalDateTime.of(2026, 3, 18, 12, 0);
        String resultat = convertisseur.convertToDatabaseColumn(dateHeure);
        assertEquals("2026-03-18 12:00:00", resultat);
    }

    @Test
    void testConvertirDateHeureLocaleEnTexte_AvecValeurBaseDeDonneesNull() {
        LocalDateTime resultat = convertisseur.convertToEntityAttribute(null);
        assertNull(resultat);
    }

    @Test
    void testConvertirDateHeureLocaleEnTexte_AvecValeurBaseDeDonneesVide() {
        LocalDateTime resultat = convertisseur.convertToEntityAttribute("");
        assertNull(resultat);
    }

    @Test
    void testConvertirDateHeureLocaleEnTexte_AvecDateHeureColonneValide() {
        String dateHeureColonne = "2026-03-20 10:00:00";
        LocalDateTime resultat = convertisseur.convertToEntityAttribute(dateHeureColonne);
        assertEquals(LocalDateTime.of(2026, 3, 20, 10, 0), resultat);
    }
}
