package com.covoiturage.backend.trajet.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.covoiturage.backend.reservation.model.Reservation;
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

    // ========== CONSTANTES DE STATUT ==========
    private static final String STATUT_EN_COURS = "EN_COURS";
    private static final String STATUT_TERMINE = "TERMINE";
    private static final String STATUT_ANNULE = "ANNULE";
    private static final String STATUT_ABSENT = "ABSENT";

    // ========== CONSTANTES MESSAGES ==========
    private static final String MESSAGE_TRAJET_NON_TROUVE = "Trajet non trouvé";
    private static final String MESSAGE_NOTE_INVALIDE = "La note doit être"
            + "entre 1 et 5";
    private static final String MESSAGE_STATUT_INVALIDE = "Le statut doit être"
            + "TERMINE ou ANNULE";

    // ========== CONSTANTES VALIDATION ==========
    private static final int NOTE_MIN = 1;
    private static final int NOTE_MAX = 5;

    public TrajetService(TrajetRepository trajetRepository) {
        this.trajetRepository = trajetRepository;
    }

    // ========== CONSULTATION ==========
    /**
     * Récupère l'historique complet des trajets d'un conducteur.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets du conducteur
     */
    public List<Trajet> getHistoriqueConducteur(Long conducteurId) {
        return trajetRepository.findTrajetsConducteur(conducteurId);
    }

    /**
     * Récupère l'historique complet des trajets d'un passager.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des trajets du passager
     */
    public List<Trajet> getHistoriquePassager(Long passagerId) {
        return trajetRepository.findTrajetsPassager(passagerId);
    }

    /**
     * Récupère les trajets en cours d'un conducteur.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets en cours
     */
    public List<Trajet> getTrajetsEnCoursConducteur(Long conducteurId) {
        return trajetRepository.findTrajetsEnCoursConducteur(conducteurId);
    }

    /**
     * Récupère les trajets en cours d'un passager.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des trajets en cours
     */
    public List<Trajet> getTrajetsEnCoursPassager(Long passagerId) {
        return trajetRepository.findTrajetsEnCoursPassager(passagerId);
    }

    /**
     * Récupère un trajet par son ID.
     *
     * @param trajetId l'identifiant du trajet
     * @return le trajet trouvé
     */
    public Optional<Trajet> getTrajetById(Long trajetId) {
        return trajetRepository.findById(trajetId);
    }

    /**
     * Récupère le trajet associé à une réservation.
     *
     * @param reservationId l'identifiant de la réservation
     * @return le trajet trouvé, ou null
     */
    public Trajet getTrajetByReservation(Long reservationId) {
        return trajetRepository.findTrajetByReservation(reservationId);
    }

    // ========== CRÉATION ==========
    /**
     * Crée un nouveau trajet à partir d'une réservation acceptée.
     *
     * @param reservation la réservation acceptée
     * @param statut le statut initial (EN_COURS par défaut)
     * @return le trajet créé
     */
    public Trajet creerTrajet(Reservation reservation, String statut) {
        Trajet trajet = new Trajet(reservation, statut);
        return trajetRepository.save(trajet);
    }

    // ========== GESTION DU STATUT ==========
    /**
     * Termine un trajet individuel.
     *
     * @param trajetId l'identifiant du trajet
     * @return le trajet mis à jour
     * @throws TrajetNotFoundException si le trajet n'existe pas
     */
    public Trajet terminerTrajet(Long trajetId) {
        Trajet trajet = findTrajetOrThrow(trajetId);
        trajet.setStatutTrajet(STATUT_TERMINE);
        return trajetRepository.save(trajet);
    }

    /**
     * Annule un trajet individuel.
     *
     * @param trajetId l'identifiant du trajet
     * @return le trajet mis à jour
     * @throws TrajetNotFoundException si le trajet n'existe pas
     */
    public Trajet annulerTrajet(Long trajetId) {
        Trajet trajet = findTrajetOrThrow(trajetId);
        trajet.setStatutTrajet(STATUT_ANNULE);
        return trajetRepository.save(trajet);
    }

    /**
     * Termine tous les trajets d'une annonce avec le même statut.
     *
     * @param annonceId l'identifiant de l'annonce
     * @param statut le statut final (TERMINE ou ANNULE)
     * @return la liste des trajets mis à jour
     * @throws IllegalArgumentException si le statut n'est pas valide
     */
    public List<Trajet> terminerTrajetsAnnonce(Long annonceId, String statut) {
        validerStatutFinal(statut);

        List<Trajet> trajets = trajetRepository.findTrajetsByAnnonce(annonceId);

        trajets.stream()
                .filter(t -> STATUT_EN_COURS.equals(t.getStatutTrajet()))
                .forEach(t -> t.setStatutTrajet(statut));

        return trajetRepository.saveAll(trajets);
    }

    /**
     * Termine les trajets d'une annonce en fonction de la présence des
     * passagers. Les passagers présents ont leur trajet TERMINE, les absents
     * ont ABSENT.
     *
     * @param annonceId l'identifiant de l'annonce
     * @param passagersPresents liste des IDs des passagers présents
     * @return la liste des trajets mis à jour
     */
    public List<Trajet> terminerTrajetsAvecPresences(Long annonceId,
            List<Long> passagersPresents) {
        List<Trajet> trajets = trajetRepository.findTrajetsByAnnonce(annonceId);

        trajets.stream()
                .filter(t -> STATUT_EN_COURS.equals(t.getStatutTrajet()))
                .forEach(t -> {
                    Long passagerId = t.getReservationAcceptee()
                            .getPassager().getId();
                    String nouveauStatut = passagersPresents
                            .contains(passagerId)
                            ? STATUT_TERMINE
                            : STATUT_ABSENT;
                    t.setStatutTrajet(nouveauStatut);
                });

        return trajetRepository.saveAll(trajets);
    }

    // ========== ÉVALUATIONS ==========
    /**
     * Ajoute une évaluation du passager vers le conducteur.
     *
     * @param trajetId l'identifiant du trajet
     * @param note la note (1-5)
     * @param commentaire le commentaire optionnel
     * @return le trajet mis à jour
     * @throws TrajetNotFoundException si le trajet n'existe pas
     * @throws IllegalArgumentException si la note n'est pas entre 1 et 5
     */
    public Trajet evaluerConducteur(Long trajetId,
            Integer note, String commentaire) {

        Trajet trajet = findTrajetOrThrow(trajetId);
        validerNote(note);

        trajet.setEvaluationNoteConducteur(note);
        trajet.setEvaluationCommentaireConducteur(commentaire);

        return trajetRepository.save(trajet);
    }

    /**
     * Ajoute une évaluation du conducteur vers le passager.
     *
     * @param trajetId l'identifiant du trajet
     * @param note la note (1-5)
     * @param commentaire le commentaire optionnel
     * @return le trajet mis à jour
     * @throws TrajetNotFoundException si le trajet n'existe pas
     * @throws IllegalArgumentException si la note n'est pas entre 1 et 5
     */
    public Trajet evaluerPassager(Long trajetId,
            Integer note, String commentaire) {

        Trajet trajet = findTrajetOrThrow(trajetId);
        validerNote(note);

        trajet.setEvaluationNotePassager(note);
        trajet.setEvaluationCommentairePassager(commentaire);

        return trajetRepository.save(trajet);
    }

    // ========== MÉTHODES PRIVÉES DE VALIDATION ==========
    /**
     * Trouve un trajet par son ID ou lance une exception.
     *
     * @param trajetId l'identifiant du trajet
     * @return le trajet trouvé
     * @throws TrajetNotFoundException si le trajet n'existe pas
     */
    private Trajet findTrajetOrThrow(Long trajetId) {
        return trajetRepository.findById(trajetId)
                .orElseThrow(() -> new TrajetNotFoundException());
    }

    /**
     * Valide qu'une note est entre 1 et 5.
     *
     * @param note la note à valider
     * @throws IllegalArgumentException si la note est invalide
     */
    private void validerNote(Integer note) {
        if (note == null || note < NOTE_MIN || note > NOTE_MAX) {
            throw new IllegalArgumentException(MESSAGE_NOTE_INVALIDE);
        }
    }

    /**
     * Valide qu'un statut final est TERMINE ou ANNULE.
     *
     * @param statut le statut à valider
     * @throws IllegalArgumentException si le statut est invalide
     */
    private void validerStatutFinal(String statut) {
        if (!STATUT_TERMINE.equals(statut) && !STATUT_ANNULE.equals(statut)) {
            throw new IllegalArgumentException(MESSAGE_STATUT_INVALIDE);
        }
    }
}
