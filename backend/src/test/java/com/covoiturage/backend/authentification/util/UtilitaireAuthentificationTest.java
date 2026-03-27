package com.covoiturage.backend.authentification.util;

import static org.assertj.core.api.Assertions.assertThat;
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
class UtilitaireAuthentificationTest {

    private static final String COURRIEL_CHARLOTTE = "charlotte.fraise@gmail.com";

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

    // ── Tests avec Principal non nul ──────────────────────────────────────────

    @Test
    void extraireCourrielAuthentifieRetourneCourrielDuPrincipal() {
        Principal principal = () -> COURRIEL_CHARLOTTE;

        String courriel = UtilitaireAuthentification.extraireCourrielAuthentifie(principal);

        assertThat(courriel).isEqualTo(COURRIEL_CHARLOTTE);
    }

    @Test
    void extraireCourrielAvecNomPrincipalNullLanceException() {
        when(principalMock.getName()).thenReturn(null);

        assertThrows(ResponseStatusException.class,
            () -> UtilitaireAuthentification.extraireCourrielAuthentifie(principalMock));
    }

    @Test
    void extraireCourrielAvecNomPrincipalVideLanceException() {
        when(principalMock.getName()).thenReturn("   ");

        assertThrows(ResponseStatusException.class,
            () -> UtilitaireAuthentification.extraireCourrielAuthentifie(principalMock));
    }

    // ── Tests avec Principal null (fallback SecurityContext) ──────────────────

    @Test
    void extraireCourrielSansPrincipalEtAucuneAuthenticationLanceException() {
        when(securityContextMock.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContextMock);

        assertThrows(ResponseStatusException.class,
            () -> UtilitaireAuthentification.extraireCourrielAuthentifie(null));
    }

    @Test
    void extraireCourrielSansPrincipalEtNomAuthenticationNullLanceException() {
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getName()).thenReturn(null);
        SecurityContextHolder.setContext(securityContextMock);

        assertThrows(ResponseStatusException.class,
            () -> UtilitaireAuthentification.extraireCourrielAuthentifie(null));
    }

    @Test
    void extraireCourrielSansPrincipalEtNomAuthenticationVideLanceException() {
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getName()).thenReturn("   ");
        SecurityContextHolder.setContext(securityContextMock);

        assertThrows(ResponseStatusException.class,
            () -> UtilitaireAuthentification.extraireCourrielAuthentifie(null));
    }

    @Test
    void extraireCourrielSansPrincipalEtAuthenticationAnonymeLanceException() {
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getName()).thenReturn("anonymousUser");
        SecurityContextHolder.setContext(securityContextMock);

        assertThrows(ResponseStatusException.class,
            () -> UtilitaireAuthentification.extraireCourrielAuthentifie(null));
    }

    @Test
    void extraireCourrielSansPrincipalEtAuthenticationValideRetourneCourriel() {
        when(securityContextMock.getAuthentication()).thenReturn(authenticationMock);
        when(authenticationMock.getName()).thenReturn(COURRIEL_CHARLOTTE);
        SecurityContextHolder.setContext(securityContextMock);

        String courriel = UtilitaireAuthentification.extraireCourrielAuthentifie(null);

        assertThat(courriel).isEqualTo(COURRIEL_CHARLOTTE);
    }
}
