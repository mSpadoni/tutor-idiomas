package com.mateo.tutor.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

/** Comprueba las 250 tarjetas de content/cards.json. Ese archivo no se sube a Git: si no está, el test se saltea. */
class CardContentTest {

    // Rutas relativas a backend/, desde donde Maven ejecuta los tests.
    private static final Path CARDS_FILE = Path.of("../content/cards.json");
    // Las frases del mazo de Anki, una por línea. Tampoco se sube a Git.
    private static final Path DECK_SENTENCES_FILE = Path.of("../content/anki-sentences.txt");

    private static List<CardEntry> cards;

    /** Lee las tarjetas una sola vez, antes de todos los tests. */
    // @BeforeAll: JUnit ejecuta este método una vez, antes del primer test de la clase.
    @BeforeAll
    static void readCards() {
        // assumeTrue: si la condición no se cumple, los tests se saltean en lugar de fallar.
        assumeTrue(Files.exists(CARDS_FILE), "Falta content/cards.json: no se comprueba el contenido");
        // JsonMapper: convierte JSON en objetos de Java, como JSON.parse, pero con un tipo definido.
        cards = List.of(JsonMapper.shared().readValue(CARDS_FILE.toFile(), CardEntry[].class));
    }

    /** Tiene que haber una tarjeta por cada puesto del 1 al 250, sin que falte ni se repita ninguno. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void hasOneCardForEachRankFrom1To250() {
        var expectedRanks = IntStream.rangeClosed(1, 250).boxed().toList();

        // CardEntry::rank es la forma corta de escribir "card -> card.rank()".
        assertThat(cards).extracting(CardEntry::rank).containsExactlyInAnyOrderElementsOf(expectedRanks);
    }

    /** Ninguna palabra se puede repetir, aunque cambien las mayúsculas. */
    @Test
    void hasNoRepeatedWords() {
        assertThat(cards).extracting(card -> normalize(card.word())).doesNotHaveDuplicates();
    }

    /** Todas las tarjetas tienen que tener todos los campos escritos: ninguno puede faltar ni estar en blanco. */
    @Test
    void hasEveryFieldFilledIn() {
        assertThat(cards).allSatisfy(card -> assertThat(card.texts())
                .as("campos de la tarjeta %d", card.rank())
                .allSatisfy(text -> assertThat(text).isNotBlank()));
    }

    /** Ninguna frase en inglés puede ser igual a una del mazo de Anki, aunque cambien mayúsculas o puntuación. */
    @Test
    void hasNoSentenceFromTheAnkiDeck() throws IOException {
        // Si falta la lista de frases, falla en lugar de saltearse: sin ella no se comprobó nada.
        assertThat(DECK_SENTENCES_FILE).exists();
        var deckSentences = Files.readAllLines(DECK_SENTENCES_FILE).stream()
                .map(CardContentTest::normalize)
                .filter(sentence -> !sentence.isEmpty())
                .toList();
        assertThat(deckSentences).as("frases del mazo de Anki").isNotEmpty();

        assertThat(cards).extracting(card -> normalize(card.exampleEn())).doesNotContainAnyElementsOf(deckSentences);
    }

    /** Ayuda para comparar: pasa a minúsculas y deja solo letras y números, separados por un espacio. */
    private static String normalize(String text) {
        // En la expresión regular, \p{L} es cualquier letra y \p{N} cualquier número.
        return text == null ? "" : text.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").strip();
    }

    /** Una tarjeta, con los mismos campos que el archivo. */
    // record: clase corta que solo guarda datos; Java crea el constructor y un método para leer cada campo.
    private record CardEntry(
            int rank, String word, String ipa, String meaning, String exampleEn, String exampleEs, String source) {

        /** Devuelve los campos de texto, para revisarlos todos juntos. */
        private List<String> texts() {
            return Stream.of(word, ipa, meaning, exampleEn, exampleEs, source).toList();
        }
    }
}
