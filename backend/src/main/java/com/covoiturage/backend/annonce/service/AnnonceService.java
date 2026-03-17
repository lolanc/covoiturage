package com.covoiturage.backend.annonce.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.covoiturage.backend.annonce.model.Annonce;
import com.covoiturage.backend.annonce.repository.AnnonceRepository;
import com.covoiturage.backend.exception.ChevauchementTrajetsException;
import com.covoiturage.backend.exception.DatePasseeException;
import com.covoiturage.backend.exception.LieuxIdentiquesException;
import com.covoiturage.backend.reservation.model.Reservation;
import com.covoiturage.backend.reservation.repository.ReservationRepository;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@Service
public class AnnonceService {

    private final UtilisateurService utilisateurService;
    private final AnnonceRepository annonceRepository;
    private final ReservationRepository reservationRepository;

    public AnnonceService(
        AnnonceRepository annonceRepository,
        UtilisateurService utilisateurService,
        ReservationRepository reservationRepository) {
        this.annonceRepository = annonceRepository;
        this.utilisateurService = utilisateurService;
        this.reservationRepository = reservationRepository;
    }

    public void creerAnnonce(Annonce annonce, String prenom, String nom) {

        if (annonce.getLieuDepart()
            .equalsIgnoreCase(annonce.getLieuArrivee())) {
            throw new LieuxIdentiquesException();
        }

        if (annonce.getDateHeureDepart().isBefore(LocalDateTime.now())) {
            throw new DatePasseeException();
        }

        Utilisateur conducteur = utilisateurService
            .rechercherOuCreerUtilisateur(prenom, nom);

        if (!verifierChevauchementTrajets(annonce, conducteur)) {
            throw new ChevauchementTrajetsException();
        }

        annonce.setConducteur(conducteur);
        annonce.setDateHeureCreation(LocalDateTime.now());
        annonce.setNombrePlacesRestantes(annonce.getNombrePlacesTotal());

        annonceRepository.save(annonce);
    }

    private boolean verifierChevauchementTrajets(
        Annonce annonce,
        Utilisateur conducteur) {

        return annonceRepository
            .findByConducteurIdAndDateHeureDepartBetween(
                conducteur.getId(),
                annonce.getDateHeureDepart().minusHours(2),
                annonce.getDateHeureDepart().plusHours(2))
            .isEmpty();
    }

    public List<Annonce> rechercherAnnonces(
        String lieuDepart,
        String lieuArrivee,
        LocalDateTime date) {

        return annonceRepository
            .findByLieuDepartAndLieuArriveeAndDateHeureDepartAfterAndNombrePlacesRestantesGreaterThan(
                lieuDepart,
                lieuArrivee,
                date,
                0);
    }

    public List<Annonce> getAnnoncesDuConducteur(Long conducteurId) {
        return annonceRepository.findByConducteurId(conducteurId);
    }

    public List<Annonce> getAll() {
        return annonceRepository.findAll();
    }

    public Annonce getAnnonceById(Long idAnnonce) {
        return annonceRepository.findById(idAnnonce)
            .orElseThrow(() -> new RuntimeException("Annonce non trouvée"));
    }

    @Transactional
    public void modifierAnnonce(Long idAnnonce, Annonce annonceModifiee) {

        Annonce annonceExistante = annonceRepository.findById(idAnnonce)
            .orElseThrow(() -> new RuntimeException("Annonce introuvable"));

        LocalDateTime dateLimiteModification = annonceExistante
            .getDateHeureDepart()
            .minusHours(72);

        if (LocalDateTime.now().isAfter(dateLimiteModification)) {
            throw new RuntimeException(
                "Modification impossible a moins de 72h du depart");
        }

        if (annonceModifiee.getLieuDepart().equalsIgnoreCase(
            annonceModifiee.getLieuArrivee())) {
            throw new LieuxIdentiquesException();
        }

        if (annonceModifiee.getDateHeureDepart().isBefore(
            LocalDateTime.now())) {
            throw new DatePasseeException();
        }

        int nouveauNombrePlaces = annonceModifiee.getNombrePlacesTotal();

        List<Reservation> reservationsAcceptees =
            reservationRepository
                .findReservationsAccepteesParAnnoncePourReduction(idAnnonce);

        int placesAcceptees = 0;
        for (Reservation reservation : reservationsAcceptees) {
            placesAcceptees += reservation.getNombrePlaces();
        }

        if (placesAcceptees > nouveauNombrePlaces) {

            int placesAAnnuler = placesAcceptees - nouveauNombrePlaces;

            for (Reservation reservation : reservationsAcceptees) {

                if (placesAAnnuler <= 0) {
                    break;
                }

                int placesReservation = reservation.getNombrePlaces();

                if (placesReservation <= placesAAnnuler) {
                    reservation.setStatut("REFUSEE");
                    reservation.setDateHeureDecision(LocalDateTime.now());
                    reservationRepository.save(reservation);

                    placesAAnnuler -= placesReservation;

                } else {
                    reservation.setNombrePlaces(
                        placesReservation - placesAAnnuler);
                    reservationRepository.save(reservation);

                    placesAAnnuler = 0;
                }
            }
        }

        int nouvellesPlacesAcceptees = 0;

        List<Reservation> reservationsApres =
            reservationRepository
                .findReservationsAccepteesParAnnoncePourReduction(idAnnonce);

        for (Reservation reservation : reservationsApres) {
            nouvellesPlacesAcceptees += reservation.getNombrePlaces();
        }

        annonceExistante.setLieuDepart(annonceModifiee.getLieuDepart());
        annonceExistante.setLieuArrivee(annonceModifiee.getLieuArrivee());
        annonceExistante.setDateHeureDepart(
            annonceModifiee.getDateHeureDepart());
        annonceExistante.setPrixParPlace(
            annonceModifiee.getPrixParPlace());
        annonceExistante.setNombrePlacesTotal(nouveauNombrePlaces);
        annonceExistante.setNombrePlacesRestantes(
            nouveauNombrePlaces - nouvellesPlacesAcceptees);
        annonceExistante.setDescription(
            annonceModifiee.getDescription());

        annonceRepository.save(annonceExistante);
    }

    @Transactional
    public void supprimerAnnonce(Long idAnnonce) {

        Annonce annonce = annonceRepository.findById(idAnnonce)
            .orElseThrow(() -> new RuntimeException("Annonce introuvable"));

        List<Reservation> reservations =
            reservationRepository.findByAnnonceId(idAnnonce);

        for (Reservation reservation : reservations) {
            reservation.setStatut("REFUSEE");
            reservation.setDateHeureDecision(LocalDateTime.now());
            reservationRepository.save(reservation);
        }

        reservationRepository.deleteAll(reservations);
        annonceRepository.delete(annonce);
    }
}