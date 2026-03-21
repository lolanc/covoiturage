package com.covoiturage.backend.authentification.filtre;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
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

    @Mock
    FilterChain filterChainMock;

    @Mock
    JwtService jwtService;

    private AuthentificationFiltre authentificationFiltre;

    @BeforeEach
    void setUp() {
        authentificationFiltre = new AuthentificationFiltre(
            jwtService,
            "http://localhost:4200");
    }

    @Test
    void testRequeteOPTIONS() throws Exception {
        MockHttpServletRequest requete = new MockHttpServletRequest("OPTIONS",
            "/api/test");
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        assertDoesNotThrow(() -> authentificationFiltre.doFilter(
            requete,
            reponse,
            filterChainMock));

        verify(filterChainMock).doFilter(requete, reponse);
    }

    @Test
    void testNeDoitPasFiltrerConnexion() {
        MockHttpServletRequest requete = new MockHttpServletRequest("POST",
            "/api/auth/connexion");
        assertTrue(authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void testNeDoitPasFiltrerInscription() {
        MockHttpServletRequest requete = new MockHttpServletRequest("POST",
            "/api/auth/inscrire");
        assertTrue(authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void testNeDoitPasFiltrerAnnoncesGet() {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET",
            "/api/annonces");
        assertTrue(authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void testDoitFiltrerAnnoncesConducteurGet() {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET",
            "/api/annonces/conducteurs/1");
        assertTrue(!authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void testDoitFiltrerAnnoncePost() {
        MockHttpServletRequest requete = new MockHttpServletRequest("POST",
            "/api/annonces/annoncer");
        assertTrue(!authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void testNeDoitPasFiltrerRechercheAnnonces() {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET",
            "/api/annonces/recherche");
        assertTrue(authentificationFiltre.shouldNotFilter(requete));
    }

    @Test
    void testEnvoyerErrAuthOriginNullEtDeconnexion() throws IOException {
        MockHttpServletRequest requete = new MockHttpServletRequest("POST",
            "/api/auth/deconnexion");
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        authentificationFiltre.envoyerErreurAuth(requete, reponse);

        assertEquals(HttpServletResponse.SC_OK, reponse.getStatus());
    }

    @Test
    void testEnvoyerErrAuthOriginNullEtPasDeconnexion() throws IOException {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET",
            "/api/annonces/rechercher");
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        authentificationFiltre.envoyerErreurAuth(requete, reponse);

        assertEquals(HttpServletResponse.SC_FORBIDDEN, reponse.getStatus());
    }

    @Test
    void testEnvoyerErrAuthOriginNonNull() throws IOException {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET",
            "/api/annonces");
        requete.addHeader("Origin", "http://localhost:4200");
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        authentificationFiltre.envoyerErreurAuth(requete, reponse);
        assertEquals("http://localhost:4200",
            reponse.getHeader("Access-Control-Allow-Origin"));
        assertEquals("true",
            reponse.getHeader("Access-Control-Allow-Credentials"));

    }

    @Test
    void testEnvoyerErrAuthOriginNonAutorise() throws IOException {
        MockHttpServletRequest requete = new MockHttpServletRequest("GET",
            "/api/annonces");
        requete.addHeader("Origin", "http://mauvaiseorigine");
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        authentificationFiltre.envoyerErreurAuth(requete, reponse);
        assertEquals(HttpServletResponse.SC_FORBIDDEN, reponse.getStatus());
        assertEquals(null, reponse.getHeader("Access-Control-Allow-Origin"));
        assertEquals(null,
            reponse.getHeader("Access-Control-Allow-Credentials"));
    }
}
