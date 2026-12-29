package com.mateo.tutor.cards.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mateo.tutor.cards.domain.CardContent;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Se cargan solo listas completas; si algo falta, el error dice en qué tarjeta y no se guarda ninguna. */
class ImportCardsUseCaseTest {

    private final InMemoryCardRepository cards = new InMemoryCardRepository();
    private final ImportCardsUseCase importCards = new ImportCardsUseCase(cards);

    /** Carga dos tarjetas completas: tienen que quedar guardadas las dos. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void completeCardsAreSaved() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var contents = List.of(content(1, "lamp"), content(2, "spoon"));

        importCards.importCards(contents);

        assertThat(cards.findAllContents()).containsExactlyElementsOf(contents);
    }

    /** A la segunda le faltan dos campos: el error la nombra, dice cuáles son y no se guarda ninguna. */
    @Test
    void incompleteCardIsRejectedAndNamed() {
        var incomplete = new CardContent(2, "spoon", " ", "cuchara", null, "La cuchara está limpia.", "Prueba");

        assertRejected(List.of(content(1, "lamp"), incomplete), "La tarjeta 2 (\"spoon\"): falta ipa, exampleEn.");
    }

    /** Una tarjeta sin palabra se nombra por su lugar en el archivo, y el puesto tiene que ser 1 o más. */
    @Test
    void cardWithoutWordOrRankIsRejected() {
        var nameless = new CardContent(0, null, "/x/", "x", "x", "x", "Prueba");

        assertRejected(List.of(nameless), "La tarjeta 1 (sin palabra): falta rank, word.");
    }

    /** Dos tarjetas con la misma palabra o el mismo puesto se rechazan, y el error nombra a la repetida. */
    @Test
    void repeatedWordOrRankIsRejected() {
        assertRejected(List.of(content(1, "lamp"), content(2, "lamp")), "La tarjeta 2 (\"lamp\"): repite word.");
        assertRejected(List.of(content(1, "lamp"), content(1, "spoon")), "La tarjeta 2 (\"spoon\"): repite rank.");
    }

    /** Comprueba que la lista se rechace con ese mensaje y que no se haya guardado nada. */
    private void assertRejected(List<CardContent> contents, String expectedMessage) {
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatThrownBy(() -> importCards.importCards(contents)).hasMessageContaining(expectedMessage);
        assertThat(cards.findAllContents()).isEmpty();
    }

    /** Crea el contenido completo de una tarjeta inventada. */
    private static CardContent content(int rank, String word) {
        return new CardContent(rank, word, "/ipa/", "significado", "Example.", "Ejemplo.", "Prueba");
    }
}
