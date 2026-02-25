package com.covoiturage.backend.reservation.service;

import java.util.Optional;

import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.annonce.service.AnnonceService;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

import jakarta.transaction.Transactional;

@Service
public class ReservationService {

    private final AnnonceRepository annonceRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ReservationRepository reservationRepository;

    public ReservationService( ReservationRepository reservationRepository,
         AnnonceRepository annonceRepository, UtilisateurRepository utilisateurRepository ) {
        this.reservationRepository = reservationRepository;
        this.annonceRepository = annonceRepository;
        this.utilisateurRepository = utilisateurRepository;
    }
    
    public Optional<Reservation> obtenirReservationParId( Long idReservation ) {
        return reservationRepository.findById( idReservation );
    }
      /**
     * Cette fonction permet de créer une réservation pour une offre de covoiturage
     * 
     * @param numéro d'authentification (ID) de la réservation 
     * @param le nombre de place à réserver
     * @param annonceId l'identifiant de l'annonce
     * @return une réservation
     * @throws ResponseStatusException si l'annonce n'existe pas, ou l'utilisateur ne peut être trouvé 
     *                              ou bien le nombre le nombre de places pour un trajet est insuffisant
     */
    @Transactional
    public Reservation  reserver (Long utilisateurId,int nombrePlaces, Long annonceId) {
            //Validation des données existances
            Annonce annonce = annonceRepository.findById(annonceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Annonce non trouvée"));

            Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Utilisateur non trouvé"));
            //Validation du nombre de places restantes
            if (annonce.getNombrePlacesRestantes() < nombrePlaces) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                     "Nombre de places insuffisantes pour ce trajet"
                );
            }
            annonce.setNombrePlacesRestantes(annonce.getNombrePlacesRestantes() - nombrePlaces);

            //Création d'une nouvelle réservation
            Reservation reservation = new Reservation();
            reservation.setAnnonce(annonce);
            reservation.setPassager(utilisateur);
            reservation.setNombrePlaces(nombrePlaces);

            return reservationRepository.save(reservation);
         
    }
}