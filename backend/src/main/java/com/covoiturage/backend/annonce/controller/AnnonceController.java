package com.covoiturage.backend.annonce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.service.AnnonceService;

import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.PathVariable;



@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/annonces")
public class AnnonceController {

    private final AnnonceService annonceService;

    public AnnonceController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }
    @GetMapping
    public ResponseEntity<List<Annonce>> getAllAnnonces(){
        List<Annonce> annonces = annonceService.getAll();
        return ResponseEntity.ok(annonces);
    }

    @PostMapping("/annoncer")
    public ResponseEntity<Void> posterUneAnnonce(@Valid @RequestBody Annonce annonce, @RequestParam String prenom,
            @RequestParam String nom) {
        this.annonceService.creerAnnonce(annonce, prenom, nom);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @GetMapping("/conducteurs/{conducteurId}")
    public ResponseEntity<List<Annonce>> getAnnoncesDuConducteur(@PathVariable Long conducteurId) {
        List<Annonce> annonces = annonceService.getAnnoncesDuConducteur(conducteurId);
        return ResponseEntity.ok(annonces);
    }

    @GetMapping("/recherche")
    public ResponseEntity<List<Annonce>> rechercherAnnonces(
            @RequestParam String lieuDepart,
            @RequestParam String lieuArrivee,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime date) {
        List<Annonce> annonces = annonceService.rechercherAnnonces(lieuDepart, lieuArrivee, date);
        return ResponseEntity.ok(annonces);
    }
     @GetMapping("/{idAnnonce}")
    public ResponseEntity<Annonce> rechercherDetailAnnonce(@PathVariable Long idAnnonce){
        Annonce annonce = annonceService.getAnnonceById(idAnnonce);
        return ResponseEntity.ok(annonce);
    }
}