package com.covoiturage.backend.annonce.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.covoiturage.backend.annonce.model.ConvertisseurDateHeureLocaleEnTexte;

class ConvertisseurDateHeureLocaleEnTexteTest {

    private ConvertisseurDateHeureLocaleEnTexte convertisseur = new ConvertisseurDateHeureLocaleEnTexte();

    /**
     * Vérifie que la conversion vers la base de données retourne null
     * lorsque la date avec l'heure est nulle.
     */
    @Test
    void testConvertirDateHeureLocaleEnTexteAvecDateHeureNull() {
        String resultat = convertisseur.convertToDatabaseColumn(null);
        assertNull(resultat);
    }

    /**
     * Vérifie que la conversion d'une date avec heure valide vers le format base de
     * données produit la chaîne attendue.
     */
    @Test
    void testConvertirDateHeureLocaleEnTexteAvecDateHeureValide() {
        LocalDateTime dateHeure = LocalDateTime.of(2026, 3, 18, 12, 0);
        String resultat = convertisseur.convertToDatabaseColumn(dateHeure);
        assertEquals("2026-03-18 12:00:00", resultat);
    }

    /**
     * Vérifie que la conversion depuis une valeur base de données nulle retourne
     * null.
     */
    @Test
    void testConvertirDateHeureLocaleEnTexteAvecValeurBaseDeDonneesNull() {
        LocalDateTime resultat = convertisseur.convertToEntityAttribute(null);
        assertNull(resultat);
    }

    /**
     * Vérifie que la conversion depuis une valeur base de données vide retourne
     * null.
     */
    @Test
    void testConvertirDateHeureLocaleEnTexteAvecValeurBaseDeDonneesVide() {
        LocalDateTime resultat = convertisseur.convertToEntityAttribute("");
        assertNull(resultat);
    }

    /**
     * Vérifie que la conversion d'une valeur de colonne valide vers une
     * le type LocalDateTime retourne la date avec l'heure attendue dans ce même
     * format.
     */
    @Test
    void testConvertirDateHeureLocaleEnTexteAvecDateHeureColonneValide() {
        String dateHeureColonne = "2026-03-20 10:00:00";
        LocalDateTime resultat = convertisseur.convertToEntityAttribute(dateHeureColonne);
        assertEquals(LocalDateTime.of(2026, 3, 20, 10, 0), resultat);
    }
}
