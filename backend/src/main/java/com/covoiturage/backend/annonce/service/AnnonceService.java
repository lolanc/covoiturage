package com.covoiturage.backend.annonce.service;

import java.time.LocalDateTime;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

public class AnnonceService {

    private AnnonceRepository annonceRepository;
    private UtilisateurRepository utilisateurRepository;

    public AnnonceService(AnnonceRepository annonceRepository, UtilisateurRepository utilisateurRepository) {
        this.annonceRepository = annonceRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public String creerAnnonce(Annonce annonce, String prenom, String nom) {
        String messageSucces = "Votre annonce a été créée avec succès !";
        String messageEchec = "Erreur : Vous avez déjà une annonce avec la même date et dont l'heure de départ est prévu dans la même plage horaire !";
        String messageEchecLieu = "Erreur : Le lieu de départ et le lieu d'arrivée ne peuvent pas être les mêmes !";
        Long idConducteur = this.utilisateurRepository.findByPrenomAndNom(prenom, nom).getId();
        LocalDateTime dateHeureDepartDebut = annonce.getDateHeureDepart().minusHours(2);
        LocalDateTime dateHeureDepartFin = annonce.getDateHeureDepart().plusHours(2);

        if (annonce.getLieuDepart().equals(annonce.getLieuArrivee())) {
            return messageEchecLieu;
        } else if (this.annonceRepository
                .findByIdConducteurAndDateHeureDepartBetween(idConducteur, dateHeureDepartDebut, dateHeureDepartFin)
                .isEmpty()) {
            this.annonceRepository.save(annonce);
            return messageSucces;
        }
        return messageEchec;
    }

}