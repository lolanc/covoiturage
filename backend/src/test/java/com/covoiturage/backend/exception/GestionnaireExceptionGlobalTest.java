package com.covoiturage.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GestionnaireExceptionGlobalTest {

    private static final String MSG_LIEUX_IDENTIQUES = "Erreur : Le lieu de départ et le lieu d'arrivée ne peuvent pas être les mêmes !";
    private static final String MSG_CHEVAUCHEMENT = "Erreur : Vous avez déjà une annonce avec la même date et dont l'heure de départ est prévu dans la même plage horaire !";
    private static final String MSG_DATE_PASSEE = "La date et l'heure de départ doivent être dans le futur.";
    private static final String MSG_PERSONNALISE = "Message personnalisé";
    private static final String MSG_COURRIEL_EXISTANT = "Erreur : un utilisateur avec ce courriel existe déjà.";
    private static final String MSG_NOM_UTILISATEUR_EXISTANT = "Erreur : Ce nom d'utilisateur est déjà utilisé.";
    private static final String MSG_IDENTIFIANTS_INVALIDES = "Courriel ou mot de passe invalide";
    private static final String EMAIL_INCONNU = "inconnu@test.com";

    private GestionnaireExceptionGlobal gestionnaire;

    @BeforeEach
    void setUp() {
        gestionnaire = new GestionnaireExceptionGlobal();
    }

    @Test
    void lieuxIdentiquesRetourneBadRequest() {
        ResponseEntity<ErreurReponse> reponse = gestionnaire
            .gererExceptionLieuxIdentiques(new LieuxIdentiquesException());

        assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
        assertNotNull(reponse.getBody());
        assertEquals(MSG_LIEUX_IDENTIQUES, reponse.getBody().message());
    }

    @Test
    void chevauchementTrajetsRetourneConflict() {
        ResponseEntity<ErreurReponse> reponse = gestionnaire
            .gererExceptionChevauchementTrajets(new ChevauchementTrajetsException());

        assertEquals(HttpStatus.CONFLICT, reponse.getStatusCode());
        assertNotNull(reponse.getBody());
        assertEquals(MSG_CHEVAUCHEMENT, reponse.getBody().message());
    }

    @Test
    void datePasseeRetourneBadRequest() {
        ResponseEntity<ErreurReponse> reponse = gestionnaire.gererDatePassee(new DatePasseeException());

        assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
        assertNotNull(reponse.getBody());
        assertEquals(MSG_DATE_PASSEE, reponse.getBody().message());
    }

    @Test
    void datePasseeAvecMessagePersonnaliseRetourneMessagePersonnalise() {
        ResponseEntity<ErreurReponse> reponse = gestionnaire
            .gererDatePassee(new DatePasseeException(MSG_PERSONNALISE));

        assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
        assertEquals(MSG_PERSONNALISE, reponse.getBody().message());
    }

    @Test
    void validationInvalideRetourneBadRequest() {
        BindingResult bindingResult = mock(BindingResult.class);
        MethodArgumentNotValidException exception = mock(MethodArgumentNotValidException.class);
        when(exception.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(List.of(new ObjectError("test", "Champ invalide")));

        ResponseEntity<ErreurReponse> reponse = gestionnaire.gererExceptionValidation(exception);

        assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
        assertEquals("Champ invalide", reponse.getBody().message());
    }

    @Test
    void courrielExistantRetourneConflict() {
        ResponseEntity<ErreurReponse> reponse = gestionnaire
            .gererCourrielExistant(new CourrielExistantException());

        assertEquals(HttpStatus.CONFLICT, reponse.getStatusCode());
        assertNotNull(reponse.getBody());
        assertEquals(MSG_COURRIEL_EXISTANT, reponse.getBody().message());
    }

    @Test
    void nomUtilisateurExistantRetourneConflict() {
        ResponseEntity<ErreurReponse> reponse = gestionnaire
            .gererNomUtilisateurExistant(new NomUtilisateurExistantException());

        assertEquals(HttpStatus.CONFLICT, reponse.getStatusCode());
        assertNotNull(reponse.getBody());
        assertEquals(MSG_NOM_UTILISATEUR_EXISTANT, reponse.getBody().message());
    }

    @Test
    void identifiantsInvalidesRetourneUnauthorized() {
        ResponseEntity<ErreurReponse> reponse = gestionnaire
            .gererIdentifiantsInvalides(new IdentifiantsInvalidesException());

        assertEquals(HttpStatus.UNAUTHORIZED, reponse.getStatusCode());
        assertNotNull(reponse.getBody());
        assertEquals(MSG_IDENTIFIANTS_INVALIDES, reponse.getBody().message());
    }

    @Test
    void utilisateurNonTrouveRetourneNotFound() {
        ResponseEntity<ErreurReponse> reponse = gestionnaire
            .gererUtilisateurNonTrouve(new UtilisateurNonTrouveException(EMAIL_INCONNU));

        assertEquals(HttpStatus.NOT_FOUND, reponse.getStatusCode());
        assertNotNull(reponse.getBody());
        assertNotNull(reponse.getBody().message());
    }
}
