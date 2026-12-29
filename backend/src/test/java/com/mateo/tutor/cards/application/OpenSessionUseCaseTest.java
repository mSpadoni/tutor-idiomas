package com.mateo.tutor.cards.application;

import static com.mateo.tutor.cards.ReviewType.AGAIN;
import static com.mateo.tutor.cards.ReviewType.GOOD;
import static com.mateo.tutor.cards.application.StudyScenario.DAY;
import static org.assertj.core.api.Assertions.assertThat;

import com.mateo.tutor.cards.ReviewType;
import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.CounterGroup;
import com.mateo.tutor.cards.domain.Level;
import com.mateo.tutor.cards.domain.QueuedCard;
import com.mateo.tutor.cards.domain.ReviewSession;
import com.mateo.tutor.cards.domain.SessionCounter;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Entrar al repaso: qué tarjetas trae, cuándo se retoma y cuándo empieza la sesión del día nuevo. */
class OpenSessionUseCaseTest {

    private final StudyScenario study = new StudyScenario();

    /** Con 30 nuevas y 3 vistas, trae las 2 pendientes y 20 nuevas. La que toca mañana queda afuera (RF-4). */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void newSessionHasAllDueCardsAndNewOnesUpToTheLimit() {
        study.addNewCards(1, 30);
        study.addSeenCard(101, DAY);
        study.addSeenCard(102, DAY.minusDays(9));
        study.addSeenCard(103, DAY.plusDays(1));

        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var view = open();

        assertThat(view.session().queue().counter()).isEqualTo(new SessionCounter(20, 0, 2));
        assertThat(view.session().startedOn()).isEqualTo(DAY);
        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada tarjeta.
        assertThat(view.session().queue().pending()).extracting(QueuedCard::cardId)
                .contains(1L, 20L, 101L, 102L).doesNotContain(21L, 103L);
        assertThat(view.group()).isEqualTo(CounterGroup.NEW);
        assertThat(view.card().content().word()).isEqualTo("word1");
        assertThat(view.card().canMarkKnown()).isTrue();
    }

    /** Sale después de responder una y vuelve el mismo día: sigue la misma sesión en la misma tarjeta (RF-13). */
    @Test
    void sameDayResumesAtTheSameCard() {
        study.addNewCards(1, 3);
        var opened = open();
        var answered = answerCurrent(opened.session(), AGAIN);

        study.moveClockTo(DAY, 23, 50);
        var resumed = open();

        assertThat(resumed.session()).isEqualTo(answered);
        assertThat(resumed.card().id()).isEqualTo(2);
        assertThat(study.sessions.count()).isEqualTo(1);
    }

    /** A las 0:10 todavía es el mismo día, porque el día empieza a las 6:00: sigue la misma sesión. */
    @Test
    void afterMidnightIsStillTheSameDay() {
        study.addNewCards(1, 3);
        study.moveClockTo(DAY, 23, 50);
        var opened = open();

        study.moveClockTo(DAY.plusDays(1), 0, 10);

        assertThat(open().session()).isEqualTo(opened.session());
    }

    /** Sale a las 5:55 sin terminar y vuelve a las 6:10: empieza la del día nuevo y la anterior queda cerrada. */
    @Test
    void comingBackAfterSixStartsTheNewDay() {
        study.addNewCards(1, 30);
        study.moveClockTo(DAY.plusDays(1), 5, 55);
        var old = open().session();
        var firstCard = answerCurrent(old, GOOD).queue().completed().getFirst();

        study.moveClockTo(DAY.plusDays(1), 6, 10);
        var renewed = open().session();

        assertThat(old.startedOn()).isEqualTo(DAY);
        assertThat(renewed.startedOn()).isEqualTo(DAY.plusDays(1));
        assertThat(renewed.id()).isNotEqualTo(old.id());
        // El día nuevo tiene sus 20 nuevas, y la que se vio ayer vuelve como pendiente.
        assertThat(renewed.queue().counter()).isEqualTo(new SessionCounter(20, 0, 1));
        assertThat(renewed.queue().pending()).contains(new QueuedCard(firstCard.cardId(), false, false));
        // findByIdForUpdate devuelve un Optional: una caja que puede estar vacía. orElseThrow: falla si lo está.
        assertThat(study.sessions.findByIdForUpdate(old.id()).orElseThrow().isFinished()).isTrue();
    }

    /** Vuelve después de tres semanas: todas las atrasadas entran, sin que cambie su nivel ni su espera (RF-39). */
    @Test
    void lateCardsKeepTheirDataUntilAnswered() {
        study.addSeenCard(1, DAY);
        study.addSeenCard(2, DAY.plusDays(2));
        var before = study.cards.findById(1);

        study.moveClockTo(DAY.plusDays(21), 12, 0);

        assertThat(open().session().queue().counter()).isEqualTo(new SessionCounter(0, 0, 2));
        assertThat(study.cards.findById(1)).isEqualTo(before);
    }

    /** Sin nada para hoy, la sesión nace terminada, sin tarjeta, y dice cuándo es el próximo repaso. */
    @Test
    void withoutCardsTheSessionIsAlreadyFinished() {
        study.addSeenCard(1, DAY.plusDays(4));

        var view = open();

        assertThat(view.session().isFinished()).isTrue();
        assertThat(view.card()).isNull();
        assertThat(view.group()).isNull();
        assertThat(view.nextReviewOn()).isEqualTo(DAY.plusDays(4));
    }

    /** Sin ninguna tarjeta repasada, no hay próxima fecha. */
    @Test
    void withoutReviewedCardsThereIsNoNextDate() {
        study.addNewCards(1, 1);

        assertThat(open().nextReviewOn()).isNull();
    }

    /** Con un fallo sin recuperar, la tarjeta avisa que "Ya la sé" va deshabilitada (RF-35). */
    @Test
    void cardWithUnrecoveredFailureCannotBeMarkedKnown() {
        study.addNewCards(1, 1);
        study.cards.save(new Card(1, 1, Level.SEEN_1, 1, 250, DAY, DAY.minusDays(1), true));

        assertThat(open().card().canMarkKnown()).isFalse();
    }

    /** Entra al repaso. */
    private SessionView open() {
        return study.openSession.openSession();
    }

    /** Guarda la respuesta a la tarjeta actual, como lo hace el caso de uso que responde. */
    private ReviewSession answerCurrent(ReviewSession session, ReviewType type) {
        long cardId = session.queue().current().orElseThrow().cardId();
        study.cards.save(new Card(
                cardId, (int) cardId, Level.SEEN_1, 1, 250, session.startedOn().plusDays(1), session.startedOn(),
                type == AGAIN));
        return study.sessions.save(session.answer(type, UUID.randomUUID()));
    }
}
