package com.covoiturage.backend.config;

import com.covoiturage.backend.authentification.filtre.AuthentificationFiltre;
import com.covoiturage.backend.authentification.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.DefaultSecurityFilterChain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecuriteConfigurationTest {

    @InjectMocks
    private SecuriteConfiguration configuration;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthentificationFiltre authentificationFiltre;

    @Mock
    private HttpSecurity httpSecurity;

    @Test
    void doitCreerLeFiltreAuthentification() {
        String origineAutorisee = "http://localhost:4200";
        AuthentificationFiltre filtre = configuration
            .authentificationFiltre(jwtService, origineAutorisee);
        assertNotNull(filtre);
    }

    @Test
    void doitEncoderLeMotDePasse() {
        PasswordEncoder encodeur = configuration.encoderMotDePasse();
        String motDePasse = "monMotDePasse";
        String hash = encodeur.encode(motDePasse);
        assertThat(encodeur.matches(motDePasse, hash)).isTrue();
    }

    @Test
    void doitConfigurerLaChaineDeFiltreSecurite() throws Exception {
        when(httpSecurity.csrf(any())).thenReturn(httpSecurity);
        when(httpSecurity.cors(any())).thenReturn(httpSecurity);
        when(httpSecurity.authorizeHttpRequests(any()))
            .thenReturn(httpSecurity);
        when(httpSecurity.addFilterBefore(any(), any()))
            .thenReturn(httpSecurity);
        DefaultSecurityFilterChain chaineMock = mock(
            DefaultSecurityFilterChain.class);
        when(httpSecurity.build()).thenReturn(chaineMock);

        DefaultSecurityFilterChain chaine = (DefaultSecurityFilterChain) configuration
            .chaineDeFiltreSecurite(httpSecurity, authentificationFiltre);
        assertNotNull(chaine);
    }
}
