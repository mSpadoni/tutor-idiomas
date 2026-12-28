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
    }

    /** Si falta el identificador, el tipo de respuesta o el momento, tiene que dar error. Se prueba uno por vez. */
    @Test
    void rejectsMissingData() {
        assertThatNullPointerException()
                .isThrownBy(() -> new CardReviewed(null, 1, ReviewType.GOOD, NOW, 1, 2));
        assertThatNullPointerException()
                .isThrownBy(() -> new CardReviewed(UUID.randomUUID(), 1, null, NOW, 1, 2));
        assertThatNullPointerException()
                .isThrownBy(() -> new CardReviewed(UUID.randomUUID(), 1, ReviewType.GOOD, null, 1, 2));
    }

    /** Ayuda para los tests: crea un aviso donde solo cambian los niveles. */
    private static CardReviewed reviewWithLevels(int before, int after) {
        return new CardReviewed(UUID.randomUUID(), 1, ReviewType.GOOD, NOW, before, after);
    }
}
