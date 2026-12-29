package com.mateo.tutor.cards;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Comprueba qué datos acepta y cuáles rechaza el aviso CardReviewed al crearlo. */
class CardReviewedTest {

    private static final Instant NOW = Instant.parse("2027-03-10T12:00:00Z");

    /** Los niveles de los extremos, 0 (nueva) y 6 (aprendida), son válidos: no tiene que dar error. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void acceptsLevelsFromNewToLearned() {
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatNoException().isThrownBy(() -> reviewWithLevels(0, 6));
    }

    /** Un nivel menor que 0 o mayor que 6 tiene que dar error. */
    @Test
    void rejectsLevelsThatDoNotExist() {
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithLevels(-1, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithLevels(6, 7));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithLevels(7, 6));
    }

    /** Después de responder, la tarjeta ya no es nueva: el nivel 1 (vista 1) se acepta y el 0 tiene que dar error. */
    @Test
    void rejectsNewLevelAfterAnswering() {
        assertThatNoException().isThrownBy(() -> reviewWithLevels(0, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithLevels(0, 0));
    }

    /** La espera va de 0 a 120 días antes de responder y de 1 a 120 después: los extremos no tienen que dar error. */
    @Test
    void acceptsIntervalsWithinRange() {
        assertThatNoException().isThrownBy(() -> reviewWithIntervals(0, 1));
        assertThatNoException().isThrownBy(() -> reviewWithIntervals(120, 120));
    }

    /** Una espera negativa o mayor que 120 días, antes o después, tiene que dar error. */
    @Test
    void rejectsIntervalsOutOfRange() {
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithIntervals(-1, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithIntervals(121, 1));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithIntervals(1, -1));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithIntervals(1, 121));
    }

    /** Después de responder, la tarjeta siempre tiene espera: un 0 tiene que dar error. */
    @Test
    void rejectsZeroIntervalAfterAnswering() {
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithIntervals(1, 0));
    }

    /** La facilidad va de 1,30 a 3,00, y antes de responder también puede ser 0: no tiene que dar error. */
    @Test
    void acceptsZeroEaseBeforeAnsweringAndEasesWithinRange() {
        // La facilidad se escribe por 100, como entero: 130 es 1,30 y 300 es 3,00.
        assertThatNoException().isThrownBy(() -> reviewWithEases(0, 250));
        assertThatNoException().isThrownBy(() -> reviewWithEases(130, 300));
        assertThatNoException().isThrownBy(() -> reviewWithEases(300, 130));
    }

    /** Una facilidad negativa, entre 0 y 1,30, o mayor que 3,00, antes o después, tiene que dar error. */
    @Test
    void rejectsEasesOutOfRange() {
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithEases(-1, 250));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithEases(1, 250));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithEases(129, 250));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithEases(301, 250));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithEases(250, 129));
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithEases(250, 301));
    }

    /** Después de responder, la tarjeta siempre tiene facilidad: un 0 tiene que dar error. */
    @Test
    void rejectsZeroEaseAfterAnswering() {
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithEases(250, 0));
    }

    /** El mensaje del error tiene que decir qué campo está mal, qué valor llegó y qué rango se acepta. */
    @Test
    void errorMessageNamesFieldValueAndRange() {
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithLevels(1, 7))
                .withMessage("levelAfter va de 1 a 6 y llegó 7");
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithIntervals(121, 1))
                .withMessage("intervalBefore va de 0 a 120 y llegó 121");
        assertThatIllegalArgumentException().isThrownBy(() -> reviewWithEases(250, 301))
                .withMessage("easeAfter va de 130 a 300 y llegó 301");
    }

    /** Si falta el identificador, el tipo de respuesta o el momento, tiene que dar error. Se prueba uno por vez. */
    @Test
    void rejectsMissingData() {
        assertThatNullPointerException()
                .isThrownBy(() -> new CardReviewed(null, 1, ReviewType.GOOD, NOW, 1, 2, 1, 3, 250, 250));
        assertThatNullPointerException()
                .isThrownBy(() -> new CardReviewed(UUID.randomUUID(), 1, null, NOW, 1, 2, 1, 3, 250, 250));
        assertThatNullPointerException()
                .isThrownBy(() -> new CardReviewed(UUID.randomUUID(), 1, ReviewType.GOOD, null, 1, 2, 1, 3, 250, 250));
    }

    /** Ayuda para los tests: crea un aviso donde solo cambian los niveles. */
    private static CardReviewed reviewWithLevels(int before, int after) {
        return new CardReviewed(UUID.randomUUID(), 1, ReviewType.GOOD, NOW, before, after, 1, 3, 250, 250);
    }

    /** Ayuda para los tests: crea un aviso donde solo cambian las esperas, en días. */
    private static CardReviewed reviewWithIntervals(int before, int after) {
        return new CardReviewed(UUID.randomUUID(), 1, ReviewType.GOOD, NOW, 1, 2, before, after, 250, 250);
    }

    /** Ayuda para los tests: crea un aviso donde solo cambian las facilidades, escritas por 100. */
    private static CardReviewed reviewWithEases(int before, int after) {
        return new CardReviewed(UUID.randomUUID(), 1, ReviewType.GOOD, NOW, 1, 2, 1, 3, before, after);
    }
}
