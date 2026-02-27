package com.covoiturage.backend.annonce.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.service.AnnonceService;
import org.springframework.web.bind.annotation.CrossOrigin;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/annonces")
public class AnnonceController {

    private final AnnonceService annonceService;

    public AnnonceController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    @GetMapping("/recherche")
    public ResponseEntity<List<Annonce>> rechercherAnnonces(
            @RequestParam String lieuDepart,
            @RequestParam String lieuArrivee,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        List<Annonce> annonces = annonceService.rechercherAnnonces(lieuDepart, lieuArrivee, date);
        return ResponseEntity.ok(annonces);
    }
    
    @GetMapping("/conducteurs/{conducteurId}")
    public ResponseEntity<List<Annonce>> getAnnoncesDuConducteur(@PathVariable Long conducteurId) {
    List<Annonce> annonces = annonceService.getAnnoncesDuConducteur(conducteurId);
    return ResponseEntity.ok(annonces);
}
}