package com.mateo.tutor.cards.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Los casos del orden que no se ven en {@link SessionQueueTest}.
 * Las tarjetas para repasar tienen id desde 1 y las nuevas desde 101, para distinguirlas a simple vista.
 */
class CardMixerTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 3, 10);

    /** Dos repasos de la misma fecha: tiene que ir primero la palabra más frecuente (RF-5). */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void reviewsOfTheSameDateGoByFrequency() {
        assertThat(ids(CardMixer.mix(List.of(dueCard(1, 30), dueCard(2, 10)), List.of()))).containsExactly(2L, 1L);
    }

    /** Mezcla un repaso y una nueva: la nueva va primera y cada una queda marcada con lo que es. */
    @Test
    void eachCardKeepsItsKind() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var mixed = CardMixer.mix(List.of(dueCard(1, 1)), List.of(Card.createNew(101, 101)));

        assertThat(mixed).containsExactly(new QueuedCard(101, true, false), new QueuedCard(1, false, false));
    }

    /** Reparte nuevas en una cola ya armada: ordena las nuevas, pero deja los repasos en el orden en que estaban. */
    @Test
    void spreadingKeepsTheOrderOfTheReviews() {
        var reviews = List.of(new QueuedCard(3, false, false), new QueuedCard(1, false, false));
        var newCards = List.of(Card.createNew(102, 20), Card.createNew(101, 10));

        assertThat(ids(CardMixer.spreadNewCards(reviews, newCards))).containsExactly(101L, 3L, 102L, 1L);
    }

    /** Crea una tarjeta ya vista que toca hoy, con ese puesto. */
    private static Card dueCard(long id, int rank) {
        return new Card(id, rank, Level.SEEN_2, 3, 250, TODAY, TODAY.minusDays(30), false);
    }

    /** Devuelve los ids de las tarjetas, en orden. */
    private static List<Long> ids(List<QueuedCard> cards) {
        // stream: recorre la lista. map crea otra, como en JavaScript.
        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada tarjeta.
        return cards.stream().map(QueuedCard::cardId).toList();
    }
}
