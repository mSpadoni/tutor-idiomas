package com.mateo.tutor.cards.application;

import static com.mateo.tutor.cards.application.StudyScenario.DAY;
import static org.assertj.core.api.Assertions.assertThat;

import com.mateo.tutor.cards.domain.SessionCounter;
import org.junit.jupiter.api.Test;

/** Los datos de la pantalla inicial: el contador de hoy, si hay una sesión empezada y la próxima fecha. */
class GetDeckUseCaseTest {

    private final StudyScenario study = new StudyScenario();

    /** Antes de empezar, muestra lo que tendría la sesión de hoy, sin crearla (RF-12). */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void beforeStartingShowsWhatTodayWouldHave() {
        study.addNewCards(1, 30);
        study.addSeenCard(101, DAY.minusDays(1));

        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var deck = study.getDeck.getDeck();

        assertThat(deck.name()).isNotBlank();
        assertThat(deck.counter()).isEqualTo(new SessionCounter(20, 0, 1));
        assertThat(deck.inProgress()).isFalse();
        assertThat(study.sessions.count()).isZero();
    }

    /** Con la sesión de hoy abierta, muestra su contador y avisa que se puede seguir. */
    @Test
    void openSessionIsShownAsInProgress() {
        study.addNewCards(1, 3);
        study.openSession.openSession();

        var deck = study.getDeck.getDeck();

        assertThat(deck.counter()).isEqualTo(new SessionCounter(3, 0, 0));
        assertThat(deck.inProgress()).isTrue();
    }

    /** Al otro día, la sesión de ayer sin terminar no cuenta: muestra lo que toca hoy. */
    @Test
    void yesterdaysSessionIsNotInProgress() {
        study.addNewCards(1, 3);
        study.openSession.openSession();

        study.moveClockTo(DAY.plusDays(1), 6, 10);

        assertThat(study.getDeck.getDeck().inProgress()).isFalse();
    }

    /** Sin nada para hoy, el contador va en cero y dice cuándo es el próximo repaso. */
    @Test
    void upToDateDeckTellsTheNextReview() {
        study.addSeenCard(1, DAY.plusDays(4));

        var deck = study.getDeck.getDeck();

        assertThat(deck.counter()).isEqualTo(new SessionCounter(0, 0, 0));
        assertThat(deck.nextReviewOn()).isEqualTo(DAY.plusDays(4));
    }
}
