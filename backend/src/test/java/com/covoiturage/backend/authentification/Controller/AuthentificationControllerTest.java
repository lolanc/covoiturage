package com.covoiturage.backend.authentification.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.Principal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.covoiturage.backend.authentification.filtre.AuthentificationFiltre;
import com.covoiturage.backend.authentification.model.ReponseConnexion;
import com.covoiturage.backend.authentification.model.ReponseUtilisateur;
import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.service.AuthentificationService;
import com.covoiturage.backend.authentification.service.JwtService;
import com.covoiturage.backend.authentification.util.UtilitaireAuthentification;
import com.covoiturage.backend.exception.UtilisateurNonTrouveException;
import com.covoiturage.backend.utilisateur.model.Utilisateur;
import com.covoiturage.backend.utilisateur.service.UtilisateurService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(
    controllers = AuthentificationController.class,
    excludeAutoConfiguration = SecurityAutoConfiguration.class,
    excludeFilters = {
        @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = AuthentificationFiltre.class)
    })
class AuthentificationControllerTest {

    private static final String COURRIEL_OLIVIER = "olivier@gmail.com";
    private static final String COURRIEL_JEAN = "jean.dupont@courriel.com";
    private static final String COURRIEL_INCONNU = "inconnu@gmail.com";
    private static final String MOT_DE_PASSE = "test1234";
    private static final String TOKEN_JWT = "tokenJWT";
    private static final String MESSAGE_CONNEXION = "Connexion réussie";
    private static final String URL_INSCRIRE = "/api/auth/inscrire";
    private static final String URL_CONNEXION = "/api/auth/connexion";
    private static final String URL_DECONNEXION = "/api/auth/deconnexion";

    @MockitoBean
    private AuthentificationService authentificationService;

    @MockitoBean
    private UtilisateurService utilisateurService;

    @MockitoBean
    private JwtService jwtService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mappeurObjet;

    @Mock
    private Principal principal;

    private AuthentificationController controller;
    private Utilisateur utilisateur;

    @BeforeEach
    void setUp() {
        controller = new AuthentificationController(authentificationService, utilisateurService);

        utilisateur = new Utilisateur();
        utilisateur.setId(1L);
        utilisateur.setPrenom("Jean");
        utilisateur.setNom("Dupont");
        utilisateur.setEmail(COURRIEL_JEAN);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private RequeteInscription creerRequeteInscriptionValide() {
        return new RequeteInscription("Olivier", "Desjardins", COURRIEL_OLIVIER, MOT_DE_PASSE, "olivier_d");
    }

    private void configurerMocksInscription() {
        doNothing().when(authentificationService).creerCompteUtilisateur(any());
        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(new ReponseConnexion(MESSAGE_CONNEXION, TOKEN_JWT));
    }

    // ── /inscrire ────────────────────────────────────────────────────────────

    @Test
    void inscrireUtilisateurSuccesRetourne200() throws Exception {
        configurerMocksInscription();

        mockMvc.perform(post(URL_INSCRIRE)
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(creerRequeteInscriptionValide())))
            .andExpect(status().isOk());
    }

