package com.covoiturage.backend.reservation.model;

public record ReservationRequest(Long annonceId, Long utilisateurId, int nombrePlaces){}

