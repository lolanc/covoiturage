package com.covoiturage.backend.authentification.Service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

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

}
