package com.covoiturage.backend.annonce.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.service.AnnonceService;
import com.covoiturage.backend.authentification.util.UtilitaireAuthentification;

import jakarta.validation.Valid;
import java.security.Principal;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/annonces")
public class AnnonceController {

    private final AnnonceService annonceService;

    /**
     * Constructeur du contrôleur Annonce.
     *
     * @param annonceService service de gestion des annonces
     */
    public AnnonceController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    /**
     * Récupère la liste de toutes les annonces disponibles.
     *
     * @return réponse HTTP 200 contenant la liste des annonces
     */
    @GetMapping
    public ResponseEntity<List<Annonce>> getAllAnnonces() {
        List<Annonce> annonces = annonceService.getFutureAnnonces();
        return ResponseEntity.ok(annonces);
    }

    /**
     * Vérifie si une annonce est passée (date dépassée).
     *
     * @param annonceId l'identifiant de l'annonce
     * @return true si la date est passée
     */
    @GetMapping("/{annonceId}/est-passee")
    public ResponseEntity<Boolean> annonceEstPassee(
        @PathVariable
        Long annonceId) {
        try {
            Annonce annonce = annonceService.getAnnonceById(annonceId);
            boolean estPassee = annonce
                .getDateHeureDepart()
                .isBefore(LocalDateTime.now());

            return ResponseEntity.ok(estPassee);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Publie une nouvelle annonce pour un conducteur
     *
     * @param annonce annonce à créer
     * @return réponse HTTP 201 si la création est réussie
     */
    @PostMapping("/annoncer")
    public ResponseEntity<Void> posterUneAnnonce(
        @Valid @RequestBody
        Annonce annonce,
        Principal principal) {
        String courrielConducteur = UtilitaireAuthentification
            .extraireCourrielAuthentifie(principal);
        this.annonceService.creerAnnonce(annonce, courrielConducteur);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    /**
     * Récupère toutes les annonces publiées par un conducteur donné.
     *
     * @param conducteurId identifiant du conducteur
     * @return réponse HTTP 200 contenant les annonces du conducteur
     */
    @GetMapping("/conducteurs/{conducteurId}")
    public ResponseEntity<List<Annonce>> getAnnoncesDuConducteur(
        @PathVariable
        Long conducteurId) {
        List<Annonce> annonces = annonceService
            .getAnnoncesDuConducteur(conducteurId);
        return ResponseEntity.ok(annonces);
    }

    /**
     * Recherche des annonces selon un lieu de départ, un lieu d'arrivée et une
     * date de départ.
     *
     * @param lieuDepart  lieu de départ recherché
     * @param lieuArrivee lieu d'arrivée recherché
     * @param date        date et heure de départ recherchées
     * @return réponse HTTP 200 contenant les annonces correspondantes
     */
    @GetMapping("/recherche")
    public List<Annonce> rechercherAnnonces(
        @RequestParam(value = "depart", required = false)
        String depart,
        @RequestParam(value = "lieuDepart", required = false)
        String lieuDepart,
        @RequestParam(value = "arrivee", required = false)
        String arrivee,
        @RequestParam(value = "lieuArrivee", required = false)
        String lieuArrivee,
        @RequestParam
        String date) {

        String dep = depart != null ? depart : lieuDepart;
        String arr = arrivee != null ? arrivee : lieuArrivee;

        String datePropre = date.contains("T") ? date.split("T")[0] : date;
        LocalDate localDate = LocalDate.parse(datePropre);

        return annonceService.rechercherAnnonces(dep, arr, localDate);
    }

    /**
     * Récupère le détail d'une annonce par son identifiant.
     *
     * @param idAnnonce identifiant de l'annonce
     * @return réponse HTTP 200 contenant l'annonce
     */
    @GetMapping("/{idAnnonce}")
    public ResponseEntity<Annonce> rechercherDetailAnnonce(
        @PathVariable
        Long idAnnonce) {
        Annonce annonce = annonceService.getAnnonceById(idAnnonce);
        return ResponseEntity.ok(annonce);
    }

    /**
     * Récupère les annonces actives d'un conducteur.
     *
     * @param conducteurId identifiant du conducteur
     * @return réponse HTTP 200 contenant les annonces actives
     */
    @GetMapping("/conducteurs/{conducteurId}/actives")
    public ResponseEntity<List<Annonce>> getAnnoncesActivesDuConducteur(
        @PathVariable
        Long conducteurId) {
        List<Annonce> annonces = annonceService
            .getAnnoncesActivesDuConducteur(conducteurId);
        return ResponseEntity.ok(annonces);
    }

    /**
     * Modifie une annonce existante.
     *
     * @param idAnnonce       identifiant de l'annonce à modifier
     * @param annonceModifiee nouvelles données de l'annonce
     * @return réponse HTTP 200 si la modification est réussie
     */
    @PutMapping("/{idAnnonce}")
    public ResponseEntity<?> modifierAnnonce(
        @PathVariable
        Long idAnnonce,
        @Valid @RequestBody
        Annonce annonceModifiee) {
        annonceService.modifierAnnonce(idAnnonce, annonceModifiee);
        return ResponseEntity.ok().build();
    }

    /**
     * Supprime une annonce existante.
     *
     * @param idAnnonce identifiant de l'annonce à supprimer
     * @return réponse HTTP 204 si la suppression est réussie
     */
    @DeleteMapping("/{idAnnonce}")
    public ResponseEntity<Void> supprimerAnnonce(
        @PathVariable
        Long idAnnonce) {
        annonceService.supprimerAnnonce(idAnnonce);
        return ResponseEntity.noContent().build();
    }
}  
