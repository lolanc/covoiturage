package com.covoiturage.backend.reservation.controller;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.annonce.service.AnnonceService;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.model.ReservationRequest;
import com.covoiturage.backend.reservation.service.ReservationService;


@RestController
//@RequestMapping( "/reservations" )
@RequestMapping("/api")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController( ReservationService reservationService){
        this.reservationService = reservationService;
    }

    @GetMapping( "/reservation/{idReservation}" )
    public ResponseEntity<Reservation> afficherDetailsReservation(
            @PathVariable Long idReservation ) {

        Optional<Reservation> reservation = reservationService
                .obtenirReservationParId( idReservation );

        if ( reservation.isEmpty() ) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok( reservation.get() );
    }
    /**
     * Créer une réservation pour une annonce
     * 
     * @param idAnnonce l'identifiant de l'annonce extrait du numéro contenu dans l'URL, 
     * @param requete la requete de réservation
     * @return une réponse ok si la réservation a belle et bien été créee
     */
    @PostMapping("/annonces/{idAnnonce}/reserver")
    public ResponseEntity<Reservation> creerReservation(@PathVariable Long idAnnonce, @RequestBody ReservationRequest requete) {
  
        return ResponseEntity.ok(reservationService.reserver(
            requete.utilisateurId(), 
            requete.nombrePlaces(),
            idAnnonce
        ));
    }
}