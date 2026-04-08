package com.covoiturage.backend.exception;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ExceptionsTest {

    // ========== CONSTANTES ==========
    private static final String MESSAGE_DATE_PASSEE = "La date et l'heure de départ doivent être dans le futur.";
    private static final String MESSAGE_PERSONNALISE = "Message personnalisé";
    private static final String MESSAGE_LIEUX_IDENTIQUES = "Erreur : Le lieu de départ et le lieu d'arrivée ne peuvent pas être les mêmes !";
    private static final String MESSAGE_CHEVAUCHEMENT = "Erreur : Vous avez déjà une annonce avec la même date et dont l'heure de départ est prévu dans la même plage horaire !";
    private static final String TEST_MESSAGE = "Test message";
    private static final String TEST = "Test";
    private static final String DIFFERENT = "Different";

    // ========== TESTS DatePasseeException ==========

    @Test
    void testDatePasseeExceptionSansMessage() {
        DatePasseeException ex = new DatePasseeException();
        assertEquals(MESSAGE_DATE_PASSEE, ex.getMessage());
    }

    @Test
    void testDatePasseeExceptionAvecMessage() {
        DatePasseeException ex = new DatePasseeException(MESSAGE_PERSONNALISE);
        assertEquals(MESSAGE_PERSONNALISE, ex.getMessage());
    }

    // ========== TESTS LieuxIdentiquesException ==========

    @Test
    void testLieuxIdentiquesException() {
        LieuxIdentiquesException ex = new LieuxIdentiquesException();
        assertEquals(MESSAGE_LIEUX_IDENTIQUES, ex.getMessage());
    }

    // ========== TESTS ChevauchementTrajetsException ==========

    @Test
    void testChevauchementTrajetsException() {
        ChevauchementTrajetsException ex = new ChevauchementTrajetsException();
        assertEquals(MESSAGE_CHEVAUCHEMENT, ex.getMessage());
    }

    // ========== TESTS TokenInvalideException ==========

    @Test
    void testTokenInvalideException() {
        TokenInvalideException ex = new TokenInvalideException();
        assertEquals(
            "Erreur: le lien de réinitialisation est invalide ou a expiré. Veuillez demander un nouveau lien.",
            ex.getMessage());
    }

    // ========== TESTS ConfirmationMotDePasseException ==========

    @Test
    void testConfirmationMotDePasseException() {
        ConfirmationMotDePasseException ex = new ConfirmationMotDePasseException();
        assertEquals(
            "Erreur: les mots de passe saisis ne correspondent pas.",
            ex.getMessage());
    }

    // ========== TESTS ErreurReponse ==========

    @Test
    void testErreurReponse() {
        ErreurReponse erreur = new ErreurReponse(TEST_MESSAGE);
        assertEquals(TEST_MESSAGE, erreur.message());
    }

    @Test
    void testErreurReponseEquals() {
        ErreurReponse erreur1 = new ErreurReponse(TEST);
        ErreurReponse erreur2 = new ErreurReponse(TEST);
        ErreurReponse erreur3 = new ErreurReponse(DIFFERENT);

        assertEquals(erreur1, erreur2);
        assertNotEquals(erreur1, erreur3);
    }

    @Test
    void testErreurReponseHashCode() {
        ErreurReponse erreur1 = new ErreurReponse(TEST);
        ErreurReponse erreur2 = new ErreurReponse(TEST);

        assertEquals(erreur1.hashCode(), erreur2.hashCode());
    }

    @Test
    void testErreurReponseToString() {
        ErreurReponse erreur = new ErreurReponse(TEST_MESSAGE);
        String result = erreur.toString();

        assertTrue(result.contains(TEST_MESSAGE));
    }
}