package com.covoiturage.backend.trajet.model;

import java.util.List;

/**
 * DTO représentant la liste des passagers présents lors de la terminaison d'un
 * trajet.
 *
 * @param passagersPresents liste des IDs des passagers qui étaient présents
 */
public record PresenceRequest(List<Long> passagersPresents) {

}
