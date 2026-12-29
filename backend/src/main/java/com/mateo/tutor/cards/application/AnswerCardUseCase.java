package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.CardReviewed;
import com.mateo.tutor.cards.ReviewType;
import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.application.port.SessionRepository;
import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.QueuedCard;
import com.mateo.tutor.cards.domain.ReviewSchedule;
import com.mateo.tutor.cards.domain.ReviewSession;
import com.mateo.tutor.cards.errors.OutdatedSessionException;
import com.mateo.tutor.cards.errors.SessionNotFoundException;
import com.mateo.tutor.shared.StudyDay;
import java.time.Clock;
import java.util.UUID;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Procesa una respuesta: cambia la tarjeta, avanza la sesión y avisa a los demás módulos. */
// @Service: Spring crea un objeto de esta clase y lo entrega a quien lo pida. Marca que tiene los pasos de una acción.
@Service
public class AnswerCardUseCase {

    private final CardRepository cards;
    private final SessionRepository sessions;
    private final SessionViewBuilder viewBuilder;
    private final StudyDay studyDay;
    private final Clock clock;
    // ApplicationEventPublisher: publica avisos, sin saber quién los escucha.
    private final ApplicationEventPublisher events;

    /** Recibe de Spring los repositorios, el reloj y el que publica los avisos. */
    public AnswerCardUseCase(
            CardRepository cards, SessionRepository sessions, SessionViewBuilder viewBuilder,
            StudyDay studyDay, Clock clock, ApplicationEventPublisher events) {
        this.cards = cards;
        this.sessions = sessions;
        this.viewBuilder = viewBuilder;
        this.studyDay = studyDay;
        this.clock = clock;
        this.events = events;
    }

    /**
     * Aplica la respuesta a la tarjeta actual y devuelve la sesión actualizada.
     *
     * @param answerId identifica la respuesta: si llega dos veces, se registra una sola (RF-30)
     * @param version  la versión de la sesión que se veía al responder
     * @param cardId   la tarjeta que se veía al responder
     */
    // @Transactional: la tarjeta, la sesión y el aviso se guardan juntos, al terminar. Si algo falla, se deshace.
    @Transactional
    public SessionView answer(long sessionId, UUID answerId, int version, long cardId, ReviewType type) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        // findByIdForUpdate devuelve un Optional: una caja que puede estar vacía. orElseThrow: falla si lo está.
        // "Clase::new" es una función corta: crea el error, solo si hace falta.
        var session = sessions.findByIdForUpdate(sessionId).orElseThrow(SessionNotFoundException::new);
        if (answerId.equals(session.lastAnswerId())) {
            // Ya se guardó: la pantalla reintentó porque no le llegó la respuesta. Se le devuelve cómo quedó.
            return viewBuilder.build(session);
        }

        var current = findExpectedCard(session, version, cardId);
        var before = cards.findById(cardId).orElseThrow();
        // La fecha es la del día en que empezó la sesión, aunque ya hayan pasado las 6:00 (RF-36).
        var after = ReviewSchedule.answer(before, type, session.startedOn(), current.failed());

        cards.save(after);
        var updated = sessions.save(session.answer(type, answerId));
        events.publishEvent(createReview(before, after, type));
        return viewBuilder.build(updated);
    }

    /** Devuelve la tarjeta actual, si la respuesta es para ella y la sesión todavía sirve. Si no, falla. */
    private QueuedCard findExpectedCard(ReviewSession session, int version, long cardId) {
        if (session.version() != version || !session.acceptsAnswersOn(studyDay.today())) {
            throw new OutdatedSessionException();
        }
        // filter: vacía la caja si la tarjeta es otra. orElseThrow: falla si quedó vacía.
        // "card -> ..." es una función que recibe un dato: en este caso, la tarjeta actual.
        return session.queue().current()
                .filter(card -> card.cardId() == cardId)
                .orElseThrow(OutdatedSessionException::new);
    }

    /** Arma el aviso con los datos de la tarjeta antes y después (RF-29). */
    private CardReviewed createReview(Card before, Card after, ReviewType type) {
        // El id se crea acá y no se usa answerId, que viene de afuera: si una pantalla con un error lo repitiera
        // en otra respuesta, el historial la tomaría como ya guardada y se perdería.
        return new CardReviewed(
                UUID.randomUUID(), before.id(), type, clock.instant(),
                before.level().number(), after.level().number(),
                before.intervalDays(), after.intervalDays(),
                before.ease(), after.ease());
    }
}
