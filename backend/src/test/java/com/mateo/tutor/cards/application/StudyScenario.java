package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.CardContent;
import com.mateo.tutor.cards.domain.Level;
import com.mateo.tutor.shared.StudyDay;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.stream.IntStream;

/**
 * Lo que necesitan los tests de los casos de uso: repositorios en memoria, un reloj que se puede mover y
 * tarjetas inventadas. El servidor está en UTC y el usuario, en Buenos Aires.
 */
class StudyScenario {

    static final LocalDate DAY = LocalDate.of(2027, 3, 10);
    private static final ZoneId USER_ZONE = ZoneId.of("America/Argentina/Buenos_Aires");

    final InMemoryCardRepository cards = new InMemoryCardRepository();
    final InMemorySessionRepository sessions = new InMemorySessionRepository();
    final InMemoryStudySettingsRepository settings = new InMemoryStudySettingsRepository();
    final AdjustableClock clock = new AdjustableClock();
    final StudyDay studyDay = new StudyDay(clock, USER_ZONE);
    final DailyCards dailyCards = new DailyCards(cards);
    final SessionViewBuilder viewBuilder = new SessionViewBuilder(cards);

    final OpenSessionUseCase openSession =
            new OpenSessionUseCase(sessions, settings, dailyCards, viewBuilder, studyDay);
    final ChangeNewLimitUseCase changeNewLimit = new ChangeNewLimitUseCase(sessions, settings, dailyCards, studyDay);
    final ImportCardsUseCase importCards = new ImportCardsUseCase(cards, sessions, settings);
    final GetDeckUseCase getDeck = new GetDeckUseCase(cards, sessions, settings, dailyCards, studyDay);

    /** Empieza el 10 de marzo a las 12:00 del usuario, sin tarjetas. */
    StudyScenario() {
        moveClockTo(DAY, 12, 0);
    }

    /** Agrega tarjetas nuevas con puestos (e ids) seguidos, los dos extremos incluidos. */
    void addNewCards(int firstRank, int lastRank) {
        // IntStream.rangeClosed: recorre los números, incluidos los dos extremos.
        // mapToObj: crea un objeto con cada uno.
        // "rank -> ..." es una función que recibe un dato: en este caso, cada puesto.
        // "Clase::método" y "objeto::método" son funciones cortas: en este caso, agrega cada contenido al repositorio.
        IntStream.rangeClosed(firstRank, lastRank)
                .mapToObj(rank -> content(rank, "word" + rank))
                .forEach(cards::addOrCorrect);
    }

    /** Crea el contenido completo de una tarjeta inventada. */
    static CardContent content(int rank, String word) {
        return new CardContent(rank, word, "/ipa/", "significado", "Example.", "Ejemplo.", "Prueba");
    }

    /** Agrega una tarjeta en vista 4, con 20 días de espera y facilidad 2,50, que toca en esa fecha. */
    void addSeenCard(int rank, LocalDate nextReviewOn) {
        addNewCards(rank, rank);
        cards.save(new Card(rank, rank, Level.SEEN_4, 20, 250, nextReviewOn, DAY.minusDays(60), false));
    }

    /** Mueve el reloj a esa fecha y hora del usuario. */
    void moveClockTo(LocalDate date, int hour, int minute) {
        clock.now = LocalDateTime.of(date, LocalTime.of(hour, minute)).atZone(USER_ZONE).toInstant();
    }

    /** Un reloj que da siempre la hora que le puso el test. */
    // extends Clock: hereda de la clase de reloj de Java, así se puede usar en lugar del verdadero.
    static class AdjustableClock extends Clock {

        private Instant now;

        /** Devuelve la hora que puso el test. */
        // @Override: reemplaza un método de la clase de la que hereda.
        @Override
        public Instant instant() {
            return now;
        }

        /** Devuelve la zona del reloj: UTC, como el servidor. */
        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        /** Devuelve la misma hora vista desde otra zona. */
        @Override
        public Clock withZone(ZoneId zone) {
            // Clock.fixed: reloj detenido en un momento.
            return Clock.fixed(now, zone);
        }
    }
}
