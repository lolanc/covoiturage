package com.covoiturage.backend.reservation.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public ReservationService( ReservationRepository reservationRepository ) {
        this.reservationRepository = reservationRepository;
    }

    public Optional<Reservation> obtenirReservationParId( Long idReservation ) {
        return reservationRepository.findById( idReservation );
    }
}