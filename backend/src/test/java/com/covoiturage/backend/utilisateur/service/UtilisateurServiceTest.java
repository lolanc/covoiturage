package com.covoiturage.backend.utilisateur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.exception.UtilisateurNonTrouveException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    private static final String PRENOM_JEAN = "Jean";
    private static final String NOM_TREMBLAY = "Tremblay";
    private static final String EMAIL_JEAN = "jean.tremblay@gmail.com";
    private static final Long ID_TEST = 42L;

    @Mock
    private UtilisateurRepository utilisateurRepositoryMock;

    @InjectMocks
    private UtilisateurService utilisateurService;

    // ── Tests getters/setters Utilisateur ─────────────────────────────────────

    @Test
    void setIdMetsAJourId() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(ID_TEST);
        assertEquals(ID_TEST, utilisateur.getId());
    }

    @Test
    void setNomMetsAJourNom() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(NOM_TREMBLAY);
        assertEquals(NOM_TREMBLAY, utilisateur.getNom());
    }

    @Test
    void setPrenomMetsAJourPrenom() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom(PRENOM_JEAN);
        assertEquals(PRENOM_JEAN, utilisateur.getPrenom());
    }

    @Test
    void setEmailMetsAJourEmail() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(EMAIL_JEAN);
        assertEquals(EMAIL_JEAN, utilisateur.getEmail());
    }

    // ── Tests findByEmail ─────────────────────────────────────────────────────

    @Test
    void findByEmailUtilisateurExisteRetourneUtilisateur() {
        String email = "test@email.com";
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(email);
        when(utilisateurRepositoryMock.findByEmail(email)).thenReturn(utilisateur);

        Utilisateur result = utilisateurService.findByEmail(email);

        assertNotNull(result);
        assertEquals(email, result.getEmail());
        verify(utilisateurRepositoryMock).findByEmail(email);
    }

    @Test
    void findByEmailUtilisateurInexistantLanceException() {
        String email = "inexistant@email.com";
        when(utilisateurRepositoryMock.findByEmail(email)).thenReturn(null);

        UtilisateurNonTrouveException exception = assertThrows(UtilisateurNonTrouveException.class,
            () -> utilisateurService.findByEmail(email));

        assertTrue(exception.getMessage().contains(email));
        verify(utilisateurRepositoryMock).findByEmail(email);
    }
}
