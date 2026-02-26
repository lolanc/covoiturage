package com.covoiturage.backend.reservation.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.reservation.exception.ReservationNotFoundException;
import com.covoiturage.backend.reservation.exception.ConducteurNonAutoriseException;
import com.covoiturage.backend.reservation.exception.ReservationStatutInvalideException;
import com.covoiturage.backend.reservation.exception.PlacesInsuffisantesException;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final AnnonceRepository annonceRepository;

    /* =======================
       CONSTANTES MÉTIER
    ======================== */

    private static final String STATUT_EN_ATTENTE = "EN ATTENTE";
    private static final String STATUT_ACCEPTEE = "ACCEPTEE";
    private static final String STATUT_REFUSEE = "REFUSEE";

    public ReservationService(ReservationRepository reservationRepository,
                              AnnonceRepository annonceRepository) {
        this.reservationRepository = reservationRepository;
        this.annonceRepository = annonceRepository;
    }

    public Optional<Reservation> obtenirReservationParId(Long idReservation) {
        return reservationRepository.findById(idReservation);
    }

    // ========== POUR LE CONDUCTEUR ==========

    public List<Reservation> getReservationsEnAttente(Long conducteurId) {
        return reservationRepository.findReservationsEnAttenteParConducteur(conducteurId);
    }

    public List<Reservation> getReservationsAcceptees(Long conducteurId) {
        return reservationRepository.findReservationsAccepteesParConducteur(conducteurId);
    }

    public long countReservationsEnAttente(Long conducteurId) {
        return reservationRepository.countReservationsEnAttenteParConducteur(conducteurId);
    }

    // ========== POUR LE PASSAGER ==========

    public List<Reservation> getReservationsEnAttentePassager(Long passagerId) {
        return reservationRepository.findReservationsEnAttenteParPassager(passagerId);
    }

    public List<Reservation> getReservationsAccepteesPassager(Long passagerId) {
        return reservationRepository.findReservationsAccepteesParPassager(passagerId);
    }

    // ========== ACTIONS SUR LES RÉSERVATIONS ==========

    @Transactional
    public Reservation accepterReservation(Long reservationId, Long conducteurId) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(ReservationNotFoundException::new);

        if (!reservation.getAnnonce().getConducteur().getId().equals(conducteurId)) {
            throw new ConducteurNonAutoriseException();
        }

        if (!STATUT_EN_ATTENTE.equals(reservation.getStatut())) {
            throw new ReservationStatutInvalideException();
        }

        Annonce annonce = reservation.getAnnonce();

        if (annonce.getNombrePlacesRestantes() < reservation.getNombrePlaces()) {
            throw new PlacesInsuffisantesException();
        }

        reservation.setStatut(STATUT_ACCEPTEE);
        reservation.setDateHeureDecision(LocalDateTime.now());

        annonce.setNombrePlacesRestantes(
                annonce.getNombrePlacesRestantes() - reservation.getNombrePlaces());

        annonceRepository.save(annonce);

        return reservationRepository.save(reservation);
    }

    @Transactional
    public Reservation refuserReservation(Long reservationId, Long conducteurId) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(ReservationNotFoundException::new);

        if (!reservation.getAnnonce().getConducteur().getId().equals(conducteurId)) {
            throw new ConducteurNonAutoriseException();
        }

        if (!STATUT_EN_ATTENTE.equals(reservation.getStatut())) {
            throw new ReservationStatutInvalideException();
        }

        reservation.setStatut(STATUT_REFUSEE);
        reservation.setDateHeureDecision(LocalDateTime.now());

        return reservationRepository.save(reservation);
    }

    @Transactional
    public void annulerReservation(Long reservationId) {

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(ReservationNotFoundException::new);

        if (STATUT_ACCEPTEE.equals(reservation.getStatut())) {
            Annonce annonce = reservation.getAnnonce();
            annonce.setNombrePlacesRestantes(
                    annonce.getNombrePlacesRestantes() + reservation.getNombrePlaces()
            );
            annonceRepository.save(annonce);
        }

        reservationRepository.delete(reservation);
    }
}