package com.mateo.tutor.cards;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import com.mateo.tutor.cards.CardCorrected.Type;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** Comprueba qué datos acepta y cuáles rechaza el aviso CardCorrected al crearlo. */
class CardCorrectedTest {

    private static final Instant NOW = Instant.parse("2027-03-10T12:00:00Z");

    /** La tarjeta puede volver a ser nueva: en los tres tipos, los tres ceros después no tienen que dar error. */
    // @ParameterizedTest: repite el test con cada dato. @EnumSource: usa todos los valores del enum.
    @ParameterizedTest
    @EnumSource(Type.class)
    void acceptsCardThatBecomesNewAgain(Type type) {
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatNoException()
                .isThrownBy(() -> new CardCorrected(UUID.randomUUID(), 1, type, NOW, 4, 0, 20, 0, 250, 0));
    }

    /** Los datos posibles, con los extremos de cada uno, no tienen que dar error ni antes ni después. */
    // @CsvSource: cada línea es una ejecución: nivel, espera y facilidad (por 100: 130 es 1,30).
    @ParameterizedTest
    @CsvSource({"0, 0, 0", "1, 1, 130", "6, 120, 300"})
    void acceptsPossibleData(int level, int interval, int ease) {
        assertThatNoException().isThrownBy(() -> correctionBefore(level, interval, ease));
        assertThatNoException().isThrownBy(() -> correctionAfter(level, interval, ease));
    }

    /** Un nivel, una espera o una facilidad fuera de su rango tiene que dar error, antes y después. */
    @ParameterizedTest
    @CsvSource({
        "-1, 3, 250", "7, 3, 250",
        "2, -1, 250", "2, 121, 250",
        "2, 3, -1", "2, 3, 1", "2, 3, 129", "2, 3, 301"
    })
    void rejectsValuesOutOfRange(int level, int interval, int ease) {
        assertThatIllegalArgumentException().isThrownBy(() -> correctionBefore(level, interval, ease));
        assertThatIllegalArgumentException().isThrownBy(() -> correctionAfter(level, interval, ease));
    }

    /** El 0 vale solo si están los tres: una nueva con espera, o una vista sin facilidad, tiene que dar error. */
    @ParameterizedTest
    @CsvSource({"0, 3, 250", "0, 0, 250", "0, 3, 0", "2, 0, 250", "2, 3, 0", "2, 0, 0"})
    void rejectsZerosMixedWithOtherValues(int level, int interval, int ease) {
        assertThatIllegalArgumentException().isThrownBy(() -> correctionBefore(level, interval, ease));
        assertThatIllegalArgumentException().isThrownBy(() -> correctionAfter(level, interval, ease));
    }

    /** El mensaje del error tiene que decir qué campo está mal, qué valor llegó y qué se acepta. */
    @Test
    void errorMessageNamesFieldValueAndRange() {
        assertThatIllegalArgumentException().isThrownBy(() -> correctionAfter(2, 121, 250))
                .withMessage("intervalAfter va de 1 a 120, o es 0 si la tarjeta es nueva, y llegó 121");
    }

    /** Si falta el identificador, el tipo o el momento, tiene que dar error. Se prueba uno por vez. */
    @Test
    void rejectsMissingData() {
        UUID id = UUID.randomUUID();
        assertThatNullPointerException()
                .isThrownBy(() -> new CardCorrected(null, 1, Type.CARD_RESET, NOW, 1, 0, 1, 0, 250, 0));
        assertThatNullPointerException()
                .isThrownBy(() -> new CardCorrected(id, 1, null, NOW, 1, 0, 1, 0, 250, 0));
        assertThatNullPointerException()
                .isThrownBy(() -> new CardCorrected(id, 1, Type.CARD_RESET, null, 1, 0, 1, 0, 250, 0));
    }

    /** Ayuda para los tests: crea un aviso donde solo cambian los datos de antes. */
    private static CardCorrected correctionBefore(int level, int interval, int ease) {
        return new CardCorrected(
                UUID.randomUUID(), 1, Type.ANSWER_UNDONE, NOW, level, 1, interval, 1, ease, 250);
    }

    /** Ayuda para los tests: crea un aviso donde solo cambian los datos de después. */
    private static CardCorrected correctionAfter(int level, int interval, int ease) {
        return new CardCorrected(
                UUID.randomUUID(), 1, Type.ANSWER_UNDONE, NOW, 2, level, 3, interval, 250, ease);
    }
}
