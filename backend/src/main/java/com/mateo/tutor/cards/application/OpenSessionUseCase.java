package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.SessionRepository;
import com.mateo.tutor.cards.application.port.StudySettingsRepository;
import com.mateo.tutor.cards.domain.ReviewSession;
import com.mateo.tutor.shared.StudyDay;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Empieza la sesión de hoy o sigue la que está abierta (RF-4, RF-13 y RF-14). */
// @Service: Spring crea un objeto de esta clase y lo entrega a quien lo pida. Marca que tiene los pasos de una acción.
@Service
public class OpenSessionUseCase {

    private final SessionRepository sessions;
    private final StudySettingsRepository settings;
    private final DailyCards dailyCards;
    private final SessionViewBuilder viewBuilder;
    private final StudyDay studyDay;

    /** Recibe de Spring lo que necesita para buscar, armar y guardar la sesión. */
    public OpenSessionUseCase(
            SessionRepository sessions, StudySettingsRepository settings, DailyCards dailyCards,
            SessionViewBuilder viewBuilder, StudyDay studyDay) {
        this.sessions = sessions;
        this.settings = settings;
        this.dailyCards = dailyCards;
        this.viewBuilder = viewBuilder;
        this.studyDay = studyDay;
    }

    /** Devuelve la sesión de hoy. Si no existe, cierra la anterior y arma una nueva. */
    // @Transactional: todo lo que el método guarda en la base se confirma junto, al terminar. Si falla, se deshace.
    @Transactional
    public SessionView openSession() {
        // Va primero porque también hace esperar a otro pedido igual: el segundo ya encuentra la sesión creada.
        int newCardsPerDay = settings.findNewCardsPerDayForUpdate();
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var today = studyDay.today();
        // findLatestForUpdate devuelve un Optional: una caja que puede estar vacía. isPresent: dice si hay algo.
        // get: lo saca.
        var latest = sessions.findLatestForUpdate();

        if (latest.isPresent() && !latest.get().startedOn().isBefore(today)) {
            return viewBuilder.build(latest.get());
        }

        // Entrar de nuevo después de las 6:00 quiere decir que salió: la sesión de ayer se termina acá (RF-14).
        // filter: vacía la caja si no se cumple la condición. ifPresent: ejecuta la función solo si hay algo adentro.
        // "session -> ..." es una función que recibe un dato: en este caso, la última sesión.
        latest.filter(session -> !session.isFinished()).ifPresent(session -> sessions.save(session.close()));

        var queue = dailyCards.buildQueue(today, newCardsPerDay);
        return viewBuilder.build(sessions.save(ReviewSession.start(today, queue)));
    }
}
