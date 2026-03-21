package com.covoiturage.backend.authentification.Service;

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

import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.service.AuthentificationService;
import com.covoiturage.backend.authentification.service.JwtService;
import com.covoiturage.backend.config.SecuriteConfiguration;
import com.covoiturage.backend.exception.CourrielExistantException;
import com.covoiturage.backend.exception.NomUtilisateurExistantException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class AuthentificationServiceTest {

    @Mock
    private SecuriteConfiguration securiteConfigurationMock;

    @Mock
    private UtilisateurRepository utilisateurRepositoryMock;

    @Mock
    private PasswordEncoder passwordEncoderMock;

    private RequeteInscription inscriptionAlbert;
    @Mock
    private JwtService jwtServiceMock;

    @InjectMocks
    private AuthentificationService authentificationService;

    @BeforeEach
    void setUp() {
        inscriptionAlbert = new RequeteInscription(
            "Albert",
            "Wade", "albert.wade@gmail.com", "test123", "albert_wade");
    }

    @Test
    void creerCompteUtilisateur_succes() {
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(null);
        when(utilisateurRepositoryMock.findByNomUtilisateur(anyString()))
            .thenReturn(null);
        when(securiteConfigurationMock.encoderMotDePasse())
            .thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.encode(anyString()))
            .thenReturn("hashDuMotDePasse");

        authentificationService.creerCompteUtilisateur(inscriptionAlbert);

        verify(utilisateurRepositoryMock).save(any(Utilisateur.class));
    }

    @Test
    void creerCompteUtilisateur_courrielExistant() {
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(new Utilisateur());

        assertThrows(CourrielExistantException.class, () -> {
            authentificationService.creerCompteUtilisateur(inscriptionAlbert);
        });
        verify(utilisateurRepositoryMock).findByEmail(anyString());

    }

    @Test
    void creerCompteUtilisateur_nomUtilisateurExistant() {
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(null);
        when(utilisateurRepositoryMock.findByNomUtilisateur(anyString()))
            .thenReturn(new Utilisateur());

        assertThrows(NomUtilisateurExistantException.class, () -> {
            authentificationService.creerCompteUtilisateur(inscriptionAlbert);
        });
        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(utilisateurRepositoryMock).findByNomUtilisateur(anyString());
    }

    @Test
    void connecter_utilisateurInexistant() {
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            authentificationService.connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));
        });
        verify(utilisateurRepositoryMock).findByEmail(anyString());
    }

    @Test
    void connecter_motDePasseIncorrect() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setMotDePasse("hashDuMotDePasse");
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(utilisateur);
        when(securiteConfigurationMock.encoderMotDePasse())
            .thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.matches(anyString(), anyString()))
            .thenReturn(false);

        assertThrows(RuntimeException.class, () -> {
            authentificationService.connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));
        });
        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(passwordEncoderMock).matches(anyString(), anyString());
    }

    @Test
    void connecter_succes() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setMotDePasse("hashDuMotDePasse");
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(utilisateur);
        when(securiteConfigurationMock.encoderMotDePasse())
            .thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.matches(anyString(), anyString()))
            .thenReturn(true);
        when(jwtServiceMock.genererToken(anyString()))
            .thenReturn("tokenJWT");

        com.covoiturage.backend.authentification.model.ReponseConnexion reponse = authentificationService
            .connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));

        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(passwordEncoderMock).matches(anyString(), anyString());
        verify(jwtServiceMock).genererToken(inscriptionAlbert.getCourriel());
    }

    @Test
    void connecter_tokenJWT() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setMotDePasse("hashDuMotDePasse");
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(utilisateur);
        when(securiteConfigurationMock.encoderMotDePasse())
            .thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.matches(anyString(), anyString()))
            .thenReturn(true);
        when(jwtServiceMock.genererToken(anyString()))
            .thenReturn("tokenJWT");

        com.covoiturage.backend.authentification.model.ReponseConnexion reponse = authentificationService
            .connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));

        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(passwordEncoderMock).matches(anyString(), anyString());
        verify(jwtServiceMock).genererToken(inscriptionAlbert.getCourriel());
    }

    @Test
    void connecter_messageSucces() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setMotDePasse("hashDuMotDePasse");
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(utilisateur);
        when(securiteConfigurationMock.encoderMotDePasse())
            .thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.matches(anyString(), anyString()))
            .thenReturn(true);
        when(jwtServiceMock.genererToken(anyString()))
            .thenReturn("tokenJWT");

        com.covoiturage.backend.authentification.model.ReponseConnexion reponse = authentificationService
            .connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));

        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(passwordEncoderMock).matches(anyString(), anyString());
        verify(jwtServiceMock).genererToken(inscriptionAlbert.getCourriel());
    }

    @Test
    void connecter_messageEchec() {
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            authentificationService.connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));
        });
        verify(utilisateurRepositoryMock).findByEmail(anyString());
    }

    @Test
    void connecter_messageEchecMotDePasse() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setMotDePasse("hashDuMotDePasse");
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(utilisateur);
        when(securiteConfigurationMock.encoderMotDePasse())
            .thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.matches(anyString(), anyString()))
            .thenReturn(false);

        assertThrows(RuntimeException.class, () -> {
            authentificationService.connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));
        });
        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(passwordEncoderMock).matches(anyString(), anyString());
    }

    @Test
    void connecter_messageEchecUtilisateurInexistant() {
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            authentificationService.connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));
        });
        verify(utilisateurRepositoryMock).findByEmail(anyString());
    }

    @Test
    void connecter_messageEchecMotDePasseIncorrect() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setMotDePasse("hashDuMotDePasse");
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(utilisateur);
        when(securiteConfigurationMock.encoderMotDePasse())
            .thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.matches(anyString(), anyString()))
            .thenReturn(false);

        assertThrows(RuntimeException.class, () -> {
            authentificationService.connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));
        });
        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(passwordEncoderMock).matches(anyString(), anyString());
    }

    @Test
    void connecter_messageEchecUtilisateurInexistantMotDePasseIncorrect() {
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(null);

        assertThrows(RuntimeException.class, () -> {
            authentificationService.connecter(
                new com.covoiturage.backend.authentification.model.RequeteConnexion(
                    inscriptionAlbert.getCourriel(),
                    inscriptionAlbert.getMotDePasse()));
        });
        verify(utilisateurRepositoryMock).findByEmail(anyString());
    }

}
