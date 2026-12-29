package com.mateo.tutor.cards.domain;

import static com.mateo.tutor.cards.ReviewType.AGAIN;
import static com.mateo.tutor.cards.ReviewType.GOOD;
import static com.mateo.tutor.cards.ReviewType.KNOWN;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mateo.tutor.cards.ReviewType;
import com.mateo.tutor.cards.errors.KnownNotAllowedException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

/** Las reglas de cada botón: nivel, espera, facilidad y próxima fecha, con los casos límite de la spec. */
class ReviewScheduleTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 3, 10);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);

    /** Responde por primera vez una tarjeta nueva, bien o mal: queda en vista 1, 1 día, 2,50 y mañana (RF-16). */
    // @ParameterizedTest: repite el test con cada valor. @EnumSource: los valores salen de la lista del enum.
    @ParameterizedTest
    @EnumSource(names = {"GOOD", "AGAIN"})
    void firstAnswerToNewCardLeavesItInSeen1(ReviewType type) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var answered = answer(newCard(), type);

        assertCard(answered, Level.SEEN_1, 1, 250, TOMORROW);
        assertThat(answered.firstSeenOn()).isEqualTo(TODAY);
        assertThat(answered.hasUnrecoveredFailure()).isEqualTo(type == AGAIN);
    }

    /** Falla tres veces una tarjeta nueva y la acierta: tiene que seguir en vista 1, con 2,50, y volver mañana. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void failingNewCardManyTimesChangesNothingElse() {
        var card = answer(newCard(), AGAIN);

        assertThat(repeat(card, AGAIN, AGAIN, GOOD)).isEqualTo(card);
        assertCard(card, Level.SEEN_1, 1, 250, TOMORROW);
    }

    /** Acierta siempre a tiempo: las esperas son 1, 3, 8, 20, 50 y 120, y llega a vista 5 con la de 50 (RF-17). */
    @Test
    void alwaysGoodOnTimeFollowsTheExpectedIntervals() {
        var steps = answerGoodOnTime(answer(newCard(), GOOD), 6);

        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada tarjeta.
        assertThat(steps).extracting(Card::intervalDays).containsExactly(1, 3, 8, 20, 50, 120, 120);
        assertThat(steps).extracting(Card::level).containsExactly(
                Level.SEEN_1, Level.SEEN_2, Level.SEEN_3, Level.SEEN_4, Level.SEEN_5, Level.SEEN_5, Level.SEEN_5);
        assertThat(steps).extracting(Card::ease).containsOnly(250);
    }

    /** Con facilidad 2,30 y siempre a tiempo: 1, 2, 5, 12, 28, 64 y 120 días, sin que cambie la facilidad. */
    @Test
    void lowerEaseGivesShorterIntervals() {
        var steps = answerGoodOnTime(card(Level.SEEN_1, 1, 230), 6);

        assertThat(steps).extracting(Card::intervalDays).containsExactly(1, 2, 5, 12, 28, 64, 120);
        assertThat(steps).extracting(Card::ease).containsOnly(230);
    }

    /** Con 1 día y facilidad 1,30, el cálculo da 1,3: tiene que volver a los 2 días, uno más que antes. */
    @Test
    void goodAlwaysAddsAtLeastOneDay() {
        assertThat(answer(card(Level.SEEN_1, 1, 130), GOOD).intervalDays()).isEqualTo(2);
    }

    /**
     * Acierta con atraso: hasta 2 días no se descuenta nada, de 3 a 7 un 20 % y desde 8 un 40 % (RF-23).
     * Incluye el máximo de 120, que se aplica antes del descuento, y esperas cortas, que nunca bajan de 1 día.
     */
    // @CsvSource: cada renglón es una vuelta del test; sus números entran en los parámetros, en orden.
    @ParameterizedTest
    @CsvSource({
        "20, 250, 0, 50", "20, 250, 1, 50", "20, 250, 2, 50",
        "20, 250, 3, 40", "20, 250, 7, 40", "20, 250, 8, 30", "20, 250, 60, 30",
        "120, 300, 0, 120", "120, 300, 2, 120", "120, 300, 3, 96", "120, 300, 7, 96", "120, 300, 8, 72",
        "1, 230, 4, 2", "1, 130, 4, 1", "1, 130, 8, 1",
        // 3 x 2,50 x 0,60 = 4,5: la mitad se redondea hacia arriba.
        "3, 250, 8, 5",
        // 5 x 1,30 x 0,80 = 5,2. Si redondeara también antes del descuento, daría 6.
        "5, 130, 3, 5"
    })
    void lateGoodShortensTheNextInterval(int interval, int ease, int daysLate, int expectedInterval) {
        var late = new Card(1, 1, Level.SEEN_4, interval, ease, TODAY.minusDays(daysLate), TODAY.minusDays(200), false);

        var answered = answer(late, GOOD);

        // El atraso no toca la facilidad y el nivel sube igual.
        assertCard(answered, Level.SEEN_5, expectedInterval, ease, TODAY.plusDays(expectedInterval));
    }

    /** Una aprendida con 120 días se acierta con atraso: sigue aprendida, con 3,00, y vuelve a los 96 o 72 (RF-23). */
    @ParameterizedTest
    @CsvSource({"3, 96", "7, 96", "8, 72"})
    void lateGoodKeepsLearnedCardLearned(int daysLate, int expectedInterval) {
        var late = new Card(1, 1, Level.LEARNED, 120, 300, TODAY.minusDays(daysLate), TODAY.minusDays(200), false);

        var answered = answer(late, GOOD);

        assertCard(answered, Level.LEARNED, expectedInterval, 300, TODAY.plusDays(expectedInterval));
    }

    /** Falla en vista 4, con 20 días y 2,50, y acierta la repetición: vista 3, 2,30 y mañana (RF-20 y RF-22). */
    @Test
    void failingLowersLevelAndEaseOnce() {
        var failed = answer(card(Level.SEEN_4, 20, 250), AGAIN);

        assertCard(failed, Level.SEEN_3, 1, 230, TOMORROW);
        // Dos fallos más y el acierto de la repetición no cambian nada.
        assertThat(repeat(failed, AGAIN, AGAIN, GOOD)).isEqualTo(failed);
    }

    /** Al día siguiente de ese fallo: si acierta, vista 4 y 2 días; si falla, vista 2 y 2,10. */
    @Test
    void dayAfterFailureContinuesFromTheLoweredValues() {
        var failed = answer(card(Level.SEEN_4, 20, 250), AGAIN);

        var recovered = ReviewSchedule.answer(failed, GOOD, TOMORROW, false);
        var failedAgain = ReviewSchedule.answer(failed, AGAIN, TOMORROW, false);

        assertCard(recovered, Level.SEEN_4, 2, 230, TOMORROW.plusDays(2));
        assertThat(recovered.hasUnrecoveredFailure()).isFalse();
        assertCard(failedAgain, Level.SEEN_2, 1, 210, TOMORROW.plusDays(1));
    }

    /** Ese mismo fallo vuelve con 4 días de atraso y acierta: vista 4, 2,30 y 2 días. */
    @Test
    void recoveringLateAfterFailure() {
        var failed = answer(card(Level.SEEN_4, 20, 250), AGAIN);
        var fourDaysLate = TOMORROW.plusDays(4);

        var recovered = ReviewSchedule.answer(failed, GOOD, fourDaysLate, false);

        assertCard(recovered, Level.SEEN_4, 2, 230, fourDaysLate.plusDays(2));
    }

    /** Falla con los valores más bajos: el nivel no pasa de vista 1 y la facilidad no baja de 1,30. */
    @Test
    void failingNeverGoesBelowTheMinimums() {
        assertCard(answer(card(Level.SEEN_1, 1, 140), AGAIN), Level.SEEN_1, 1, 130, TOMORROW);
    }

    /** Una aprendida con 3,00 falla: vista 5, 2,80 y mañana. Si mañana acierta, sigue en vista 5 y 3 días. */
    @Test
    void failedLearnedCardGoesToSeen5() {
        var failed = answer(card(Level.LEARNED, 27, 300), AGAIN);
        assertCard(failed, Level.SEEN_5, 1, 280, TOMORROW);

        var recovered = ReviewSchedule.answer(failed, GOOD, TOMORROW, false);
        assertCard(recovered, Level.SEEN_5, 3, 280, TOMORROW.plusDays(3));
    }

    /** Falla o se marca "Ya la sé" con 10 días de atraso: el atraso no descuenta nada (RF-40). */
    @Test
    void lateFailureAndLateKnownIgnoreTheDelay() {
        var late = new Card(1, 1, Level.SEEN_3, 10, 250, TODAY.minusDays(10), TODAY.minusDays(30), false);

        assertCard(answer(late, AGAIN), Level.SEEN_2, 1, 230, TOMORROW);
        assertCard(answer(late, KNOWN), Level.LEARNED, 30, 300, TODAY.plusDays(30));
    }

    /** "Ya la sé" en una nueva: aprendida y 3 días. Después acierta a tiempo: 9, 27, 81 y 120 (RF-26). */
    @Test
    void knownNewCardStartsWithThreeDays() {
        var known = answer(newCard(), KNOWN);

        assertCard(known, Level.LEARNED, 3, 300, TODAY.plusDays(3));
        assertThat(known.firstSeenOn()).isEqualTo(TODAY);
        var steps = answerGoodOnTime(known, 4);
        assertThat(steps).extracting(Card::intervalDays).containsExactly(3, 9, 27, 81, 120);
        // Acertar no saca a la tarjeta de aprendida (RF-37).
        assertThat(steps).extracting(Card::level).containsOnly(Level.LEARNED);
    }

    /** "Ya la sé" con una espera de 50 días: el triple pasa el máximo, así que tiene que volver a los 120. */
    @Test
    void knownNeverPassesTheMaximumInterval() {
        assertCard(answer(card(Level.SEEN_5, 50, 250), KNOWN), Level.LEARNED, 120, 300, TODAY.plusDays(120));
    }

    /** "Ya la sé" con un fallo sin recuperar se rechaza, en la misma sesión y en una posterior (RF-35). */
    @Test
    void knownIsRejectedUntilTheFailureIsRecovered() {
        var failed = answer(card(Level.SEEN_4, 20, 250), AGAIN);
        var failedAndRepeated = repeat(failed, GOOD);

        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatThrownBy(() -> ReviewSchedule.answer(failed, KNOWN, TODAY, true))
                .isInstanceOf(KnownNotAllowedException.class);
        assertThatThrownBy(() -> ReviewSchedule.answer(failedAndRepeated, KNOWN, TOMORROW, false))
                .isInstanceOf(KnownNotAllowedException.class);

        // Un "Bien" en una sesión posterior la habilita de nuevo.
        var recovered = ReviewSchedule.answer(failedAndRepeated, GOOD, TOMORROW, false);
        assertThat(recovered.canBeMarkedKnown()).isTrue();
    }

    /** Las atrasadas y las de hoy están pendientes; la que toca mañana y la nueva, no (RF-39). */
    @Test
    void cardIsDueFromItsDateOn() {
        var card = card(Level.SEEN_2, 3, 250);

        assertThat(card.isDue(TODAY)).isTrue();
        assertThat(card.isDue(TODAY.plusDays(30))).isTrue();
        assertThat(card.isDue(TODAY.minusDays(1))).isFalse();
        assertThat(newCard().isDue(TODAY)).isFalse();
    }

    /** Cada nivel vuelve a ser el mismo al guardarlo como número y leerlo. Un número que no existe se rechaza. */
    @Test
    void levelsTravelAsNumbers() {
        assertThat(Level.values()).extracting(Level::number).containsExactly(0, 1, 2, 3, 4, 5, 6);
        assertThat(Level.values()).allSatisfy(level -> assertThat(Level.fromNumber(level.number())).isEqualTo(level));
        assertThatThrownBy(() -> Level.fromNumber(7)).isInstanceOf(IllegalArgumentException.class);
    }

    /** Responde hoy una tarjeta que no falló en esta sesión. */
    private static Card answer(Card card, ReviewType type) {
        return ReviewSchedule.answer(card, type, TODAY, false);
    }

    /** Responde hoy, varias veces, una tarjeta que ya falló en esta sesión. */
    // "ReviewType...": acepta cualquier cantidad de respuestas, como "...types" en JavaScript.
    private static Card repeat(Card card, ReviewType... types) {
        var current = card;
        for (var type : types) {
            current = ReviewSchedule.answer(current, type, TODAY, true);
        }
        return current;
    }

    /** Responde "Bien" justo el día que toca, tantas veces como se pida. Devuelve cada paso, desde el inicial. */
    private static List<Card> answerGoodOnTime(Card card, int times) {
        var steps = new ArrayList<>(List.of(card));
        for (int i = 0; i < times; i++) {
            var last = steps.getLast();
            steps.add(ReviewSchedule.answer(last, GOOD, last.nextReviewOn(), false));
        }
        return steps;
    }

    /** Comprueba los cuatro datos que cambian con una respuesta. */
    private static void assertCard(Card card, Level level, int interval, int ease, LocalDate nextReviewOn) {
        assertThat(card.level()).isEqualTo(level);
        assertThat(card.intervalDays()).isEqualTo(interval);
        assertThat(card.ease()).isEqualTo(ease);
        assertThat(card.nextReviewOn()).isEqualTo(nextReviewOn);
    }

    /** Crea una tarjeta que nunca se respondió. */
    private static Card newCard() {
        return Card.createNew(1, 1);
    }

    /** Crea una tarjeta ya vista, sin fallos, que toca hoy. */
    private static Card card(Level level, int interval, int ease) {
        return new Card(1, 1, level, interval, ease, TODAY, TODAY.minusDays(30), false);
    }
}
