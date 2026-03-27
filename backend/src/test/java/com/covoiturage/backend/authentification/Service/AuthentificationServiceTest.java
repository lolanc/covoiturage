package com.covoiturage.backend.authentification.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.service.AuthentificationService;
import com.covoiturage.backend.authentification.service.JwtService;
import com.covoiturage.backend.config.SecuriteConfiguration;
import com.covoiturage.backend.exception.CourrielExistantException;
import com.covoiturage.backend.exception.IdentifiantsInvalidesException;
import com.covoiturage.backend.exception.NomUtilisateurExistantException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class AuthentificationServiceTest {

    private static final String HASH_MOT_DE_PASSE = "hashDuMotDePasse";

    @Mock
    private SecuriteConfiguration securiteConfigurationMock;

    @Mock
    private UtilisateurRepository utilisateurRepositoryMock;

    @Mock
    private PasswordEncoder passwordEncoderMock;

    @Mock
    private JwtService jwtServiceMock;

    @InjectMocks
    private AuthentificationService authentificationService;

    private RequeteInscription inscriptionAlbert;

    @BeforeEach
    void setUp() {
        inscriptionAlbert = new RequeteInscription(
            "Albert", "Wade", "albert.wade@gmail.com", "test123", "albert_wade");
    }

    // ── Création de compte ────────────────────────────────────────────────────

    @Test
    void creerCompteUtilisateurSucces() {
        when(utilisateurRepositoryMock.findByEmail(anyString())).thenReturn(null);
        when(utilisateurRepositoryMock.findByNomUtilisateur(anyString())).thenReturn(null);
        when(securiteConfigurationMock.encoderMotDePasse()).thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.encode(anyString())).thenReturn(HASH_MOT_DE_PASSE);

        authentificationService.creerCompteUtilisateur(inscriptionAlbert);

        verify(utilisateurRepositoryMock).save(any(Utilisateur.class));
    }

    @Test
    void creerCompteUtilisateurCourrielExistantLanceException() {
        when(utilisateurRepositoryMock.findByEmail(anyString())).thenReturn(new Utilisateur());

        assertThrows(CourrielExistantException.class,
            () -> authentificationService.creerCompteUtilisateur(inscriptionAlbert));

        verify(utilisateurRepositoryMock).findByEmail(anyString());
    }

    @Test
    void creerCompteUtilisateurNomUtilisateurExistantLanceException() {
        when(utilisateurRepositoryMock.findByEmail(anyString())).thenReturn(null);
        when(utilisateurRepositoryMock.findByNomUtilisateur(anyString())).thenReturn(new Utilisateur());

        assertThrows(NomUtilisateurExistantException.class,
            () -> authentificationService.creerCompteUtilisateur(inscriptionAlbert));

        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(utilisateurRepositoryMock).findByNomUtilisateur(anyString());
    }

    // ── Connexion ─────────────────────────────────────────────────────────────

    @Test
    void connecterUtilisateurInexistantLanceException() {
        when(utilisateurRepositoryMock.findByEmail(anyString())).thenReturn(null);

        assertThrows(IdentifiantsInvalidesException.class, () -> authentificationService.connecter(
            new RequeteConnexion(inscriptionAlbert.getCourriel(), inscriptionAlbert.getMotDePasse())));

        verify(utilisateurRepositoryMock).findByEmail(anyString());
    }

    @Test
    void connecterMotDePasseIncorrectLanceException() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setMotDePasse(HASH_MOT_DE_PASSE);
        when(utilisateurRepositoryMock.findByEmail(anyString())).thenReturn(utilisateur);
        when(securiteConfigurationMock.encoderMotDePasse()).thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.matches(anyString(), anyString())).thenReturn(false);

        assertThrows(IdentifiantsInvalidesException.class, () -> authentificationService.connecter(
            new RequeteConnexion(inscriptionAlbert.getCourriel(), inscriptionAlbert.getMotDePasse())));

        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(passwordEncoderMock).matches(anyString(), anyString());
    }

    @Test
    void connecterSuccesRetourneToken() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setMotDePasse(HASH_MOT_DE_PASSE);
        when(utilisateurRepositoryMock.findByEmail(anyString())).thenReturn(utilisateur);
        when(securiteConfigurationMock.encoderMotDePasse()).thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.matches(anyString(), anyString())).thenReturn(true);
        when(jwtServiceMock.genererToken(anyString())).thenReturn("tokenJWT");

        authentificationService.connecter(
            new RequeteConnexion(inscriptionAlbert.getCourriel(), inscriptionAlbert.getMotDePasse()));

        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(passwordEncoderMock).matches(anyString(), anyString());
        verify(jwtServiceMock).genererToken(inscriptionAlbert.getCourriel());
    }
}
