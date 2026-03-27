package com.covoiturage.backend.authentification.filtre;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.covoiturage.backend.authentification.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletResponse;

@ExtendWith(MockitoExtension.class)
class AuthentificationFiltreTest {

    private static final String URL_CONNEXION = "/api/auth/connexion";
    private static final String URL_INSCRIRE = "/api/auth/inscrire";
    private static final String URL_DECONNEXION = "/api/auth/deconnexion";
    private static final String URL_ANNONCES = "/api/annonces";
    private static final String URL_ANNONCES_RECHERCHE = "/api/annonces/recherche";
    private static final String ORIGIN_AUTORISE = "http://localhost:4200";

    @Mock
    FilterChain filterChainMock;

    @Mock
    JwtService jwtService;

    private AuthentificationFiltre authentificationFiltre;

    @BeforeEach
    void setUp() {
        authentificationFiltre = new AuthentificationFiltre(jwtService, ORIGIN_AUTORISE);
    }

    // ── shouldNotFilter ───────────────────────────────────────────────────────

    @Test
    void requeteOPTIONSPasseSansFiltrage() throws Exception {
        MockHttpServletRequest requete = new MockHttpServletRequest("OPTIONS", "/api/test");
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        assertDoesNotThrow(() -> authentificationFiltre.doFilter(requete, reponse, filterChainMock));

        verify(filterChainMock).doFilter(requete, reponse);
    }

    @Test
    void connexionNestPasFiltree() {
        MockHttpServletRequest requete = new MockHttpServletRequest("POST", URL_CONNEXION);
        assertTrue(authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void inscriptionNestPasFiltree() {
        MockHttpServletRequest requete = new MockHttpServletRequest("POST", URL_INSCRIRE);
        assertTrue(authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void annoncesGetNestPasFiltree() {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", URL_ANNONCES);
        assertTrue(authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void rechercheAnnoncesNestPasFiltree() {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", URL_ANNONCES_RECHERCHE);
        assertTrue(authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void annoncesParConducteurEstFiltree() {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", "/api/annonces/conducteurs/1");
        assertFalse(authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void posterAnnonceEstFiltree() {
        MockHttpServletRequest requete = new MockHttpServletRequest("POST", "/api/annonces/annoncer");
        assertFalse(authentificationFiltre.shouldNotFilter(requete));
    }

    // ── envoyerErreurAuth ─────────────────────────────────────────────────────

    @Test
    void erreurAuthSurDeconnexionRetourne200() throws IOException {
        MockHttpServletRequest requete = new MockHttpServletRequest("POST", URL_DECONNEXION);
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        authentificationFiltre.envoyerErreurAuth(requete, reponse);

        assertEquals(HttpServletResponse.SC_OK, reponse.getStatus());
    }

    @Test
    void erreurAuthHorsDeconnexionRetourne403() throws IOException {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", "/api/annonces/rechercher");
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        authentificationFiltre.envoyerErreurAuth(requete, reponse);

        assertEquals(HttpServletResponse.SC_FORBIDDEN, reponse.getStatus());
    }

    @Test
    void erreurAuthAvecOriginAutoriseAjouteEntetes() throws IOException {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", URL_ANNONCES);
        requete.addHeader("Origin", ORIGIN_AUTORISE);
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        authentificationFiltre.envoyerErreurAuth(requete, reponse);

        assertEquals(ORIGIN_AUTORISE, reponse.getHeader("Access-Control-Allow-Origin"));
        assertEquals("true", reponse.getHeader("Access-Control-Allow-Credentials"));
    }

    @Test
    void erreurAuthAvecOriginNonAutoriseLaisseEntetesVides() throws IOException {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", URL_ANNONCES);
        requete.addHeader("Origin", "http://mauvaiseorigine");
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        authentificationFiltre.envoyerErreurAuth(requete, reponse);

        assertEquals(HttpServletResponse.SC_FORBIDDEN, reponse.getStatus());
        assertNull(reponse.getHeader("Access-Control-Allow-Origin"));
        assertNull(reponse.getHeader("Access-Control-Allow-Credentials"));
    }
}
