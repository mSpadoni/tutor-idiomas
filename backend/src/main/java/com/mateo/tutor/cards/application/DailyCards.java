package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.SessionQueue;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Component;

/** Elige las tarjetas de un día. Lo comparten el mazo, que solo las cuenta, y la sesión, que las muestra. */
// @Component: Spring crea un objeto de esta clase y lo entrega a quien lo pida.
@Component
class DailyCards {

    private final CardRepository cards;

    /** Recibe de Spring el repositorio de tarjetas. */
    DailyCards(CardRepository cards) {
        this.cards = cards;
    }

    /** Arma la cola de ese día: todas las pendientes y las nuevas que entran en el límite (RF-4). */
    SessionQueue buildQueue(LocalDate day, int newCardsPerDay) {
        return SessionQueue.create(cards.findDue(day), findNewCards(day, newCardsPerDay));
    }

    /** Trae las nuevas que todavía entran en el límite de ese día, sin contar las que ya se vieron. */
    List<Card> findNewCards(LocalDate day, int newCardsPerDay) {
        // Si se bajó el límite, puede haber más vistas que las permitidas: en ese caso, no entra ninguna.
        return cards.findNew(Math.max(0, newCardsPerDay - cards.countFirstSeenOn(day)));
    }
}
