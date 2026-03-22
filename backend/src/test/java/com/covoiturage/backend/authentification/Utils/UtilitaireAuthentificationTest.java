package com.covoiturage.backend.authentification.Utils;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.security.Principal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import com.covoiturage.backend.authentification.util.UtilitaireAuthentification;

@ExtendWith(MockitoExtension.class)
public class UtilitaireAuthentificationTest {

    @Mock
    private Authentication authenticationMock;

    @Mock
    private SecurityContext securityContextMock;

    @Mock
    private Principal principalMock;

    @AfterEach
    void nettoyerContexteSecurite() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void testExtraireCourrielAuthentifie() {
        Principal principal = () -> "charlotte.fraise@gmail.com";
        String courriel = UtilitaireAuthentification
            .extraireCourrielAuthentifie(principal);
        assert courriel.equals("charlotte.fraise@gmail.com");
    }

    @Test
    void testExtraireCourrielAvecNomPrincipalNull() {
        when(principalMock.getName()).thenReturn(null);
        assertThrows(ResponseStatusException.class, () -> {
            UtilitaireAuthentification
                .extraireCourrielAuthentifie(principalMock);
        });
    }

    @Test
    void testExtraireCourrielAvecNomPrincipalVide() {
        when(principalMock.getName()).thenReturn("   ");
        assertThrows(ResponseStatusException.class, () -> {
            UtilitaireAuthentification
                .extraireCourrielAuthentifie(principalMock);
        });
    }

    @Test
    void testExtraireCourrielAuthentifieSansPrincipalEtAucuneAuthentication() {
        Principal principal = null;
        when(securityContextMock.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContextMock);

        assertThrows(ResponseStatusException.class, () -> {
            UtilitaireAuthentification
                .extraireCourrielAuthentifie(principal);
        });
    }

    @Test
    void testExtraireCourrielAuthentifieSansPrincipalEtNomAuthenticationNull() {
        Principal principal = null;
        when(securityContextMock.getAuthentication())
            .thenReturn(authenticationMock);
        when(authenticationMock.getName()).thenReturn(null);
        SecurityContextHolder.setContext(securityContextMock);

        assertThrows(ResponseStatusException.class, () -> {
            UtilitaireAuthentification
                .extraireCourrielAuthentifie(principal);
        });
    }

    @Test
    void testExtraireCourrielAuthentifieSansPrincipalEtNomAuthenticationVide() {
        Principal principal = null;
        when(securityContextMock.getAuthentication())
            .thenReturn(authenticationMock);
        when(authenticationMock.getName()).thenReturn("   ");
        SecurityContextHolder.setContext(securityContextMock);

        assertThrows(ResponseStatusException.class, () -> {
            UtilitaireAuthentification
                .extraireCourrielAuthentifie(principal);
        });
    }

    @Test
    void testExtraireCourrielAuthentifieSansPrincipalEtAuthenticationAnonyme() {
        Principal principal = null;
        when(securityContextMock.getAuthentication())
            .thenReturn(authenticationMock);
        when(authenticationMock.getName()).thenReturn("anonymousUser");
        SecurityContextHolder.setContext(securityContextMock);

        assertThrows(ResponseStatusException.class, () -> {
            UtilitaireAuthentification
                .extraireCourrielAuthentifie(principal);
        });
    }

    @Test
    void testExtraireCourrielAuthentifieSansPrincipalEtAuthenticationValide() {
        Principal principal = null;
        when(securityContextMock.getAuthentication())
            .thenReturn(authenticationMock);
        when(authenticationMock.getName())
            .thenReturn("charlotte.fraise@gmail.com");
        SecurityContextHolder.setContext(securityContextMock);

        String courriel = UtilitaireAuthentification
            .extraireCourrielAuthentifie(principal);
        assert courriel.equals("charlotte.fraise@gmail.com");
    }

}
