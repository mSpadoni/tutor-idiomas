package com.mateo.tutor.cards.application;

import static com.mateo.tutor.cards.ReviewType.GOOD;
import static com.mateo.tutor.cards.application.StudyScenario.DAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.Level;
import com.mateo.tutor.cards.domain.ReviewSession;
import com.mateo.tutor.cards.domain.SessionCounter;
import com.mateo.tutor.cards.errors.InvalidNewLimitException;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Cambiar las nuevas por día: qué valores acepta y qué le pasa a la sesión de hoy. */
class ChangeNewLimitUseCaseTest {

    private final StudyScenario study = new StudyScenario();

    /** Los extremos, 1 y 999, se aceptan y quedan guardados (RF-7). */
    // @ParameterizedTest: repite el test con cada valor de @ValueSource.
    @ParameterizedTest
    @ValueSource(ints = {1, 999})
    void limitsInRangeAreSaved(int limit) {
        study.changeNewLimit.changeNewLimit(limit);

        assertThat(study.settings.findNewCardsPerDay()).isEqualTo(limit);
    }

    /** Fuera de rango se rechaza, el mensaje dice qué valores acepta y queda el límite anterior (RF-34). */
    @ParameterizedTest
    @ValueSource(ints = {-5, 0, 1000})
    void limitsOutOfRangeAreRejected(int limit) {
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatThrownBy(() -> study.changeNewLimit.changeNewLimit(limit))
                .isInstanceOf(InvalidNewLimitException.class)
                .hasMessageContaining("de 1 a 999");

        assertThat(study.settings.findNewCardsPerDay()).isEqualTo(20);
    }

    /** Sube de 2 a 5 con una nueva ya vista: quedan 4 nuevas para hoy, sin repasos de más (RF-8). */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void raisingTheLimitAddsNewCardsToTheOpenSession() {
        study.settings.saveNewCardsPerDay(2);
        study.addNewCards(1, 10);
        study.addSeenCard(101, DAY);
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var session = answerNewCard(study.openSession.openSession().session());

        study.changeNewLimit.changeNewLimit(5);

        // findLatest devuelve un Optional: una caja que puede estar vacía. orElseThrow: falla si lo está.
        var changed = study.sessions.findLatest().orElseThrow();
        assertThat(changed.queue().counter()).isEqualTo(new SessionCounter(4, 0, 1));
        // La versión sube: una pantalla que quedó abierta con la cola vieja tiene que actualizarse.
        assertThat(changed.version()).isEqualTo(session.version() + 1);
    }

    /** Sube el límite con la sesión de hoy terminada: se vuelve a abrir con las nuevas que faltan (RF-8). */
    @Test
    void raisingTheLimitReopensTheFinishedSession() {
        study.settings.saveNewCardsPerDay(1);
        study.addNewCards(1, 10);
        var finished = answerNewCard(study.openSession.openSession().session());
        assertThat(finished.isFinished()).isTrue();

        study.changeNewLimit.changeNewLimit(3);

        var reopened = study.openSession.openSession();
        assertThat(reopened.session().id()).isEqualTo(finished.id());
        assertThat(reopened.session().isFinished()).isFalse();
        assertThat(reopened.session().queue().counter()).isEqualTo(new SessionCounter(2, 0, 0));
        assertThat(reopened.card().id()).isEqualTo(2);
    }

    /** Baja el límite a menos de las ya vistas hoy: no aparecen más nuevas hasta mañana. */
    @Test
    void loweringBelowTheSeenOnesStopsNewCardsUntilTomorrow() {
        study.addNewCards(1, 10);
        study.addSeenCard(101, DAY);
        var session = study.openSession.openSession().session();
        session = answerNewCard(session);

        study.changeNewLimit.changeNewLimit(1);
        assertThat(study.sessions.findLatest().orElseThrow().queue().counter())
                .isEqualTo(new SessionCounter(0, 0, 1));

        study.moveClockTo(DAY.plusDays(1), 12, 0);
        // Mañana: 1 nueva, y como pendientes la de hoy sin responder y la que se vio hoy.
        assertThat(study.openSession.openSession().session().queue().counter())
                .isEqualTo(new SessionCounter(1, 0, 2));
    }

    /** Una sesión que sigue abierta después de las 6:00 cuenta las nuevas del día en que empezó (RF-36). */
    @Test
    void heldSessionUsesTheLimitOfItsOwnDay() {
        study.addNewCards(1, 10);
        study.moveClockTo(DAY.plusDays(1), 5, 50);
        answerNewCard(study.openSession.openSession().session());

        study.moveClockTo(DAY.plusDays(1), 6, 10);
        study.changeNewLimit.changeNewLimit(3);

        // Con el día nuevo serían 3, porque hoy todavía no se vio ninguna.
        assertThat(study.sessions.findLatest().orElseThrow().queue().counter())
                .isEqualTo(new SessionCounter(2, 0, 0));
    }

    /** Una sesión terminada ayer no se vuelve a abrir al subir el límite hoy. */
    @Test
    void yesterdaysFinishedSessionStaysFinished() {
        study.settings.saveNewCardsPerDay(1);
        study.addNewCards(1, 10);
        var finished = answerNewCard(study.openSession.openSession().session());

        study.moveClockTo(DAY.plusDays(1), 12, 0);
        study.changeNewLimit.changeNewLimit(5);

        assertThat(study.sessions.findLatest()).contains(finished);
    }

    /** Guarda un "Bien" a la tarjeta actual, que es nueva, como lo hace el caso de uso que responde. */
    private ReviewSession answerNewCard(ReviewSession session) {
        long cardId = session.queue().current().orElseThrow().cardId();
        study.cards.save(new Card(
                cardId, (int) cardId, Level.SEEN_1, 1, 250, session.startedOn().plusDays(1), session.startedOn(),
                false));
        return study.sessions.save(session.answer(GOOD, UUID.randomUUID()));
    }
}
