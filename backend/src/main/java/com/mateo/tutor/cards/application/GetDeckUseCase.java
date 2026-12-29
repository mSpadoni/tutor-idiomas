package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.application.port.SessionRepository;
import com.mateo.tutor.cards.application.port.StudySettingsRepository;
import com.mateo.tutor.shared.StudyDay;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Junta los datos de la pantalla inicial (RF-12). No cambia nada. */
// @Service: Spring crea un objeto de esta clase y lo entrega a quien lo pida. Marca que tiene los pasos de una acción.
@Service
public class GetDeckUseCase {

    private static final String DECK_NAME = "Palabras más frecuentes";

    private final CardRepository cards;
    private final SessionRepository sessions;
    private final StudySettingsRepository settings;
    private final DailyCards dailyCards;
    private final StudyDay studyDay;

    /** Recibe de Spring lo que necesita para leer los datos y saber qué día es. */
    public GetDeckUseCase(
            CardRepository cards, SessionRepository sessions, StudySettingsRepository settings,
            DailyCards dailyCards, StudyDay studyDay) {
        this.cards = cards;
        this.sessions = sessions;
        this.settings = settings;
        this.dailyCards = dailyCards;
        this.studyDay = studyDay;
    }

    /** Usa la sesión de hoy o, si no hay, calcula cómo sería. */
    // @Transactional(readOnly = true): todas las lecturas van juntas y no se guarda nada.
    @Transactional(readOnly = true)
    public DeckView getDeck() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var today = studyDay.today();
        // findLatest devuelve un Optional: una caja que puede estar vacía.
        // filter: la vacía si no se cumple la condición.
        // "session -> ..." es una función que recibe un dato: en este caso, la última sesión.
        var todaysSession = sessions.findLatest().filter(session -> session.startedOn().equals(today));
        // isPresent: dice si hay algo en la caja. get: lo saca.
        var queue = todaysSession.isPresent()
                ? todaysSession.get().queue()
                : dailyCards.buildQueue(today, settings.findNewCardsPerDay());

        // orElse(null): si la caja está vacía, devuelve null.
        return new DeckView(
                DECK_NAME,
                queue.counter(),
                todaysSession.isPresent() && !queue.isFinished(),
                cards.findNextReviewDate().orElse(null));
    }
}
