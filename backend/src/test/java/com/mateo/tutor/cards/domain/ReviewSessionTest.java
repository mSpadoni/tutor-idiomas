package com.mateo.tutor.cards.domain;

import static com.mateo.tutor.cards.ReviewType.GOOD;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Hasta cuándo sirve una sesión y qué cambia en ella con cada acción. */
class ReviewSessionTest {

    private static final LocalDate DAY = LocalDate.of(2027, 3, 10);

    /** Sin terminar, sirve el día en que empezó y el siguiente; al segundo cambio de día, ya no (RF-14). */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void openSessionLastsUntilTheSecondDayChange() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var session = openSession();

        assertThat(session.acceptsAnswersOn(DAY)).isTrue();
        assertThat(session.acceptsAnswersOn(DAY.plusDays(1))).isTrue();
        assertThat(session.acceptsAnswersOn(DAY.plusDays(2))).isFalse();
    }

    /** Una respuesta avanza la cola, sube la versión y deja anotado el id de esa respuesta (RF-30). */
    @Test
    void answeringRaisesTheVersionAndRemembersTheAnswer() {
        var answerId = UUID.randomUUID();

        var answered = openSession().answer(GOOD, answerId);

        assertThat(answered.version()).isEqualTo(2);
        assertThat(answered.lastAnswerId()).isEqualTo(answerId);
        assertThat(answered.isFinished()).isTrue();
        assertThat(answered.acceptsAnswersOn(DAY)).isFalse();
    }

    /** Cerrar una sesión saca lo que faltaba, sube la versión y conserva lo repasado. */
    @Test
    void closingDropsWhatWasLeft() {
        var closed = openSession().close();

        assertThat(closed.isFinished()).isTrue();
        assertThat(closed.version()).isEqualTo(2);
        assertThat(closed.queue().reviewedCount()).isZero();
    }

    /** Crea una sesión de ese día con una sola tarjeta nueva. */
    private static ReviewSession openSession() {
        return ReviewSession.start(DAY, SessionQueue.create(List.of(), List.of(Card.createNew(1, 1))));
    }
}
