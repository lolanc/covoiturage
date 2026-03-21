package com.covoiturage.backend.authentification.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.covoiturage.backend.authentification.controller.AuthentificationController;
import com.covoiturage.backend.authentification.filtre.AuthentificationFiltre;
import com.covoiturage.backend.authentification.model.ReponseConnexion;
import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.service.AuthentificationService;
import com.covoiturage.backend.authentification.service.JwtService;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;

@WebMvcTest(controllers = AuthentificationController.class, excludeAutoConfiguration = SecurityAutoConfiguration.class, excludeFilters = {
    @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = AuthentificationFiltre.class) })
class AuthentificationControllerTest {

    @MockitoBean
    private AuthentificationService authentificationService;
    
    @MockBean
    private UtilisateurService utilisateurService;

    @MockitoBean
    private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mappeurObjet;

    // ── /inscrire ────────────────────────────────────────────────────────────

    @Test
    void inscrireUtilisateur_succes_retourne200() throws Exception {
        RequeteInscription requete = new RequeteInscription(
            "Olivier", "Desjardins", "olivier@gmail.com", "test1234",
            "olivier_d");
        ReponseConnexion reponse = new ReponseConnexion("Connexion réussie",
            "tokenJWT");

        doNothing().when(authentificationService).creerCompteUtilisateur(any());
        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(reponse);

        mockMvc.perform(post("/api/auth/inscrire")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isOk());

    }

    @Test
    void testConnecter() throws Exception {
        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(
                new ReponseConnexion("Connexion réussie", "token-test"));

        RequeteConnexion requeteConnexion = new RequeteConnexion(
            "amy.seck@hotmail.com", "test1234");
        mockMvc.perform(post("/api/auth/connexion")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requeteConnexion)))
            .andExpect(status().isOk());
    }

    @Test
    void testDeconnecter() throws Exception {
        mockMvc.perform(post("/api/auth/deconnexion"))
            .andExpect(status().isOk());
    }

    @Test
    void inscrireUtilisateur_succes_setCookie() throws Exception {
        RequeteInscription requete = new RequeteInscription(
            "Olivier", "Desjardins", "olivier@gmail.com", "test1234",
            "olivier_d");
        ReponseConnexion reponse = new ReponseConnexion("Connexion réussie",
            "tokenJWT");

        doNothing().when(authentificationService).creerCompteUtilisateur(any());
        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(reponse);

        mockMvc.perform(post("/api/auth/inscrire")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isOk())
            .andExpect(
                cookie().exists(AuthentificationFiltre.SESSION_COOKIE_NAME))
            .andExpect(cookie()
                .httpOnly(AuthentificationFiltre.SESSION_COOKIE_NAME, true))
            .andExpect(
                cookie().path(AuthentificationFiltre.SESSION_COOKIE_NAME, "/"))
            .andExpect(cookie()
                .value(AuthentificationFiltre.SESSION_COOKIE_NAME, "tokenJWT"));
    }

    @Test
    void inscrireUtilisateur_appelleCreerCompteEtConnecter() throws Exception {
        RequeteInscription requete = new RequeteInscription(
            "Olivier", "Desjardins", "olivier@gmail.com", "test1234",
            "olivier_d");
        ReponseConnexion reponse = new ReponseConnexion("Connexion réussie",
            "tokenJWT");

        doNothing().when(authentificationService).creerCompteUtilisateur(any());
        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(reponse);

        mockMvc.perform(post("/api/auth/inscrire")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isOk());

        verify(authentificationService)
            .creerCompteUtilisateur(any(RequeteInscription.class));
        verify(authentificationService).connecter(any(RequeteConnexion.class));
    }

    @Test
    void inscrireUtilisateur_corpsInvalide_retourne400() throws Exception {
        mockMvc.perform(post("/api/auth/inscrire")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void inscrireUtilisateur_motDePasseTropCourt_retourne400()
        throws Exception {
        RequeteInscription requete = new RequeteInscription(
            "Olivier", "Desjardins", "olivier@gmail.com", "test123",
            "olivier_d");

        mockMvc.perform(post("/api/auth/inscrire")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isBadRequest());
    }

    // ── /connexion ───────────────────────────────────────────────────────────

    @Test
    void connecter_succes_retourne200() throws Exception {
        RequeteConnexion requete = new RequeteConnexion("olivier@gmail.com",
            "test1234");
        ReponseConnexion reponse = new ReponseConnexion("Connexion réussie",
            "tokenJWT");

        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(reponse);

        mockMvc.perform(post("/api/auth/connexion")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value("tokenJWT"))
            .andExpect(jsonPath("$.message").value("Connexion réussie"));
    }

    @Test
    void connecter_succes_setCookie() throws Exception {
        RequeteConnexion requete = new RequeteConnexion("olivier@gmail.com",
            "test1234");
        ReponseConnexion reponse = new ReponseConnexion("Connexion réussie",
            "tokenJWT");

        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(reponse);

        mockMvc.perform(post("/api/auth/connexion")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isOk())
            .andExpect(
                cookie().exists(AuthentificationFiltre.SESSION_COOKIE_NAME))
            .andExpect(cookie()
                .httpOnly(AuthentificationFiltre.SESSION_COOKIE_NAME, true))
            .andExpect(
                cookie().path(AuthentificationFiltre.SESSION_COOKIE_NAME, "/"))
            .andExpect(cookie()
                .value(AuthentificationFiltre.SESSION_COOKIE_NAME, "tokenJWT"));
    }

    @Test
    void connecter_appelleService() throws Exception {
        RequeteConnexion requete = new RequeteConnexion("olivier@gmail.com",
            "test1234");
        ReponseConnexion reponse = new ReponseConnexion("Connexion réussie",
            "tokenJWT");

        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(reponse);

        mockMvc.perform(post("/api/auth/connexion")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isOk());

        verify(authentificationService).connecter(any(RequeteConnexion.class));
    }

    @Test
    void connecter_corpsInvalide_retourne400() throws Exception {
        mockMvc.perform(post("/api/auth/connexion")
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
            .andExpect(status().isBadRequest());
    }

    // ── /deconnexion ─────────────────────────────────────────────────────────

    @Test
    void deconnecter_retourne200() throws Exception {
        mockMvc.perform(post("/api/auth/deconnexion"))
            .andExpect(status().isOk());
    }

    @Test
    void deconnecter_supprimeCookie() throws Exception {
        mockMvc.perform(post("/api/auth/deconnexion"))
            .andExpect(status().isOk())
            .andExpect(
                cookie().exists(AuthentificationFiltre.SESSION_COOKIE_NAME))
            .andExpect(
                cookie().maxAge(AuthentificationFiltre.SESSION_COOKIE_NAME, 0))
            .andExpect(cookie()
                .httpOnly(AuthentificationFiltre.SESSION_COOKIE_NAME, true))
            .andExpect(
                cookie().path(AuthentificationFiltre.SESSION_COOKIE_NAME, "/"));
    }

    @Test
    void deconnecter_nAppellePasLeService() throws Exception {
        mockMvc.perform(post("/api/auth/deconnexion"))
            .andExpect(status().isOk());

        verify(authentificationService, never()).connecter(any());
        verify(authentificationService, never()).creerCompteUtilisateur(any());
    }
}