package com.mateo.tutor.cards.application;

import static org.assertj.core.api.Assertions.assertThat;

import com.mateo.tutor.cards.domain.CardContent;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Los casos de la revisión que no se ven en {@link ImportCardsUseCaseTest}. */
class CardListValidatorTest {

    /** Varias tarjetas mal en la misma lista: tiene que devolver todos los problemas, uno por renglón y en orden. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void reportsEveryProblemAtOnce() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var contents = List.of(content(1, "lamp"), content(1, "lamp"), content(0, "spoon"));

        assertThat(CardListValidator.findProblems(contents)).containsExactly(
                "La tarjeta 2 (\"lamp\"): repite word.",
                "La tarjeta 2 (\"lamp\"): repite rank.",
                "La tarjeta 3 (\"spoon\"): falta rank.");
    }

    /** Una tarjeta sin ningún dato: tiene que nombrar todos los campos, en el orden del archivo. */
    @Test
    void namesEveryMissingField() {
        var empty = new CardContent(0, null, null, null, null, null, null);

        assertThat(CardListValidator.findProblems(List.of(empty))).containsExactly(
                "La tarjeta 1 (sin palabra): falta rank, word, ipa, meaning, exampleEn, exampleEs, source.");
    }

    /** Una lista sin tarjetas es un error: si se aceptara, escondería el mazo entero (RF-49). */
    @Test
    void emptyListIsAProblem() {
        assertThat(CardListValidator.findProblems(List.of()))
                .containsExactly("La lista está vacía: tiene que tener al menos una tarjeta.");
    }

    /** Dos tarjetas sin palabra ni puesto: tiene que decir que faltan, no que están repetidos. */
    @Test
    void missingValuesAreNotRepeated() {
        assertThat(CardListValidator.findProblems(List.of(content(0, " "), content(0, " ")))).containsExactly(
                "La tarjeta 1 (sin palabra): falta rank, word.",
                "La tarjeta 2 (sin palabra): falta rank, word.");
    }

    /** Crea una tarjeta inventada con ese puesto y esa palabra, y los demás campos completos. */
    private static CardContent content(int rank, String word) {
        return new CardContent(rank, word, "/ipa/", "significado", "Example.", "Ejemplo.", "Prueba");
    }
}
