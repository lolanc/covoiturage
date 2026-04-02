package com.covoiturage.backend.utilisateur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.authentification.model.RequeteModificationProfil;
import com.covoiturage.backend.exception.CourrielExistantException;
import com.covoiturage.backend.exception.NomUtilisateurExistantException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceModifierProfilTest {

    @Mock
    private UtilisateurRepository utilisateurRepositoryMock;

    @InjectMocks
    private UtilisateurService utilisateurService;

    // ========== CONSTANTES ==========

    private static final String COURRIEL_JEAN = "jean.tremblay@gmail.com";
    private static final String COURRIEL_MARIE = "marie.dupont@gmail.com";
    private static final String NOM_UTILISATEUR_JEAN = "jtremblay";
    private static final String NOM_UTILISATEUR_MARIE = "mdupont";

    // ========== UTILITAIRES ==========

    private Utilisateur creerUtilisateur(String prenom, String nom,
            String courriel, String nomUtilisateur) {
        Utilisateur u = new Utilisateur();
        u.setPrenom(prenom);
        u.setNom(nom);
        u.setEmail(courriel);
        u.setNomUtilisateur(nomUtilisateur);
        return u;
    }

    private RequeteModificationProfil creerRequete(String prenom, String nom,
            String courriel, String nomUtilisateur) {
        RequeteModificationProfil requete = new RequeteModificationProfil();
        requete.setPrenom(prenom);
        requete.setNom(nom);
        requete.setCourriel(courriel);
        requete.setNomUtilisateur(nomUtilisateur);
        return requete;
    }

    // ========== TESTS MODIFICATION PROFIL ==========

    @Test
    void modifierProfil_donneesValides_retourneUtilisateurMisAJour() {
        // Arrange
        Utilisateur existant = creerUtilisateur(
            "Jean", "Tremblay", COURRIEL_JEAN, NOM_UTILISATEUR_JEAN);
        RequeteModificationProfil requete = creerRequete(
            "Jean-Pierre", "Tremblay", COURRIEL_JEAN, NOM_UTILISATEUR_JEAN);

        when(utilisateurRepositoryMock.findByEmail(COURRIEL_JEAN))
            .thenReturn(existant);
        when(utilisateurRepositoryMock.save(any(Utilisateur.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Utilisateur result = utilisateurService
            .modifierProfil(COURRIEL_JEAN, requete);

        // Assert
        assertEquals("Jean-Pierre", result.getPrenom());
        verify(utilisateurRepositoryMock).save(existant);
    }

    @Test
    void modifierProfil_nouveauCourrielDisponible_metsAJourCourriel() {
        // Arrange
        Utilisateur existant = creerUtilisateur(
            "Jean", "Tremblay", COURRIEL_JEAN, NOM_UTILISATEUR_JEAN);
        RequeteModificationProfil requete = creerRequete(
            "Jean", "Tremblay", COURRIEL_MARIE, NOM_UTILISATEUR_JEAN);

        when(utilisateurRepositoryMock.findByEmail(COURRIEL_JEAN))
            .thenReturn(existant);
        when(utilisateurRepositoryMock.findByEmail(COURRIEL_MARIE))
            .thenReturn(null);
        when(utilisateurRepositoryMock.save(any(Utilisateur.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Utilisateur result = utilisateurService
            .modifierProfil(COURRIEL_JEAN, requete);

        // Assert
        assertEquals(COURRIEL_MARIE, result.getEmail());
        verify(utilisateurRepositoryMock).save(existant);
    }

    @Test
    void modifierProfil_courrielDejaUtilise_lanceCourrielExistantException() {
        // Arrange
        Utilisateur existant = creerUtilisateur(
            "Jean", "Tremblay", COURRIEL_JEAN, NOM_UTILISATEUR_JEAN);
        Utilisateur autreUtilisateur = creerUtilisateur(
            "Marie", "Dupont", COURRIEL_MARIE, NOM_UTILISATEUR_MARIE);
        RequeteModificationProfil requete = creerRequete(
            "Jean", "Tremblay", COURRIEL_MARIE, NOM_UTILISATEUR_JEAN);

        when(utilisateurRepositoryMock.findByEmail(COURRIEL_JEAN))
            .thenReturn(existant);
        when(utilisateurRepositoryMock.findByEmail(COURRIEL_MARIE))
            .thenReturn(autreUtilisateur);

        // Act & Assert
        assertThrows(CourrielExistantException.class,
            () -> utilisateurService.modifierProfil(COURRIEL_JEAN, requete));
        verify(utilisateurRepositoryMock, never()).save(any());
    }

    @Test
    void modifierProfil_nomUtilisateurDejaUtilise_lanceNomUtilisateurExistantException() {
        // Arrange
        Utilisateur existant = creerUtilisateur(
            "Jean", "Tremblay", COURRIEL_JEAN, NOM_UTILISATEUR_JEAN);
        Utilisateur autreUtilisateur = creerUtilisateur(
            "Marie", "Dupont", COURRIEL_MARIE, NOM_UTILISATEUR_MARIE);
        RequeteModificationProfil requete = creerRequete(
            "Jean", "Tremblay", COURRIEL_JEAN, NOM_UTILISATEUR_MARIE);

        when(utilisateurRepositoryMock.findByEmail(COURRIEL_JEAN))
            .thenReturn(existant);
        when(utilisateurRepositoryMock.findByNomUtilisateur(NOM_UTILISATEUR_MARIE))
            .thenReturn(autreUtilisateur);

        // Act & Assert
        assertThrows(NomUtilisateurExistantException.class,
            () -> utilisateurService.modifierProfil(COURRIEL_JEAN, requete));
        verify(utilisateurRepositoryMock, never()).save(any());
    }

    @Test
    void modifierProfil_memeCourriel_neverifieDoublon() {
        // Arrange
        Utilisateur existant = creerUtilisateur(
            "Jean", "Tremblay", COURRIEL_JEAN, NOM_UTILISATEUR_JEAN);
        RequeteModificationProfil requete = creerRequete(
            "Jean", "Tremblay", COURRIEL_JEAN, NOM_UTILISATEUR_JEAN);

        when(utilisateurRepositoryMock.findByEmail(COURRIEL_JEAN))
            .thenReturn(existant);
        when(utilisateurRepositoryMock.save(any(Utilisateur.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        utilisateurService.modifierProfil(COURRIEL_JEAN, requete);

        // Assert — findByEmail appelé une seule fois (pour charger l'utilisateur)
        verify(utilisateurRepositoryMock).findByEmail(COURRIEL_JEAN);
        verify(utilisateurRepositoryMock, never())
            .findByNomUtilisateur(NOM_UTILISATEUR_JEAN);
    }

    @Test
    void modifierProfil_utilisateurInexistant_lanceRuntimeException() {
        // Arrange
        RequeteModificationProfil requete = creerRequete(
            "Jean", "Tremblay", COURRIEL_JEAN, NOM_UTILISATEUR_JEAN);

        when(utilisateurRepositoryMock.findByEmail(COURRIEL_JEAN))
            .thenReturn(null);

        // Act & Assert
        assertThrows(RuntimeException.class,
            () -> utilisateurService.modifierProfil(COURRIEL_JEAN, requete));
        verify(utilisateurRepositoryMock, never()).save(any());
    }
}