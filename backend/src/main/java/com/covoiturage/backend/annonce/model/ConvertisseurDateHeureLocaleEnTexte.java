package com.covoiturage.backend.annonce.model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ConvertisseurDateHeureLocaleEnTexte implements AttributeConverter<LocalDateTime, String> {

    private static final DateTimeFormatter FORMAT_SQL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String convertToDatabaseColumn(LocalDateTime dateHeureLocale) {
        if (dateHeureLocale == null) {
            return null;
        }
        return dateHeureLocale.format(FORMAT_SQL);
    }

    @Override
    public LocalDateTime convertToEntityAttribute(String valeurBaseDeDonnees) {
        if (valeurBaseDeDonnees == null || valeurBaseDeDonnees.isBlank()) {
            return null;
        }

        String valeurNormalisee = valeurBaseDeDonnees.trim();

        if (valeurNormalisee.matches("\\d+")) {
            long millisecondesEpoch = Long.parseLong(valeurNormalisee);
            return Instant.ofEpochMilli(millisecondesEpoch).atZone(ZoneId.systemDefault()).toLocalDateTime();
        }

        try {
            return LocalDateTime.parse(valeurNormalisee, FORMAT_SQL);
        } catch (Exception _) {
            return LocalDateTime.parse(valeurNormalisee, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
    }
}