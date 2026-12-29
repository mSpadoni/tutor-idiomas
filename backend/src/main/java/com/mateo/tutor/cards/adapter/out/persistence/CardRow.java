package com.mateo.tutor.cards.adapter.out.persistence;

import com.mateo.tutor.cards.domain.Card;
import org.jspecify.annotations.Nullable;

/**
 * El resultado de una consulta: una tarjeta y su progreso.
 *
 * @param word     lo que está escrito en la tarjeta
 * @param progress el avance, o null si nunca se respondió
 */
// record: clase para llevar datos que no cambian. @Nullable: avisa que el valor puede ser null.
record CardRow(WordCardEntity word, @Nullable CardProgressEntity progress) {

    /** Une las dos filas en la tarjeta que usan las reglas. Sin progreso, es nueva. */
    Card toCard() {
        return progress == null ? Card.createNew(word.id(), word.rank()) : progress.toCard(word.rank());
    }
}
