package com.mateo.tutor.cards.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Los bordes del cálculo de la espera: atraso, máximo, mínimo y redondeo. */
class IntervalCalculatorTest {

    /** Acierta con 10 días y 2,50: con 2 de atraso son 25; con 3 y con 7, un 20 % menos; con 8, un 40 % (RF-23). */
    // @ParameterizedTest: repite el test con cada renglón de @CsvSource, cuyos números entran en los parámetros.
    @ParameterizedTest
    @CsvSource({"2, 25", "3, 20", "7, 20", "8, 15"})
    void delayDiscountChangesAtDays3And8(long daysLate, int expectedDays) {
        assertThat(IntervalCalculator.afterPassing(10, 250, daysLate)).isEqualTo(expectedDays);
    }

    /** Con 100 días y 2,50 daría 250: tiene que quedar en 120, y el atraso se descuenta de esos 120 (RF-23). */
    @ParameterizedTest
    @CsvSource({"0, 120", "3, 96", "8, 72"})
    void maximumIsAppliedBeforeTheDelayDiscount(long daysLate, int expectedDays) {
        assertThat(IntervalCalculator.afterPassing(100, 250, daysLate)).isEqualTo(expectedDays);
    }

    /** Con facilidad 1,30, multiplicar suma menos de un día: tiene que sumar uno entero, sin pasar de 120 (RF-17). */
    @ParameterizedTest
    @CsvSource({"1, 0, 2", "2, 2, 3", "120, 0, 120"})
    void passingAddsAtLeastOneDayUpToTheMaximum(int intervalDays, long daysLate, int expectedDays) {
        assertThat(IntervalCalculator.afterPassing(intervalDays, 130, daysLate)).isEqualTo(expectedDays);
    }

    /** Con 3 días de atraso ya no se suma ese día: la espera puede quedar igual, pero no menor que 1 (RF-23). */
    @ParameterizedTest
    @CsvSource({"1, 3, 1", "1, 8, 1", "2, 3, 2"})
    void lateAnswerDoesNotForceAnExtraDay(int intervalDays, long daysLate, int expectedDays) {
        assertThat(IntervalCalculator.afterPassing(intervalDays, 130, daysLate)).isEqualTo(expectedDays);
    }

    /** Redondea al entero más cercano, con la mitad hacia arriba, y una sola vez, después del descuento (RF-23). */
    @ParameterizedTest
    @CsvSource({
        // 4,4 baja a 4 y 4,5 sube a 5.
        "2, 220, 0, 4", "3, 150, 0, 5",
        // 5 x 2,10 x 0,80 = 8,4. Si redondeara también antes del descuento, 11 x 0,80 daría 9.
        "5, 210, 3, 8"
    })
    void roundsOnceToTheNearestDay(int intervalDays, int ease, long daysLate, int expectedDays) {
        assertThat(IntervalCalculator.afterPassing(intervalDays, ease, daysLate)).isEqualTo(expectedDays);
    }

    /** "Ya la sé" multiplica la espera por 3: 40 días llegan justo a 120, y 41 no pasan de ahí (RF-26). */
    @ParameterizedTest
    @CsvSource({"1, 3", "40, 120", "41, 120"})
    void markingKnownTriplesUpToTheMaximum(int intervalDays, int expectedDays) {
        assertThat(IntervalCalculator.afterMarkingKnown(intervalDays)).isEqualTo(expectedDays);
    }
}
