package com.covoiturage.backend.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ExceptionsTest {

    private static final String MESSAGE_DATE_PASSEE = "La date et l'heure de départ doivent être dans le futur.";
    private static final String MESSAGE_PERSONNALISE = "Message personnalisé";
    private static final String MESSAGE_LIEUX_IDENTIQUES = "Erreur : Le lieu de départ et le lieu d'arrivée ne peuvent pas être les mêmes !";
    private static final String MESSAGE_CHEVAUCHEMENT = "Erreur : Vous avez déjà une annonce avec la même date et dont l'heure de départ est prévu dans la même plage horaire !";
    private static final String TEST_MESSAGE = "Test message";
    private static final String TEST = "Test";
    private static final String DIFFERENT = "Different";

    // ── DatePasseeException ───────────────────────────────────────────────────

    @Test
    void datePasseeExceptionSansMessageRetourneMessageParDefaut() {
        DatePasseeException ex = new DatePasseeException();
        assertEquals(MESSAGE_DATE_PASSEE, ex.getMessage());
    }

    @Test
    void datePasseeExceptionAvecMessageRetourneMessagePersonnalise() {
        DatePasseeException ex = new DatePasseeException(MESSAGE_PERSONNALISE);
        assertEquals(MESSAGE_PERSONNALISE, ex.getMessage());
    }

    // ── LieuxIdentiquesException ──────────────────────────────────────────────

    @Test
    void lieuxIdentiquesExceptionRetourneMessageAttendu() {
        LieuxIdentiquesException ex = new LieuxIdentiquesException();
        assertEquals(MESSAGE_LIEUX_IDENTIQUES, ex.getMessage());
    }

    // ── ChevauchementTrajetsException ─────────────────────────────────────────

    @Test
    void chevauchementTrajetsExceptionRetourneMessageAttendu() {
        ChevauchementTrajetsException ex = new ChevauchementTrajetsException();
        assertEquals(MESSAGE_CHEVAUCHEMENT, ex.getMessage());
    }

    // ── ErreurReponse ─────────────────────────────────────────────────────────

    @Test
    void erreurReponseRetourneMessageCorrect() {
        ErreurReponse erreur = new ErreurReponse(TEST_MESSAGE);
        assertEquals(TEST_MESSAGE, erreur.message());
    }

    @Test
    void erreurReponseEqualsRetourneVraiPourMessageIdentique() {
        ErreurReponse erreur1 = new ErreurReponse(TEST);
        ErreurReponse erreur2 = new ErreurReponse(TEST);
        ErreurReponse erreur3 = new ErreurReponse(DIFFERENT);

        assertEquals(erreur1, erreur2);
        assertNotEquals(erreur1, erreur3);
    }

    @Test
    void erreurReponseHashCodeIdentiquePourMessageIdentique() {
        ErreurReponse erreur1 = new ErreurReponse(TEST);
        ErreurReponse erreur2 = new ErreurReponse(TEST);

        assertEquals(erreur1.hashCode(), erreur2.hashCode());
    }

    @Test
    void erreurReponseToStringContientLeMessage() {
        ErreurReponse erreur = new ErreurReponse(TEST_MESSAGE);
        assertTrue(erreur.toString().contains(TEST_MESSAGE));
    }
}
