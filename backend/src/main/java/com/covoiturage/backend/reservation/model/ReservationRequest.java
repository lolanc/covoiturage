package com.covoiturage.backend.reservation.model;

public record ReservationRequest(Long utilisateurId, Long annonceId, int nombrePlaces){}

