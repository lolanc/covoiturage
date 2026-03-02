package com.covoiturage.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class GestionnaireExceptionGlobalTest {

    private GestionnaireExceptionGlobal gestionnaireExceptionGlobal;

    /**
     * Initialise une nouvelle instance du gestionnaire d'exceptions avant chaque
     * test.
     */
    @BeforeEach
    void setUp() {
        gestionnaireExceptionGlobal = new GestionnaireExceptionGlobal();
    }

    /**
     * Vérifie que la gestion d'une exception de lieux identiques retourne le statut
     * HTTP 400 (Bad Request) avec le message attendu.
     */
    @Test
    void testLieuxIdentiquesException_DoitRetournerBadRequest() {
        LieuxIdentiquesException exception = new LieuxIdentiquesException();

        ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal.gererExceptionLieuxIdentiques(exception);

        assertEquals(HttpStatus.BAD_REQUEST, reponse.getStatusCode());
        assertNotNull(reponse.getBody());
        assertEquals("Erreur : Le lieu de départ et le lieu d'arrivée ne " +
                "peuvent pas être les mêmes !",
                reponse.getBody().message());
    }

    /**
     * Vérifie que la gestion d'une exception de chevauchement de trajets retourne
     * le statut HTTP 409 (Conflict) avec le message attendu.
     */
    @Test
    void testChevauchementTrajetsException_DoitRetournerConflict() {
        ChevauchementTrajetsException exception = new ChevauchementTrajetsException();

        ResponseEntity<ErreurReponse> reponse = gestionnaireExceptionGlobal
                .gererExceptionChevauchementTrajets(exception);

        assertEquals(HttpStatus.CONFLICT, reponse.getStatusCode());
        assertNotNull(reponse.getBody());
        assertEquals(
                "Erreur : Vous avez déjà une annonce avec la même date et dont l'heure " +
                        "de départ est prévu dans la même plage horaire !",
                reponse.getBody().message());
    }
}