    @Test
    void inscrireUtilisateurSuccesSetCookie() throws Exception {
        configurerMocksInscription();

        mockMvc.perform(post(URL_INSCRIRE)
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(creerRequeteInscriptionValide())))
            .andExpect(status().isOk())
            .andExpect(cookie().exists(AuthentificationFiltre.SESSION_COOKIE_NAME))
            .andExpect(cookie().httpOnly(AuthentificationFiltre.SESSION_COOKIE_NAME, true))
            .andExpect(cookie().path(AuthentificationFiltre.SESSION_COOKIE_NAME, "/"))
            .andExpect(cookie().value(AuthentificationFiltre.SESSION_COOKIE_NAME, TOKEN_JWT));
    }

    @Test
    void inscrireUtilisateurAppelleCreerCompteEtConnecter() throws Exception {
        configurerMocksInscription();

        mockMvc.perform(post(URL_INSCRIRE)
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(creerRequeteInscriptionValide())))
            .andExpect(status().isOk());

        verify(authentificationService).creerCompteUtilisateur(any(RequeteInscription.class));
        verify(authentificationService).connecter(any(RequeteConnexion.class));
    }

    @Test
    void inscrireUtilisateurCorpsInvalideRetourne400() throws Exception {
        mockMvc.perform(post(URL_INSCRIRE)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void inscrireUtilisateurMotDePasseTropCourtRetourne400() throws Exception {
        RequeteInscription requete = new RequeteInscription(
            "Olivier", "Desjardins", COURRIEL_OLIVIER, "test123", "olivier_d");

        mockMvc.perform(post(URL_INSCRIRE)
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isBadRequest());
    }

    // ── /connexion ───────────────────────────────────────────────────────────

    @Test
    void connecterSuccesRetourne200() throws Exception {
        RequeteConnexion requete = new RequeteConnexion(COURRIEL_OLIVIER, MOT_DE_PASSE);
        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(new ReponseConnexion(MESSAGE_CONNEXION, TOKEN_JWT));

        mockMvc.perform(post(URL_CONNEXION)
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.token").value(TOKEN_JWT))
            .andExpect(jsonPath("$.message").value(MESSAGE_CONNEXION));
    }

    @Test
    void connecterSuccesSetCookie() throws Exception {
        RequeteConnexion requete = new RequeteConnexion(COURRIEL_OLIVIER, MOT_DE_PASSE);
        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(new ReponseConnexion(MESSAGE_CONNEXION, TOKEN_JWT));

        mockMvc.perform(post(URL_CONNEXION)
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isOk())
            .andExpect(cookie().exists(AuthentificationFiltre.SESSION_COOKIE_NAME))
            .andExpect(cookie().httpOnly(AuthentificationFiltre.SESSION_COOKIE_NAME, true))
            .andExpect(cookie().path(AuthentificationFiltre.SESSION_COOKIE_NAME, "/"))
            .andExpect(cookie().value(AuthentificationFiltre.SESSION_COOKIE_NAME, TOKEN_JWT));
    }

    @Test
    void connecterAppelleService() throws Exception {
        RequeteConnexion requete = new RequeteConnexion(COURRIEL_OLIVIER, MOT_DE_PASSE);
        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(new ReponseConnexion(MESSAGE_CONNEXION, TOKEN_JWT));

        mockMvc.perform(post(URL_CONNEXION)
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requete)))
            .andExpect(status().isOk());

        verify(authentificationService).connecter(any(RequeteConnexion.class));
    }

    @Test
    void connecterCorpsInvalideRetourne400() throws Exception {
        mockMvc.perform(post(URL_CONNEXION)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{}"))
            .andExpect(status().isBadRequest());
    }

    // ── /deconnexion ─────────────────────────────────────────────────────────

    @Test
    void deconnecterRetourne200() throws Exception {
        mockMvc.perform(post(URL_DECONNEXION))
            .andExpect(status().isOk());
    }

    @Test
    void deconnecterSupprimeCookie() throws Exception {
        mockMvc.perform(post(URL_DECONNEXION))
            .andExpect(status().isOk())
            .andExpect(cookie().exists(AuthentificationFiltre.SESSION_COOKIE_NAME))
            .andExpect(cookie().maxAge(AuthentificationFiltre.SESSION_COOKIE_NAME, 0))
            .andExpect(cookie().httpOnly(AuthentificationFiltre.SESSION_COOKIE_NAME, true))
            .andExpect(cookie().path(AuthentificationFiltre.SESSION_COOKIE_NAME, "/"));
    }

    @Test
    void deconnecterNAppellePasLeService() throws Exception {
        mockMvc.perform(post(URL_DECONNEXION))
            .andExpect(status().isOk());

        verify(authentificationService, never()).connecter(any());
        verify(authentificationService, never()).creerCompteUtilisateur(any());
    }

    // ── /me ──────────────────────────────────────────────────────────────────

    @Test
    void getUtilisateurConnecteRetourneCorpsCompletQuandAuthentifie() {
        try (MockedStatic<UtilitaireAuthentification> utilitaire = mockStatic(UtilitaireAuthentification.class)) {
            utilitaire.when(() -> UtilitaireAuthentification.extraireCourrielAuthentifie(principal))
                .thenReturn(COURRIEL_JEAN);
            when(utilisateurService.findByEmail(COURRIEL_JEAN)).thenReturn(utilisateur);

            ResponseEntity<ReponseUtilisateur> reponse = controller.getUtilisateurConnecte(principal);
            ReponseUtilisateur corps = reponse.getBody();

            assertThat(reponse.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(corps).isNotNull();
            assertThat(corps.getId()).isEqualTo(utilisateur.getId());
            assertThat(corps.getPrenom()).isEqualTo(utilisateur.getPrenom());
            assertThat(corps.getNom()).isEqualTo(utilisateur.getNom());
            assertThat(corps.getCourriel()).isEqualTo(utilisateur.getEmail());
        }
    }

    @Test
    void getUtilisateurConnecteLanceForbiddenQuandPrincipalNull() {
        try (MockedStatic<UtilitaireAuthentification> utilitaire = mockStatic(UtilitaireAuthentification.class)) {
            utilitaire.when(() -> UtilitaireAuthentification.extraireCourrielAuthentifie(null))
                .thenThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Utilisateur non authentifie"));

            assertThatThrownBy(() -> controller.getUtilisateurConnecte(null))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Utilisateur non authentifie");
        }
    }

    @Test
    void getUtilisateurConnecteLanceExceptionQuandUtilisateurIntrouvable() {
        try (MockedStatic<UtilitaireAuthentification> utilitaire = mockStatic(UtilitaireAuthentification.class)) {
            utilitaire.when(() -> UtilitaireAuthentification.extraireCourrielAuthentifie(principal))
                .thenReturn(COURRIEL_INCONNU);
            when(utilisateurService.findByEmail(COURRIEL_INCONNU))
                .thenThrow(new UtilisateurNonTrouveException(COURRIEL_INCONNU));

            assertThatThrownBy(() -> controller.getUtilisateurConnecte(principal))
                .isInstanceOf(UtilisateurNonTrouveException.class)
                .hasMessageContaining(COURRIEL_INCONNU);
        }
    }
}
