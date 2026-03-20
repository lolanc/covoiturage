package com.covoiturage.backend.authentification.Controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.covoiturage.backend.authentification.controller.AuthentificationController;
import com.covoiturage.backend.authentification.model.ReponseConnexion;
import com.covoiturage.backend.authentification.model.RequeteConnexion;
import com.covoiturage.backend.authentification.model.RequeteInscription;
import com.covoiturage.backend.authentification.service.AuthentificationService;

@WebMvcTest(AuthentificationController.class)
class AuthentificationControllerTest {

    @MockitoBean
    private AuthentificationService authentificationService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper mappeurObjet;

    @Test
    void testInscrireUtilisateur() throws Exception {
        doNothing().when(authentificationService)
            .creerCompteUtilisateur(any(RequeteInscription.class));
        when(authentificationService.connecter(any(RequeteConnexion.class)))
            .thenReturn(
                new ReponseConnexion("Connexion réussie", "token-test"));

        RequeteInscription requeteInscription = new RequeteInscription("Sarah",
            "Nguyen", "sarah.nguyen@live.ca", "test1234", "sarah");

        mockMvc.perform(post("/api/auth/inscrire")
            .contentType(MediaType.APPLICATION_JSON)
            .content(mappeurObjet.writeValueAsString(requeteInscription)))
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

}
