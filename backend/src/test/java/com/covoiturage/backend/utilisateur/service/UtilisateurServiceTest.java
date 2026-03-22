package com.covoiturage.backend.utilisateur.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class UtilisateurServiceTest {

    @Mock
    private UtilisateurRepository utilisateurRepositoryMock;

    @InjectMocks
    private UtilisateurService utilisateurService;

    // ========== CONSTANTES ==========
    private static final String PRENOM_OLIVIER = "Olivier";
    private static final String NOM_DESJARDINS = "Desjardins";
    private static final String EMAIL_OLIVIER = "olivier.desjardins@gmail.com";
    private static final String PRENOM_MARIE = "Marie";
    private static final String NOM_DUBOIS = "Dubois";
    private static final String EMAIL_MARIE = "marie.dubois@gmail.com";
    private static final String PRENOM_JEAN = "Jean";
    private static final String NOM_TREMBLAY = "Tremblay";
    private static final String EMAIL_JEAN = "jean.tremblay@gmail.com";
    private static final Long ID_TEST = 42L;

    // ========== TESTS GETTERS/SETTERS ==========

    @Test
    void testSetId() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(ID_TEST);
        assertEquals(ID_TEST, utilisateur.getId());
    }

    @Test
    void testSetNom() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(NOM_TREMBLAY);
        assertEquals(NOM_TREMBLAY, utilisateur.getNom());
    }

    @Test
    void testSetPrenom() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setPrenom(PRENOM_JEAN);
        assertEquals(PRENOM_JEAN, utilisateur.getPrenom());
    }

    @Test
    void testSetEmail() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(EMAIL_JEAN);
        assertEquals(EMAIL_JEAN, utilisateur.getEmail());
    }
      @Test
    void findByEmail_utilisateurExiste_retourneUtilisateur() {
        // Arrange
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
    void findByEmail_utilisateurInexistant_lanceException() {
       
        String email = "inexistant@email.com";

        when(utilisateurRepositoryMock.findByEmail(email)).thenReturn(null);

       
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                utilisateurService.findByEmail(email)
        );

        assertTrue(exception.getMessage().contains(email));
        verify(utilisateurRepositoryMock).findByEmail(email);
    }
}