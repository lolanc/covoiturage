package com.covoiturage.backend.trajet.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.trajet.exception.TrajetNotFoundException;
import com.covoiturage.backend.trajet.model.Trajet;
import com.covoiturage.backend.trajet.repository.TrajetRepository;

/**
 * Service métier pour la gestion des trajets.
 *
 * @see com.covoiturage.backend.trajet.model.Trajet
 */
@Service
@Transactional
public class TrajetService {

    private final TrajetRepository trajetRepository;
    private final ReservationRepository reservationRepository;

    // ========== CONSTANTES DE STATUT ==========
    private static final String STATUT_EN_COURS = "EN_COURS";
    private static final String STATUT_TERMINE = "TERMINE";
    private static final String STATUT_ANNULE = "ANNULE";
    private static final String STATUT_ABSENT = "ABSENT";

    // ========== CONSTANTES MESSAGES ==========
    private static final String MESSAGE_NOTE_INVALIDE =
            "La note doit être entre 1 et 5";

    private static final String MESSAGE_STATUT_INVALIDE =
            "Le statut doit être TERMINE ou ANNULE";

    // ========== CONSTANTES VALIDATION ==========
    private static final int NOTE_MIN = 1;
    private static final int NOTE_MAX = 5;

    public TrajetService(
            TrajetRepository trajetRepository,
            ReservationRepository reservationRepository) {
        this.trajetRepository = trajetRepository;
        this.reservationRepository = reservationRepository;
    }

    // ========== CONSULTATION ==========

    public List<Trajet> getHistoriqueConducteur(Long conducteurId) {
        return trajetRepository.findTrajetsConducteur(conducteurId);
    }

    public List<Trajet> getHistoriquePassager(Long passagerId) {
        return trajetRepository.findTrajetsPassager(passagerId);
    }

    public List<Trajet> getTrajetsEnCoursConducteur(Long conducteurId) {
        return trajetRepository.findTrajetsEnCoursConducteur(conducteurId);
    }

    public List<Trajet> getTrajetsEnCoursPassager(Long passagerId) {
        return trajetRepository.findTrajetsEnCoursPassager(passagerId);
    }

    public Optional<Trajet> getTrajetById(Long trajetId) {
        return trajetRepository.findById(trajetId);
    }

    public Trajet getTrajetByReservation(Long reservationId) {
        return trajetRepository.findTrajetByReservation(reservationId);
    }

    // ========== CRÉATION ==========

    public Trajet creerTrajet(Reservation reservation, String statut) {
        Trajet trajet = new Trajet(reservation, statut);
        return trajetRepository.save(trajet);
    }

    // ========== GESTION DU STATUT ==========

    public Trajet terminerTrajet(Long trajetId) {
        Trajet trajet = findTrajetOrThrow(trajetId);
        trajet.setStatutTrajet(STATUT_TERMINE);
        return trajetRepository.save(trajet);
    }

    public Trajet annulerTrajet(Long trajetId) {
        Trajet trajet = findTrajetOrThrow(trajetId);
        trajet.setStatutTrajet(STATUT_ANNULE);
        return trajetRepository.save(trajet);
    }

    public List<Trajet> terminerTrajetsAnnonce(Long annonceId, String statut) {
        validerStatutFinal(statut);

        List<Trajet> trajets = trajetRepository.findTrajetsByAnnonce(annonceId);

        trajets.stream()
                .filter(t -> STATUT_EN_COURS.equals(t.getStatutTrajet()))
                .forEach(t -> t.setStatutTrajet(statut));

        return trajetRepository.saveAll(trajets);
    }

    public List<Trajet> terminerTrajetsAvecPresences(
            Long annonceId,
            List<Long> passagersPresents) {

        List<Reservation> reservations =
                reservationRepository
                .findReservationsAccepteesParAnnonce(annonceId);

        List<Trajet> trajetsAMettreAJour = new ArrayList<>();

        for (Reservation reservation : reservations) {

            Trajet trajet = trajetRepository
                    .findTrajetByReservation(reservation.getIdReservation());

            if (trajet == null) {
                trajet = new Trajet(reservation, STATUT_EN_COURS);
            }

            Long passagerId = reservation.getPassager().getId();

            String nouveauStatut = passagersPresents.contains(passagerId)
                    ? STATUT_TERMINE
                    : STATUT_ABSENT;

            trajet.setStatutTrajet(nouveauStatut);
            trajetsAMettreAJour.add(trajet);
        }

        return trajetRepository.saveAll(trajetsAMettreAJour);
    }

    // ========== ÉVALUATIONS ==========

    public Trajet evaluerConducteur(Long trajetId, 
                                        Integer note, 
                                        String commentaire) {
        Trajet trajet = findTrajetOrThrow(trajetId);
        validerNote(note);

        trajet.setEvaluationNoteConducteur(note);
        trajet.setEvaluationCommentaireConducteur(commentaire);

        return trajetRepository.save(trajet);
    }

    public Trajet evaluerPassager(Long trajetId, 
            Integer note, 
            String commentaire) {
        Trajet trajet = findTrajetOrThrow(trajetId);
        validerNote(note);

        trajet.setEvaluationNotePassager(note);
        trajet.setEvaluationCommentairePassager(commentaire);

        return trajetRepository.save(trajet);
    }

    // ========== MÉTHODES PRIVÉES ==========

    private Trajet findTrajetOrThrow(Long trajetId) {
        return trajetRepository.findById(trajetId)
                .orElseThrow(TrajetNotFoundException::new);
    }

    private void validerNote(Integer note) {
        if (note == null || note < NOTE_MIN || note > NOTE_MAX) {
            throw new IllegalArgumentException(MESSAGE_NOTE_INVALIDE);
        }
    }

    private void validerStatutFinal(String statut) {
        if (!STATUT_TERMINE.equals(statut)
                && !STATUT_ANNULE.equals(statut)) {
            throw new IllegalArgumentException(MESSAGE_STATUT_INVALIDE);
        }
    }
}