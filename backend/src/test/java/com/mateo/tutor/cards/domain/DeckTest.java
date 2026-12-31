package com.mateo.tutor.cards.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Comprueba qué puestos incluye cada mazo y cuál es el principal. */
class DeckTest {

    // Los ocho mazos de la spec. En la app se leen de la base.
    private static final List<Deck> DECKS = List.of(
            new Deck(0, "Mazo principal", 0, null, null),
            new Deck(1, "Palabras 1 a 250", 1, 1, 250),
            new Deck(2, "Palabras 251 a 500", 2, 251, 500),
            new Deck(3, "Palabras 501 a 1000", 3, 501, 1000),
            new Deck(4, "Palabras 1001 a 1500", 4, 1001, 1500),
            new Deck(5, "Palabras 1501 a 2000", 5, 1501, 2000),
            new Deck(6, "Resto del vocabulario", 6, null, null),
            new Deck(7, "Entrevistas y trabajo", 7, null, null));

    /** Los puestos de los extremos de cada submazo tienen que caer en ese submazo y en ningún otro (RF-2). */
    // @ParameterizedTest: repite el test con cada línea de @CsvSource: el puesto y el submazo esperado.
    @ParameterizedTest
    @CsvSource({
        "1, 1", "250, 1", "251, 2", "500, 2", "501, 3", "1000, 3", "1001, 4", "1500, 4", "1501, 5", "2000, 5"
    })
    void rankAtTheEdgeFallsInItsDeck(int rank, int expectedDeck) {
        assertThat(decksIncluding(rank)).containsExactly(expectedDeck);
    }

    /** Cada puesto de 1 a 2000 tiene que caer en un solo submazo: ninguno queda afuera ni en dos (RF-2). */
    @Test
    void everyRankUpTo2000FallsInExactlyOneDeck() {
        // IntStream.rangeClosed: los números de 1 a 2000, con los dos extremos.
        assertThat(IntStream.rangeClosed(1, 2000)).allSatisfy(rank -> assertThat(decksIncluding(rank)).hasSize(1));
    }

    /** Un puesto mayor que 2000 no cae en ninguno: para esas tarjetas, el submazo lo dice la lista (RF-2). */
    @ParameterizedTest
    @CsvSource({"0", "2001", "4929"})
    void otherRanksFallInNoDeck(int rank) {
        assertThat(decksIncluding(rank)).isEmpty();
    }

    /** Solo el mazo 0 tiene que ser el principal (RF-1). */
    @Test
    void onlyDeckZeroIsTheMainOne() {
        // "Deck::isMain" es una función corta: llama a ese método en cada mazo.
        assertThat(DECKS).filteredOn(Deck::isMain).extracting(Deck::id).containsExactly(0);
    }

    /** Ayuda para los tests: los números de los mazos que incluyen ese puesto. */
    private static List<Integer> decksIncluding(int rank) {
        return DECKS.stream().filter(deck -> deck.includesRank(rank)).map(Deck::id).toList();
    }
}
