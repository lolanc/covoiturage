package com.covoiturage.backend.authentification.Service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.covoiturage.backend.authentification.model.Reinitialisation;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.model.RequeteReinitialisationMdp;
import com.covoiturage.backend.authentification.repository.ReinitialisationRepository;
import com.covoiturage.backend.authentification.service.AuthentificationService;
import com.covoiturage.backend.authentification.service.JwtService;
import com.covoiturage.backend.config.SecuriteConfiguration;
import com.covoiturage.backend.exception.ConfirmationMotDePasseException;
import com.covoiturage.backend.exception.CourrielExistantException;
import com.covoiturage.backend.exception.NomUtilisateurExistantException;
import com.covoiturage.backend.exception.TokenInvalideException;
import com.covoiturage.backend.messagerie.service.MessagerieService;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class AuthentificationServiceTest {

    @Mock
    private SecuriteConfiguration securiteConfigurationMock;

    @Mock
    private UtilisateurRepository utilisateurRepositoryMock;

    @Mock
    private ReinitialisationRepository reinitialisationRepositoryMock;

    @Mock
    private MessagerieService messageServiceMock;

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

    @Test
    void testDemanderLienReinitialisationMotDePasse_utilisateurInexistant() {
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(null);

        authentificationService.demanderlienReinitialisation(
            "GoRide.test@test.com");

        verify(utilisateurRepositoryMock).findByEmail(anyString());
    }

    @Test
    void testDemanderLienReinitialisationMotDePasse_utilisateurExistant() {
        Utilisateur utilisateur = new Utilisateur("AnnaTest", "Test",
            "AnnaTest.test@test.com");
        when(utilisateurRepositoryMock.findByEmail(anyString()))
            .thenReturn(utilisateur);
        when(reinitialisationRepositoryMock.save(any(Reinitialisation.class)))
            .thenReturn(new Reinitialisation());

        doNothing().when(messageServiceMock)
            .envoyerEmailReinitialisationMotDePasse(any(Utilisateur.class),
                anyString());

        authentificationService.demanderlienReinitialisation(
            "AnnaTest.test@test.com");
        verify(utilisateurRepositoryMock).findByEmail(anyString());
        verify(reinitialisationRepositoryMock)
            .save(any(Reinitialisation.class));
        verify(messageServiceMock).envoyerEmailReinitialisationMotDePasse(
            any(Utilisateur.class), anyString());
    }

    @Test
    void testReinitialiserMotDePasse_tokenInvalide() {
        RequeteReinitialisationMdp requete = new RequeteReinitialisationMdp(
            "test1234", "test1234");
        when(reinitialisationRepositoryMock.findByToken(anyString()))
            .thenReturn(null);

        assertThrows(TokenInvalideException.class, () -> {
            authentificationService.reinitialiserMotDePasse(
                requete, "tokenInvalide");
        });
        verify(reinitialisationRepositoryMock).findByToken(anyString());
    }

    @Test
    void testReinitialiserMotDePasse_tokenExpire() {
        RequeteReinitialisationMdp requete = new RequeteReinitialisationMdp(
            "test1234", "test1234");
        Reinitialisation reinitialisation = new Reinitialisation();
        reinitialisation.setDateExpiration(LocalDateTime.now().minusMinutes(1));
        when(reinitialisationRepositoryMock.findByToken(anyString()))
            .thenReturn(reinitialisation);

        assertThrows(TokenInvalideException.class, () -> {
            authentificationService.reinitialiserMotDePasse(
                requete, "tokenExpire");
        });
        verify(reinitialisationRepositoryMock).findByToken(anyString());
        verify(reinitialisationRepositoryMock).delete(reinitialisation);
    }

    @Test
    void testReinitialiserMotDePasse_confirmationMotDePasseInvalide() {
        RequeteReinitialisationMdp requete = new RequeteReinitialisationMdp(
            "test1234", "test5678");
        Reinitialisation reinitialisation = new Reinitialisation();
        reinitialisation.setDateExpiration(LocalDateTime.now().plusMinutes(15));
        when(reinitialisationRepositoryMock.findByToken(anyString()))
            .thenReturn(reinitialisation);
        assertThrows(ConfirmationMotDePasseException.class, () -> {
            authentificationService.reinitialiserMotDePasse(
                requete, "tokenValide");
        });
        verify(reinitialisationRepositoryMock).findByToken(anyString());
    }

    @Test
    void testReinitialisationMotDePasse_Succes() {
        RequeteReinitialisationMdp requete = new RequeteReinitialisationMdp(
            "test1234", "test1234");
        Utilisateur utilisateur = new Utilisateur();
        Reinitialisation reinitialisation = new Reinitialisation();
        reinitialisation.setUtilisateur(utilisateur);
        reinitialisation.setDateExpiration(LocalDateTime.now().plusMinutes(15));
        when(reinitialisationRepositoryMock.findByToken(anyString()))
            .thenReturn(reinitialisation);
        when(securiteConfigurationMock.encoderMotDePasse())
            .thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.encode(anyString()))
            .thenReturn("hashDuNouveauMotDePasse");

        authentificationService.reinitialiserMotDePasse(
            requete, "tokenValide");

        verify(reinitialisationRepositoryMock).findByToken(anyString());
        verify(securiteConfigurationMock.encoderMotDePasse())
            .encode(requete.getMotDePasse());
        verify(utilisateurRepositoryMock).save(utilisateur);
        verify(reinitialisationRepositoryMock).delete(reinitialisation);
    }

}
