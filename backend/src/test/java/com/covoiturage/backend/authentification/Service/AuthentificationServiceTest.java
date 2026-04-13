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
import com.covoiturage.backend.authentification.model.ReponseConnexion;
import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.model.RequeteReinitialisationMdp;
import com.covoiturage.backend.authentification.repository.ReinitialisationRepository;
import com.covoiturage.backend.authentification.service.AuthentificationService;
import com.covoiturage.backend.authentification.service.JwtService;
import com.covoiturage.backend.config.SecuriteConfiguration;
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

    @Mock
    private JwtService jwtServiceMock;

    @InjectMocks
    private AuthentificationService authentificationService;

    private RequeteInscription inscriptionAlbert;
    private RequeteConnexion requeteConnexion;

    @BeforeEach
    void setUp() {
        inscriptionAlbert = new RequeteInscription(
                "Albert", "Wade", "albert.wade@gmail.com", "test123", "albert_wade");

        requeteConnexion = new RequeteConnexion(
                inscriptionAlbert.getCourriel(),
                inscriptionAlbert.getMotDePasse());
    }

    @Test
    void creerCompteUtilisateur_succes() {
        when(utilisateurRepositoryMock.findByEmail(anyString())).thenReturn(null);
        when(utilisateurRepositoryMock.findByNomUtilisateur(anyString())).thenReturn(null);
        when(securiteConfigurationMock.encoderMotDePasse()).thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.encode(anyString())).thenReturn("hash");

        authentificationService.creerCompteUtilisateur(inscriptionAlbert);

        verify(utilisateurRepositoryMock).save(any(Utilisateur.class));
    }

    @Test
    void creerCompteUtilisateur_courrielExistant() {
        when(utilisateurRepositoryMock.findByEmail(anyString()))
                .thenReturn(new Utilisateur());

        assertThrows(CourrielExistantException.class,
                () -> authentificationService.creerCompteUtilisateur(inscriptionAlbert));
    }

    @Test
    void creerCompteUtilisateur_nomUtilisateurExistant() {
        when(utilisateurRepositoryMock.findByEmail(anyString())).thenReturn(null);
        when(utilisateurRepositoryMock.findByNomUtilisateur(anyString()))
                .thenReturn(new Utilisateur());

        assertThrows(NomUtilisateurExistantException.class,
                () -> authentificationService.creerCompteUtilisateur(inscriptionAlbert));
    }

    @Test
    void connecter_succes() {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail("test@test.com");
        utilisateur.setMotDePasse("hash");

        when(utilisateurRepositoryMock.findByEmailOrNomUtilisateur(anyString(), anyString()))
                .thenReturn(utilisateur);
        when(securiteConfigurationMock.encoderMotDePasse()).thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.matches(anyString(), anyString())).thenReturn(true);
        when(jwtServiceMock.genererToken(anyString())).thenReturn("token");

        ReponseConnexion reponse = authentificationService.connecter(requeteConnexion);

        verify(jwtServiceMock).genererToken(anyString());
        assert reponse.getToken().equals("token");
    }

    @Test
    void connecter_utilisateurInexistant() {
        when(utilisateurRepositoryMock.findByEmailOrNomUtilisateur(anyString(), anyString()))
                .thenReturn(null);

        assertThrows(RuntimeException.class,
                () -> authentificationService.connecter(requeteConnexion));
    }

    @Test
    void demanderLienReinitialisation_succes() {
        Utilisateur utilisateur = new Utilisateur();
        when(utilisateurRepositoryMock.findByEmail(anyString())).thenReturn(utilisateur);
        when(reinitialisationRepositoryMock.save(any())).thenReturn(new Reinitialisation());

        doNothing().when(messageServiceMock)
                .envoyerEmailReinitialisationMotDePasse(any(), anyString());

        authentificationService.demanderlienReinitialisation("test@test.com");

        verify(messageServiceMock)
                .envoyerEmailReinitialisationMotDePasse(any(), anyString());
    }

    @Test
    void reinitialiserMotDePasse_tokenInvalide() {
        when(reinitialisationRepositoryMock.findByToken(anyString()))
                .thenReturn(null);

        assertThrows(TokenInvalideException.class,
                () -> authentificationService.reinitialiserMotDePasse(
                        new RequeteReinitialisationMdp("a", "a"), "token"));
    }

    @Test
    void reinitialiserMotDePasse_succes() {
        Utilisateur utilisateur = new Utilisateur();
        Reinitialisation reinit = new Reinitialisation();
        reinit.setUtilisateur(utilisateur);
        reinit.setDateExpiration(LocalDateTime.now().plusMinutes(10));

        when(reinitialisationRepositoryMock.findByToken(anyString()))
                .thenReturn(reinit);
        when(securiteConfigurationMock.encoderMotDePasse()).thenReturn(passwordEncoderMock);
        when(passwordEncoderMock.encode(anyString())).thenReturn("hash");

        authentificationService.reinitialiserMotDePasse(
                new RequeteReinitialisationMdp("123", "123"), "token");

        verify(utilisateurRepositoryMock).save(utilisateur);
        verify(reinitialisationRepositoryMock).delete(reinit);
    }

}