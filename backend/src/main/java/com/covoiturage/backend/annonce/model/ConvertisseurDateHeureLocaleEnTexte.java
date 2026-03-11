package com.covoiturage.backend.annonce.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ConvertisseurDateHeureLocaleEnTexte
        implements AttributeConverter<LocalDateTime, String> {

    private static final DateTimeFormatter FORMAT_SQL = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Convertit une date avec heure locale vers son format texte SQL.
     *
     * @param dateHeureLocale date et heure à convertir
     * @return représentation texte au format yyyy-MM-dd HH:mm:ss, ou null si
     *         l'entrée est nulle
     */
    @Override
    public String convertToDatabaseColumn(LocalDateTime dateHeureLocale) {
        if (dateHeureLocale == null) {
            return null;
        }
        return dateHeureLocale.format(FORMAT_SQL);
    }

    /**
     * Convertit une valeur texte provenant de la base de données en
     * LocalDateTime.
     *
     * @param valeurBaseDeDonnees valeur texte stockée en base
     * @return date avec heure convertie, ou null si la valeur est nulle ou vide
     */
    @Override
    public LocalDateTime convertToEntityAttribute(String valeurBaseDeDonnees) {
        if (valeurBaseDeDonnees == null || valeurBaseDeDonnees.isBlank()) {
            return null;
        }

        String valeurNormalisee = valeurBaseDeDonnees.trim();
        return LocalDateTime.parse(valeurNormalisee, FORMAT_SQL);
    }
}