package com.covoiturage.backend.reservation.controller;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.service.ReservationService;

@RestController
@RequestMapping( "/reservations" )
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController( ReservationService reservationService ) {
        this.reservationService = reservationService;
    }

    @GetMapping( "/{idReservation}" )
    public ResponseEntity<Reservation> afficherDetailsReservation(
            @PathVariable Long idReservation ) {

        Optional<Reservation> reservation = reservationService
                .obtenirReservationParId( idReservation );

        if ( reservation.isEmpty() ) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok( reservation.get() );
    }
}