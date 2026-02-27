package com.covoiturage.backend.annonce.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.service.AnnonceService;

import jakarta.validation.Valid;

@RestController
public class AnnonceController {

    private AnnonceService annonceService;

    public AnnonceController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    @PostMapping("/annoncer")
    public ResponseEntity<Void> posterUneAnnonce(@Valid @RequestBody Annonce annonce, @RequestParam String prenom,
            @RequestParam String nom) {
        this.annonceService.creerAnnonce(annonce, prenom, nom);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

}