package com.covoiturage.backend.annonce.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;

@Service
public class AnnonceService {

    private final AnnonceRepository annonceRepository;

    public AnnonceService(AnnonceRepository annonceRepository) {
        this.annonceRepository = annonceRepository;
    }

    public List<Annonce> rechercherAnnonces(String lieuDepart, String lieuArrivee, LocalDateTime date) {
        return annonceRepository
                .findByLieuDepartAndLieuArriveeAndDateHeureDepartAfterAndNombrePlacesRestantesGreaterThan(
                        lieuDepart, lieuArrivee, date, 0);
    }
    

}