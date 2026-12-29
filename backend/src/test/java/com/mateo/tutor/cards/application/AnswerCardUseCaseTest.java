package com.mateo.tutor.cards.application;

import static com.mateo.tutor.cards.ReviewType.AGAIN;
import static com.mateo.tutor.cards.ReviewType.GOOD;
import static com.mateo.tutor.cards.ReviewType.KNOWN;
import static com.mateo.tutor.cards.application.StudyScenario.DAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mateo.tutor.cards.CardReviewed;
import com.mateo.tutor.cards.ReviewType;
import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.Level;
import com.mateo.tutor.cards.domain.SessionCounter;
import com.mateo.tutor.cards.errors.KnownNotAllowedException;
import com.mateo.tutor.cards.errors.OutdatedSessionException;
import com.mateo.tutor.cards.errors.SessionNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Responder una tarjeta: qué se guarda, qué aviso sale y cuándo se rechaza. */
class AnswerCardUseCaseTest {

    private final StudyScenario study = new StudyScenario();
    // Los avisos publicados, en orden.
    private final List<Object> published = new ArrayList<>();
    // "published::add" es una función corta: reemplaza al que publica avisos y los anota en la lista.
    private final AnswerCardUseCase answerCard = new AnswerCardUseCase(
            study.cards, study.sessions, study.viewBuilder, study.studyDay, study.clock, published::add);

    /** Acierta una vista 4 a tiempo: guarda sus datos nuevos, avanza y publica un aviso con el antes y el después. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void goodSavesTheCardMovesOnAndPublishes() {
        study.addSeenCard(1, DAY);
        study.addSeenCard(2, DAY);
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var opened = open();

        var view = answer(opened, GOOD);

        assertThat(study.cards.findById(1)).contains(
                new Card(1, 1, Level.SEEN_5, 50, 250, DAY.plusDays(50), DAY.minusDays(60), false));
        assertThat(view.card().id()).isEqualTo(2);
        assertThat(view.session().version()).isEqualTo(opened.session().version() + 1);
        assertThat(view.session().queue().counter()).isEqualTo(new SessionCounter(0, 0, 1));

        assertThat(published).hasSize(1);
        var review = (CardReviewed) published.getFirst();
        // El id del aviso es al azar: se copia para poder comparar todo lo demás de una vez.
        assertThat(review).isEqualTo(new CardReviewed(
                review.reviewId(), 1, GOOD, study.clock.instant(), 4, 5, 20, 50, 250, 250));
    }

    /** Falla dos veces y acierta: se publican tres avisos, pero solo el primero cambia la tarjeta (RF-20, 22 y 29). */
    @Test
    void everyAnswerIsPublishedEvenIfTheCardDoesNotChange() {
        study.addSeenCard(1, DAY);

        var view = answer(answer(answer(open(), AGAIN), AGAIN), GOOD);

        assertThat(view.session().isFinished()).isTrue();
        assertThat(published).extracting("type").containsExactly(AGAIN, AGAIN, GOOD);
        assertThat(published).extracting("levelBefore").containsExactly(4, 3, 3);
        assertThat(published).extracting("levelAfter").containsExactly(3, 3, 3);
        assertThat(published).extracting("easeAfter").containsExactly(230, 230, 230);
        assertThat(published).extracting("reviewId").doesNotHaveDuplicates();
    }

    /** Falla con otras 6 en la cola: vuelve después de 5, y el contador la pasa a falladas (RF-9 y RF-19). */
    @Test
    void failedCardComesBackAfterFiveOthers() {
        for (int id = 1; id <= 7; id++) {
            study.addSeenCard(id, DAY);
        }

        var view = answer(open(), AGAIN);

        assertThat(view.session().queue().counter()).isEqualTo(new SessionCounter(0, 1, 6));
        assertThat(view.session().queue().pending().get(5).cardId()).isEqualTo(1);
    }

    /** Al terminar, dice cuántas tarjetas se repasaron, sin contar dos veces la fallada, y la próxima fecha (RF-15). */
    @Test
    void finishedSessionTellsCountAndNextReview() {
        study.addSeenCard(1, DAY);
        study.addSeenCard(2, DAY);

        // Falla la 1, acierta la 2 (50 días) y acierta la 1, que vuelve mañana.
        var view = answer(answer(answer(open(), AGAIN), GOOD), GOOD);

        assertThat(view.session().isFinished()).isTrue();
        assertThat(view.card()).isNull();
        assertThat(view.group()).isNull();
        assertThat(view.session().queue().reviewedCount()).isEqualTo(2);
        assertThat(view.nextReviewOn()).isEqualTo(DAY.plusDays(1));
    }

    /** Acierta con 4 días de atraso: 20 días por 2,50 son 50, menos el 20 %, 40 (RF-23). */
    @Test
    void lateAnswerShortensTheInterval() {
        study.addSeenCard(1, DAY.minusDays(4));

        answer(open(), GOOD);

        // findById devuelve un Optional: una caja que puede estar vacía. orElseThrow: falla si lo está.
        assertThat(study.cards.findById(1).orElseThrow().intervalDays()).isEqualTo(40);
    }

    /** "Ya la sé" en una nueva: queda aprendida y cuenta en el límite de nuevas de hoy (RF-26 y RF-27). */
    @Test
    void knownNewCardCountsInTheDailyLimit() {
        study.settings.saveNewCardsPerDay(2);
        study.addNewCards(1, 10);

        answer(open(), KNOWN);

        assertThat(study.cards.findById(1).orElseThrow().level()).isEqualTo(Level.LEARNED);
        // Con un límite de 3 y una ya usada, quedan 2.
        study.changeNewLimit.changeNewLimit(3);
        assertThat(open().session().queue().counter()).isEqualTo(new SessionCounter(2, 0, 0));
        assertThat((CardReviewed) published.getFirst())
                .extracting(CardReviewed::levelBefore, CardReviewed::intervalBefore, CardReviewed::easeBefore)
                .containsExactly(0, 0, 0);
    }

