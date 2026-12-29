package com.mateo.tutor.cards.adapter.out.persistence;

import com.mateo.tutor.cards.domain.QueuedCard;
import jakarta.persistence.Embeddable;

/**
 * Una fila de session_card: el lugar de una tarjeta en la sesión.
 *
 * @param cardId    la tarjeta
 * @param isNew     si era nueva al entrar a la sesión
 * @param failed    si falló en esta sesión
 * @param completed si ya se terminó
 */
// record: clase para llevar datos que no cambian.
// @Embeddable: datos que viven dentro de otra entidad y no tienen id propio. Acá, dentro de una sesión.
@Embeddable
record SessionCardRow(long cardId, boolean isNew, boolean failed, boolean completed) {

    /** Crea la fila de una tarjeta de la cola. */
    static SessionCardRow of(QueuedCard card, boolean completed) {
        return new SessionCardRow(card.cardId(), card.isNew(), card.failed(), completed);
    }

    /** Devuelve la tarjeta como la usa la cola. */
    QueuedCard toQueuedCard() {
        return new QueuedCard(cardId, isNew, failed);
    }
}
