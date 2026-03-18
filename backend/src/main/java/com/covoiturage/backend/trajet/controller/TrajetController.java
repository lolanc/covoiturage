package com.covoiturage.backend.trajet.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.trajet.exception.TrajetNotFoundException;
import com.covoiturage.backend.trajet.model.PresenceRequest;
import com.covoiturage.backend.trajet.model.Trajet;
import com.covoiturage.backend.trajet.repository.TrajetRepository;
import com.covoiturage.backend.trajet.service.TrajetService;

/**
 * Contrôleur REST pour la gestion des trajets.
 *
 * @see com.covoiturage.backend.trajet.service.TrajetService
 */
@RestController
@RequestMapping("/api/trajets")
public class TrajetController {

    private final TrajetService trajetService;
    private final TrajetRepository trajetRepository;

    public TrajetController(
            TrajetService trajetService,
            TrajetRepository trajetRepository) {
        this.trajetService = trajetService;
        this.trajetRepository = trajetRepository;
    }

    /**
     * Récupère l'historique des trajets d'un conducteur.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets du conducteur
     */
    @GetMapping("/conducteur/{conducteurId}")
    public ResponseEntity<List<Trajet>> getHistoriqueConducteur(
            @PathVariable Long conducteurId) {

        List<Trajet> trajets
                = trajetService.getHistoriqueConducteur(conducteurId);

        return ResponseEntity.ok(trajets);
    }

    /**
     * Récupère l'historique des trajets d'un passager.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des trajets du passager
     */
    @GetMapping("/passager/{passagerId}")
    public ResponseEntity<List<Trajet>> getHistoriquePassager(
            @PathVariable Long passagerId) {

        List<Trajet> trajets
                = trajetService.getHistoriquePassager(passagerId);

        return ResponseEntity.ok(trajets);
    }

    /**
     * Récupère les trajets en cours d'un conducteur.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets en cours
     */
    @GetMapping("/conducteur/{conducteurId}/en-cours")
    public ResponseEntity<List<Trajet>> getTrajetsEnCoursConducteur(
            @PathVariable Long conducteurId) {

        List<Trajet> trajets
                = trajetService.getTrajetsEnCoursConducteur(conducteurId);

        return ResponseEntity.ok(trajets);
    }

    /**
     * Récupère les trajets en cours d'un passager.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des trajets en cours
     */
    @GetMapping("/passager/{passagerId}/en-cours")
    public ResponseEntity<List<Trajet>> getTrajetsEnCoursPassager(
            @PathVariable Long passagerId) {

        List<Trajet> trajets
                = trajetService.getTrajetsEnCoursPassager(passagerId);

        return ResponseEntity.ok(trajets);
    }

    /**
     * Termine un trajet.
     *
     * @param trajetId l'identifiant du trajet
     * @return le trajet mis à jour
     */
    @PutMapping("/{trajetId}/terminer")
    public ResponseEntity<Trajet> terminerTrajet(
            @PathVariable Long trajetId) {

        try {
            Trajet trajet = trajetService.terminerTrajet(trajetId);
            return ResponseEntity.ok(trajet);
        } catch (TrajetNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Annule un trajet.
     *
     * @param trajetId l'identifiant du trajet
     * @return le trajet mis à jour
     */
    @PutMapping("/{trajetId}/annuler")
    public ResponseEntity<Trajet> annulerTrajet(
            @PathVariable Long trajetId) {

        try {
            Trajet trajet = trajetService.annulerTrajet(trajetId);
            return ResponseEntity.ok(trajet);
        } catch (TrajetNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Évalue le conducteur pour un trajet.
     *
     * @param trajetId l'identifiant du trajet
     * @param note la note (1-5)
     * @param commentaire le commentaire optionnel
     * @return le trajet mis à jour
     */
    @PostMapping("/{trajetId}/evaluer-conducteur")
    public ResponseEntity<Trajet> evaluerConducteur(
            @PathVariable Long trajetId,
            @RequestParam Integer note,
            @RequestParam(required = false) String commentaire) {

        try {
            Trajet trajet = trajetService.evaluerConducteur(
                    trajetId,
                    note,
                    commentaire
            );

            return ResponseEntity.ok(trajet);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Évalue le passager pour un trajet.
     *
     * @param trajetId l'identifiant du trajet
     * @param note la note (1-5)
     * @param commentaire le commentaire optionnel
     * @return le trajet mis à jour
     */
    @PostMapping("/{trajetId}/evaluer-passager")
    public ResponseEntity<Trajet> evaluerPassager(
            @PathVariable Long trajetId,
            @RequestParam Integer note,
            @RequestParam(required = false) String commentaire) {

        try {
            Trajet trajet = trajetService.evaluerPassager(
                    trajetId,
                    note,
                    commentaire
            );

            return ResponseEntity.ok(trajet);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Récupère un trajet par son ID.
     *
     * @param trajetId l'identifiant du trajet
     * @return le trajet trouvé
     */
    @GetMapping("/{trajetId}")
    public ResponseEntity<Trajet> getTrajetById(
            @PathVariable Long trajetId) {

        return trajetService.getTrajetById(trajetId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Termine tous les trajets d'une annonce en fonction des présences.
     *
     * @param annonceId l'identifiant de l'annonce
     * @param presenceRequest les IDs des passagers présents
     * @return la liste des trajets mis à jour
     */
    @PutMapping("/annonce/{annonceId}/terminer")
    public ResponseEntity<List<Trajet>> terminerTrajetsAvecPresences(
            @PathVariable Long annonceId,
            @RequestBody PresenceRequest presenceRequest) {
        try {
            List<Trajet> trajets = trajetService.terminerTrajetsAvecPresences(
                    annonceId,
                    presenceRequest.passagersPresents()
            );
            return ResponseEntity.ok(trajets);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Récupère l'historique des trajets terminés d'un conducteur.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets terminés
     */
    @GetMapping("/conducteur/{conducteurId}/termines")
    public ResponseEntity<List<Trajet>> getTrajetsTerminesConducteur(
            @PathVariable Long conducteurId) {
        List<Trajet> trajets = trajetRepository
                .findTrajetsTerminesConducteur(conducteurId);
        return ResponseEntity.ok(trajets);
    }

    /**
     * Récupère l'historique des trajets terminés d'un passager.
     *
     * @param passagerId l'identifiant du passager
     * @return la liste des trajets terminés
     */
    @GetMapping("/passager/{passagerId}/termines")
    public ResponseEntity<List<Trajet>> getTrajetsTerminesPassager(
            @PathVariable Long passagerId) {
        List<Trajet> trajets = trajetRepository
                .findTrajetsTerminesPassager(passagerId);
        return ResponseEntity.ok(trajets);
    }

    /**
     * Récupère l'historique des trajets terminés d'un conducteur, groupés par
     * annonce.
     *
     * @param conducteurId l'identifiant du conducteur
     * @return la liste des trajets terminés groupés par annonce
     */
    @GetMapping("/conducteur/{conducteurId}/annonces-terminees")
    public ResponseEntity<List<Trajet>> getAnnoncesHistoriqueConducteur(
            @PathVariable Long conducteurId) {
        List<Trajet> trajets = trajetRepository.
                findTrajetsTerminesParAnnonceConducteur(conducteurId);
        return ResponseEntity.ok(trajets);
    }
}