    /** La misma respuesta llega dos veces: la segunda devuelve lo mismo y no registra nada (RF-30). */
    @Test
    void repeatedAnswerIsRegisteredOnce() {
        study.addSeenCard(1, DAY);
        study.addSeenCard(2, DAY);
        var opened = open();
        var answerId = UUID.randomUUID();

        var first = send(opened, answerId, GOOD);
        var cardAfterFirst = study.cards.findById(1);
        var second = send(opened, answerId, GOOD);

        assertThat(second).isEqualTo(first);
        assertThat(study.cards.findById(1)).isEqualTo(cardAfterFirst);
        assertThat(published).hasSize(1);
    }

    /** La app abierta en dos lugares: cuenta la primera respuesta y la del otro lugar se rechaza. */
    @Test
    void answerWithAnOldVersionIsRejected() {
        study.addSeenCard(1, DAY);
        study.addSeenCard(2, DAY);
        var opened = open();
        answer(opened, GOOD);

        assertOutdated(opened, AGAIN);
    }

    /** Con la versión correcta pero otra tarjeta, también se rechaza. */
    @Test
    void answerToAnotherCardIsRejected() {
        study.addSeenCard(1, DAY);
        study.addSeenCard(2, DAY);
        var session = open().session();

        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatThrownBy(() -> answerCard.answer(
                session.id(), UUID.randomUUID(), session.version(), 2, GOOD))
                .isInstanceOf(OutdatedSessionException.class);
        assertThat(published).isEmpty();
    }

    /** Una sesión que no existe se rechaza. */
    @Test
    void unknownSessionIsRejected() {
        assertThatThrownBy(() -> answerCard.answer(99, UUID.randomUUID(), 1, 1, GOOD))
                .isInstanceOf(SessionNotFoundException.class);
    }

    /** "Ya la sé" en una tarjeta recién fallada se rechaza, y la sesión sigue igual (RF-35). */
    @Test
    void knownAfterFailingIsRejected() {
        study.addSeenCard(1, DAY);
        var failed = answer(open(), AGAIN);

        assertThatThrownBy(() -> answer(failed, KNOWN)).isInstanceOf(KnownNotAllowedException.class);

        assertThat(study.sessions.findLatest()).contains(failed.session());
        assertThat(published).hasSize(1);
    }

    /**
     * Empieza a las 5:50 y responde a las 6:10: cuenta para el día en que empezó (RF-36). La que falla vuelve en
     * la sesión del día nuevo, que ya empezó.
     */
    @Test
    void answersAfterSixCountForTheDayTheSessionStarted() {
        study.addNewCards(1, 1);
        study.addSeenCard(2, DAY.minusDays(2));
        study.moveClockTo(DAY.plusDays(1), 5, 50);
        var opened = open();

        study.moveClockTo(DAY.plusDays(1), 6, 10);
        var view = answer(answer(opened, AGAIN), GOOD);

        var newCard = study.cards.findById(1).orElseThrow();
        assertThat(newCard.firstSeenOn()).isEqualTo(DAY);
        assertThat(newCard.nextReviewOn()).isEqualTo(DAY.plusDays(1));
        // 2 días de atraso contados hasta el día de la sesión: con el día nuevo serían 3 y daría 40.
        assertThat(study.cards.findById(2).orElseThrow().intervalDays()).isEqualTo(50);
        // El momento del aviso es el real.
        assertThat(((CardReviewed) published.getFirst()).reviewedAt()).isEqualTo(study.clock.instant());

        assertThat(answer(view, GOOD).session().isFinished()).isTrue();
        assertThat(open().session().queue().counter()).isEqualTo(new SessionCounter(0, 0, 1));
    }

    /** Dos cambios de día después, la sesión ya no acepta respuestas (RF-14). */
    @Test
    void sessionStopsAcceptingAnswersAtTheSecondDayChange() {
        study.addSeenCard(1, DAY);
        var opened = open();

        study.moveClockTo(DAY.plusDays(2), 6, 0);

        assertOutdated(opened, GOOD);
    }

    /** Si ya empezó la sesión del día nuevo, la anterior no acepta más respuestas. */
    @Test
    void closedSessionRejectsAnswers() {
        study.addSeenCard(1, DAY);
        var old = open();
        study.moveClockTo(DAY.plusDays(1), 6, 10);
        open();

        assertOutdated(old, GOOD);
    }

    /** Entra al repaso. */
    private SessionView open() {
        return study.openSession.openSession();
    }

    /** Responde la tarjeta que se está mostrando, con un id nuevo. */
    private SessionView answer(SessionView view, ReviewType type) {
        return send(view, UUID.randomUUID(), type);
    }

    /** Manda una respuesta con ese id, con la versión y la tarjeta que se ven en la pantalla. */
    private SessionView send(SessionView view, UUID answerId, ReviewType type) {
        return answerCard.answer(view.session().id(), answerId, view.session().version(), view.card().id(), type);
    }

    /** Comprueba que la respuesta se rechace por desactualizada y que no se publique ningún aviso más. */
    private void assertOutdated(SessionView view, ReviewType type) {
        int publishedBefore = published.size();
        assertThatThrownBy(() -> answer(view, type)).isInstanceOf(OutdatedSessionException.class);
        assertThat(published).hasSize(publishedBefore);
    }
}
