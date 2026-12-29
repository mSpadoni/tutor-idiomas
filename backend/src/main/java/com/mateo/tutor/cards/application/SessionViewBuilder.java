package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.domain.QueuedCard;
import com.mateo.tutor.cards.domain.ReviewSession;
import org.springframework.stereotype.Component;

/** Arma lo que se muestra de una sesión. Lo comparten abrir el repaso y responder, que devuelven lo mismo. */
// @Component: Spring crea un objeto de esta clase y lo entrega a quien lo pida.
@Component
class SessionViewBuilder {

    private final CardRepository cards;

    /** Recibe de Spring el repositorio de tarjetas. */
    SessionViewBuilder(CardRepository cards) {
        this.cards = cards;
    }

    /** Junta la sesión con su tarjeta actual y con la fecha del próximo repaso (RF-15). */
    SessionView build(ReviewSession session) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        // Optional: una caja que puede estar vacía. map trabaja con lo que hay adentro, si hay algo.
        // orElse(null): si la caja está vacía, devuelve null.
        var current = session.queue().current();
        // "Clase::método" es una función corta: en este caso, le pide su grupo a la tarjeta.
        // "queued -> ..." es una función que recibe un dato: en este caso, la tarjeta actual.
        return new SessionView(
                session,
                current.map(QueuedCard::group).orElse(null),
                current.map(queued -> findCurrentCard(queued.cardId())).orElse(null),
                cards.findNextReviewDate().orElse(null));
    }

    /** Busca los datos de la tarjeta actual. */
    private SessionView.CurrentCard findCurrentCard(long cardId) {
        // orElseThrow: falla si no existe. No debería pasar, porque las tarjetas nunca se borran.
        var card = cards.findById(cardId).orElseThrow();
        var content = cards.findContent(cardId).orElseThrow();
        return new SessionView.CurrentCard(cardId, content, card.canBeMarkedKnown());
    }
}
