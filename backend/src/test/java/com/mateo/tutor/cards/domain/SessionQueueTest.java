package com.mateo.tutor.cards.domain;

import static com.mateo.tutor.cards.ReviewType.AGAIN;
import static com.mateo.tutor.cards.ReviewType.GOOD;
import static com.mateo.tutor.cards.ReviewType.KNOWN;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * El orden de las tarjetas en la sesión, la vuelta de las falladas y el contador.
 * Las tarjetas para repasar tienen id desde 1 y las nuevas desde 101, para distinguirlas a simple vista.
 */
class SessionQueueTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 3, 10);

    /** Las nuevas salen de la más frecuente a la menos, y las pendientes de la más atrasada a la de hoy (RF-5). */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void ordersNewByFrequencyAndDueByDate() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var due = List.of(dueCard(1, TODAY), dueCard(2, TODAY.minusDays(5)), dueCard(3, TODAY.minusDays(1)));
        var newOnes = List.of(Card.createNew(103, 30), Card.createNew(101, 10), Card.createNew(102, 20));

        assertThat(pendingIds(SessionQueue.create(due, List.of()))).containsExactly(2L, 3L, 1L);
        assertThat(pendingIds(SessionQueue.create(List.of(), newOnes))).containsExactly(101L, 102L, 103L);
    }

    /** Con 6 pendientes y 3 nuevas, cada nueva va seguida de 2 pendientes (RF-6). */
    @Test
    void spreadsNewCardsEvenly() {
        assertThat(pendingIds(queueOf(6, 3))).containsExactly(101L, 1L, 2L, 102L, 3L, 4L, 103L, 5L, 6L);
    }

    /** Entre una nueva y la siguiente, la cantidad de pendientes varía como máximo en 1, y no falta ninguna. */
    // @ParameterizedTest: repite el test con cada renglón de @CsvSource. Acá, pendientes y nuevas.
    @ParameterizedTest
    @CsvSource({"7, 3", "3, 7", "250, 20", "1, 5", "20, 20", "0, 4", "4, 0", "0, 0", "11, 4"})
    void gapsBetweenNewCardsDifferAtMostByOne(int dueCount, int newCount) {
        var pending = queueOf(dueCount, newCount).pending();

        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada tarjeta.
        assertThat(pending).extracting(QueuedCard::cardId).hasSize(dueCount + newCount).doesNotHaveDuplicates();
        var gaps = countReviewsBetweenNewCards(pending);
        if (!gaps.isEmpty()) {
            assertThat(Collections.max(gaps) - Collections.min(gaps)).isLessThanOrEqualTo(1);
        }
    }

    /** Falla la primera de 8: tiene que volver después de otras 5 (RF-19). */
    @Test
    void failedCardComesBackAfterFiveOthers() {
        var queue = queueOf(8, 0).answerCurrent(AGAIN);

        assertThat(pendingIds(queue)).containsExactly(2L, 3L, 4L, 5L, 6L, 1L, 7L, 8L);
    }

    /** Falla cuando quedan otras 2: tiene que volver después de esas 2. */
    @Test
    void failedCardGoesLastWhenFewerThanFiveRemain() {
        assertThat(pendingIds(queueOf(3, 0).answerCurrent(AGAIN))).containsExactly(2L, 3L, 1L);
    }

    /** Falla la única que queda: vuelve enseguida, hasta acertarla, y recién ahí termina la sesión. */
    @Test
    void onlyCardComesBackUntilItIsAnsweredRight() {
        var failedTwice = queueOf(1, 0).answerCurrent(AGAIN).answerCurrent(AGAIN);

        assertThat(pendingIds(failedTwice)).containsExactly(1L);
        assertThat(failedTwice.isFinished()).isFalse();
        assertThat(failedTwice.answerCurrent(GOOD).isFinished()).isTrue();
    }

    /** "Bien" y "Ya la sé" sacan la tarjeta de la cola y la cuentan una sola vez como repasada (RF-22 y RF-26). */
    @Test
    void goodAndKnownCompleteTheCard() {
        var queue = queueOf(2, 0).answerCurrent(AGAIN).answerCurrent(KNOWN).answerCurrent(GOOD);

        assertThat(queue.isFinished()).isTrue();
        assertThat(queue.current()).isEmpty();
        assertThat(queue.reviewedCount()).isEqualTo(2);
    }

    /** El contador cuenta cada tarjeta en un solo número, cambia con cada respuesta y dice el grupo actual (RF-9). */
    @Test
    void counterFollowsEachAnswer() {
        // Orden inicial: 101 (nueva), 1, 102 (nueva), 2.
        var start = queueOf(2, 2);
        assertThat(start.counter()).isEqualTo(new SessionCounter(2, 0, 2));
        // current devuelve un Optional: una caja que puede estar vacía. orElseThrow: falla si lo está.
        assertThat(start.current().orElseThrow().group()).isEqualTo(CounterGroup.NEW);

        var newFailed = start.answerCurrent(AGAIN);
        assertThat(newFailed.counter()).isEqualTo(new SessionCounter(1, 1, 2));
        assertThat(newFailed.current().orElseThrow().group()).isEqualTo(CounterGroup.REVIEW);

        var others = newFailed.answerCurrent(GOOD).answerCurrent(GOOD).answerCurrent(GOOD);
        assertThat(others.counter()).isEqualTo(new SessionCounter(0, 1, 0));
        assertThat(others.current().orElseThrow().group()).isEqualTo(CounterGroup.FAILED);

        assertThat(others.answerCurrent(GOOD).counter()).isEqualTo(new SessionCounter(0, 0, 0));
    }

    /** Sube el límite con una pendiente a la vista: esa sigue primera y las nuevas se reparten en el resto (RF-8). */
    @Test
    void addingNewCardsKeepsTheCurrentCard() {
        var queue = queueOf(5, 0).withNewCards(newCards(2));

        assertThat(pendingIds(queue)).containsExactly(1L, 101L, 2L, 3L, 102L, 4L, 5L);
    }

    /** Baja el límite: las nuevas que sobran salen, las fallidas quedan en su lugar y no se pierde lo repasado. */
    @Test
    void removingNewCardsKeepsFailedOnesInPlace() {
        // 101, 1, 102, 2, 103, 3 -> falla la 101 -> 1, 102, 2, 103, 3, 101 -> acierta la 1.
        var queue = queueOf(3, 3).answerCurrent(AGAIN).answerCurrent(GOOD);
        assertThat(pendingIds(queue)).containsExactly(102L, 2L, 103L, 3L, 101L);

        var onlyOneNew = queue.withNewCards(List.of(Card.createNew(102, 102)));
        assertThat(pendingIds(onlyOneNew)).containsExactly(102L, 2L, 3L, 101L);
        assertThat(onlyOneNew.reviewedCount()).isEqualTo(1);

        assertThat(pendingIds(queue.withNewCards(List.of()))).containsExactly(2L, 3L, 101L);
    }

    /** Con una fallada a la vista, cambiar el límite no la mueve de la primera posición. */
    @Test
    void changingNewCardsKeepsCurrentFailedCard() {
        var queue = queueOf(1, 0).answerCurrent(AGAIN).withNewCards(newCards(2));

        assertThat(pendingIds(queue)).containsExactly(1L, 101L, 102L);
    }

    /** Agregar nuevas a una sesión terminada la vuelve a abrir. */
    @Test
    void addingNewCardsReopensFinishedQueue() {
        var finished = queueOf(1, 0).answerCurrent(GOOD);

        var reopened = finished.withNewCards(newCards(1));

        assertThat(reopened.isFinished()).isFalse();
        assertThat(reopened.reviewedCount()).isEqualTo(1);
    }

    /** Se oculta la que está a la vista, sin responder: sigue la próxima y no cuenta como repasada (RF-42). */
    @Test
    void hidingTheCurrentCardShowsTheNextOne() {
        // Set: conjunto sin repetidos, como Set en JavaScript.
        var queue = queueOf(3, 0).withoutCards(Set.of(1L));

        assertThat(pendingIds(queue)).containsExactly(2L, 3L);
        assertThat(queue.reviewedCount()).isZero();
    }

    /** Se oculta una fallada que esperaba volver: ya no vuelve, pero sigue contando como repasada (RF-42). */
    @Test
    void hidingAFailedCardCompletesIt() {
        var queue = queueOf(3, 0).answerCurrent(AGAIN).withoutCards(Set.of(1L));

        assertThat(pendingIds(queue)).containsExactly(2L, 3L);
        assertThat(queue.counter()).isEqualTo(new SessionCounter(0, 0, 2));
        assertThat(queue.reviewedCount()).isEqualTo(1);
    }

    /** Se oculta una que ya se había terminado: la cola queda igual. */
    @Test
    void hidingACompletedCardChangesNothing() {
        var queue = queueOf(3, 0).answerCurrent(GOOD);

        assertThat(queue.withoutCards(Set.of(1L))).isEqualTo(queue);
    }

    /** Se oculta la única que faltaba: la sesión termina. */
    @Test
    void hidingTheLastCardFinishesTheQueue() {
        var queue = queueOf(2, 0).answerCurrent(GOOD).withoutCards(Set.of(2L));

        assertThat(queue.isFinished()).isTrue();
        assertThat(queue.reviewedCount()).isEqualTo(1);
    }

    /** Cuenta cuántas pendientes hay entre cada nueva y la siguiente. */
    private static List<Integer> countReviewsBetweenNewCards(List<QueuedCard> pending) {
        // IntStream.range: recorre los números de 0 al tamaño de la lista. Se queda con las posiciones de las nuevas.
        // "i -> ..." es una función que recibe un dato: en este caso, cada posición.
        // boxed: convierte cada int en Integer, que es lo que puede guardar una lista. mapToObj: crea un objeto con
        // cada número.
        var positions = IntStream.range(0, pending.size()).filter(i -> pending.get(i).isNew()).boxed().toList();
        return IntStream.range(1, positions.size())
                .mapToObj(i -> positions.get(i) - positions.get(i - 1) - 1)
                .toList();
    }

    /** Crea una cola con esa cantidad de pendientes (ids desde 1) y de nuevas (ids después de las pendientes). */
    private static SessionQueue queueOf(int dueCount, int newCount) {
        // LongStream.rangeClosed: recorre los números, incluidos los dos extremos.
        var due = LongStream.rangeClosed(1, dueCount).mapToObj(id -> dueCard(id, TODAY)).toList();
        // Con más de 100 pendientes, las nuevas arrancan más arriba para no repetir ids.
        long firstNewId = Math.max(100, dueCount) + 1;
        var newOnes = LongStream.range(firstNewId, firstNewId + newCount)
                .mapToObj(id -> Card.createNew(id, (int) id)).toList();
        return SessionQueue.create(due, newOnes);
    }

    /** Crea tarjetas nuevas con ids desde 101, de la más frecuente a la menos. */
    private static List<Card> newCards(int count) {
        return LongStream.rangeClosed(101, 100 + count).mapToObj(id -> Card.createNew(id, (int) id)).toList();
    }

    /** Crea una tarjeta ya vista que toca en esa fecha. Su puesto es igual a su id. */
    private static Card dueCard(long id, LocalDate nextReviewOn) {
        return new Card(id, (int) id, Level.SEEN_2, 3, 250, nextReviewOn, TODAY.minusDays(30), false);
    }

    /** Devuelve los ids de las tarjetas que faltan, en orden. */
    private static List<Long> pendingIds(SessionQueue queue) {
        // stream: recorre la lista. map crea otra con el resultado de la función, como map en JavaScript.
        return queue.pending().stream().map(QueuedCard::cardId).toList();
    }
}
