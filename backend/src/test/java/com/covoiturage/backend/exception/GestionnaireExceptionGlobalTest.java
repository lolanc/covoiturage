package com.covoiturage.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.List;

class GestionnaireExceptionGlobalTest {

        private GestionnaireExceptionGlobal gestionnaireExceptionGlobal;

        @BeforeEach
        void setUp() {
                gestionnaireExceptionGlobal = new GestionnaireExceptionGlobal();
        }

        @Test
        void testLieuxIdentiquesExceptionDoitRetournerBadRequest() {
                LieuxIdentiquesException exception = new LieuxIdentiquesException();

                ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                        .gererExceptionLieuxIdentiques(exception);

                assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
                assertNotNull(reponse.getBody());
                assertEquals(
                        "Erreur : Le lieu de départ et le lieu d'arrivée ne peuvent pas être les mêmes !",
                        reponse.getBody().message());
        }

        @Test
        void testChevauchementTrajetsExceptionDoitRetournerConflict() {
                ChevauchementTrajetsException exception = new ChevauchementTrajetsException();

                ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                        .gererExceptionChevauchementTrajets(exception);

                assertEquals(HttpStatus.CONFLICT, reponse.getStatusCode());
                assertNotNull(reponse.getBody());
                assertEquals(
                        "Erreur : Vous avez déjà une annonce avec la même date et dont l'heure de départ est prévu dans la même plage horaire !",
                        reponse.getBody().message());
        }

        @Test
        void testDatePasseeExceptionDoitRetournerBadRequest() {
                DatePasseeException exception = new DatePasseeException();

                ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                        .gererDatePassee(exception);

                assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
                assertNotNull(reponse.getBody());
                assertEquals(
                        "La date et l'heure de départ doivent être dans le futur.",
                        reponse.getBody().message());
        }

        @Test
        void testDatePasseeExceptionAvecMessagePersonnalise() {
                DatePasseeException exception = new DatePasseeException(
                        "Message personnalisé");

                ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                        .gererDatePassee(exception);

                assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
                assertNotNull(reponse.getBody());
                assertEquals("Message personnalisé",
                        reponse.getBody().message());
        }

        @Test
        void testMethodArgumentNotValidExceptionDoitRetournerBadRequest() {
                BindingResult bindingResult = mock(BindingResult.class);
                MethodArgumentNotValidException exception = mock(
                        MethodArgumentNotValidException.class);

                ObjectError error = new ObjectError("test", "Champ invalide");
                when(exception.getBindingResult()).thenReturn(bindingResult);
                when(bindingResult.getAllErrors()).thenReturn(List.of(error));

                ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                        .gererExceptionValidation(exception);

                assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
                assertNotNull(reponse.getBody());
                assertEquals("Champ invalide", reponse.getBody().message());
        }

        @Test
        void testCourrielExistantExceptionDoitRetournerConflict() {
                CourrielExistantException exception = new CourrielExistantException();

                ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                        .gererCourrielExistant(exception);

                assertEquals(HttpStatus.CONFLICT, reponse.getStatusCode());
                assertNotNull(reponse.getBody());
                assertEquals(
                        "Erreur : un utilisateur avec ce courriel existe déjà.",
                        reponse.getBody().message());
        }

        @Test
        void testNomUtilisateurExistantExceptionDoitRetournerConflict() {
                NomUtilisateurExistantException exception = new NomUtilisateurExistantException();

                ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                        .gererNomUtilisateurExistant(exception);

                assertEquals(HttpStatus.CONFLICT, reponse.getStatusCode());
                assertNotNull(reponse.getBody());
                assertEquals(
                        "Erreur : Ce nom d'utilisateur est déjà utilisé.",
                        reponse.getBody().message());
        }

        @Test
        void testTokenInvalideExceptionDoitRetournerBadRequest() {
                TokenInvalideException exception = new TokenInvalideException();

                ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                        .gererTokenInvalide(exception);
                assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
                assertNotNull(reponse.getBody());
                assertEquals(
                        "Erreur: le lien de réinitialisation est invalide ou a expiré. Veuillez demander un nouveau lien.",
                        reponse.getBody().message());
        }

        @Test
        void testConfirmationMotDePasseExceptionDoitRetournerBadRequest() {
                ConfirmationMotDePasseException exception = new ConfirmationMotDePasseException();
                ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                        .gererConfirmationMotDePasse(exception);
                assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
                assertNotNull(reponse.getBody());
                assertEquals(
                        "Erreur: les mots de passe saisis ne correspondent pas.",
                        reponse.getBody().message());
        }

}