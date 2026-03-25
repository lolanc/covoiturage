package com.covoiturage.backend.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class DataLoaderTest {

    private static final String MOT_DE_PASSE_ENCODE = "$2a$10$encodeMotDePasse";

    @Mock
    private UtilisateurRepository utilisateurRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private DataLoader dataLoader;

    @BeforeEach
    void setUp() {
        dataLoader = new DataLoader(utilisateurRepository, passwordEncoder);
    }

    @Test
    void run_encodeLeMotDePassePourChaqueUtilisateur() {
        Utilisateur olivier = new Utilisateur(
            "Olivier", "Desjardins", "olivier@gmail.com", "placeholder",
            "olivier");
        Utilisateur rama = new Utilisateur(
            "Ramatoulaye", "Mbaye", "rama@gmail.com", "placeholder", "rama");

        when(utilisateurRepository.findAll())
            .thenReturn(List.of(olivier, rama));
        when(passwordEncoder.encode(anyString()))
            .thenReturn(MOT_DE_PASSE_ENCODE);

        dataLoader.run(null);

        verify(passwordEncoder, times(1)).encode("test123");
        verify(utilisateurRepository, times(2)).save(any(Utilisateur.class));
        assertThat(olivier.getMotDePasse()).isEqualTo(MOT_DE_PASSE_ENCODE);
        assertThat(rama.getMotDePasse()).isEqualTo(MOT_DE_PASSE_ENCODE);
    }

    @Test
    void run_neSauvegardeRienSiAucunUtilisateur() {
        when(utilisateurRepository.findAll()).thenReturn(List.of());
        when(passwordEncoder.encode(anyString()))
            .thenReturn(MOT_DE_PASSE_ENCODE);

        dataLoader.run(null);

        verify(utilisateurRepository).findAll();
        verify(utilisateurRepository, never()).save(any());
    }
}
