package com.mateo.tutor.cards.domain;

/**
 * El lugar de una tarjeta en la sesión.
 *
 * @param cardId la tarjeta
 * @param isNew  si era nueva al entrar a la sesión
 * @param failed si falló en esta sesión
 */
// record: clase para llevar datos que no cambian.
public record QueuedCard(long cardId, boolean isNew, boolean failed) {

    /** Dice en qué número del contador va. Una nueva que falló cuenta solo como fallada. */
    public CounterGroup group() {
        if (failed) {
            return CounterGroup.FAILED;
        }
        return isNew ? CounterGroup.NEW : CounterGroup.REVIEW;
    }

    /** Devuelve la misma tarjeta, marcada como fallada. */
    QueuedCard markFailed() {
        return new QueuedCard(cardId, isNew, true);
    }
}
