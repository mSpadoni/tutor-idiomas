package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.SessionRepository;
import com.mateo.tutor.cards.application.port.StudySettingsRepository;
import com.mateo.tutor.cards.domain.ReviewSession;
import com.mateo.tutor.cards.errors.InvalidNewLimitException;
import com.mateo.tutor.shared.StudyDay;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cambia cuántas nuevas se ven por día y acomoda la sesión en curso (RF-7 y RF-8). */
// @Service: Spring crea un objeto de esta clase y lo entrega a quien lo pida. Marca que tiene los pasos de una acción.
@Service
public class ChangeNewLimitUseCase {

    private static final int MIN_LIMIT = 1;
    private static final int MAX_LIMIT = 999;

    private final SessionRepository sessions;
    private final StudySettingsRepository settings;
    private final DailyCards dailyCards;
    private final StudyDay studyDay;

    /** Recibe de Spring lo que necesita para guardar el límite y cambiar la sesión. */
    public ChangeNewLimitUseCase(
            SessionRepository sessions, StudySettingsRepository settings, DailyCards dailyCards, StudyDay studyDay) {
        this.sessions = sessions;
        this.settings = settings;
        this.dailyCards = dailyCards;
        this.studyDay = studyDay;
    }

    /** Guarda el límite si es válido. Si hay una sesión en curso, agrega o saca nuevas en el momento. */
    // @Transactional: todo lo que el método guarda en la base se confirma junto, al terminar. Si falla, se deshace.
    @Transactional
    public void changeNewLimit(int newLimit) {
        if (newLimit < MIN_LIMIT || newLimit > MAX_LIMIT) {
            throw new InvalidNewLimitException();
        }
        settings.saveNewCardsPerDay(newLimit);
        // findLatestForUpdate devuelve un Optional: una caja que puede estar vacía.
        // filter: la vacía si no se cumple la condición. ifPresent: ejecuta la función solo si hay algo adentro.
        // "this::método" es una función corta: llama a ese método de este mismo objeto.
        // "session -> ..." es una función que recibe un dato: en este caso, la sesión encontrada.
        sessions.findLatestForUpdate()
                .filter(this::isInUse)
                .ifPresent(session -> sessions.save(refillNewCards(session, newLimit)));
    }

    /** Dice si la sesión es la de hoy, aunque haya terminado, o una de ayer que sigue abierta (RF-8 y RF-36). */
    private boolean isInUse(ReviewSession session) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var today = studyDay.today();
        return session.startedOn().equals(today) || session.acceptsAnswersOn(today);
    }

    /** Vuelve a elegir las nuevas de la sesión. Cuenta las ya vistas en el día en que empezó (RF-36). */
    private ReviewSession refillNewCards(ReviewSession session, int newLimit) {
        var newCards = dailyCards.findNewCards(session.startedOn(), newLimit);
        return session.withQueue(session.queue().withNewCards(newCards));
    }
}
