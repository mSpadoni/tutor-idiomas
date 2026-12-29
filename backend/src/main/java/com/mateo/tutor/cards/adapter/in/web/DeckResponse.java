package com.mateo.tutor.cards.adapter.in.web;

import com.mateo.tutor.cards.application.DeckView;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** El mazo, como lo recibe la pantalla inicial. La fecha viaja como texto: "2026-12-29". */
// record: clase para llevar datos que no cambian. Spring la convierte en JSON con esos mismos nombres.
// @Nullable: avisa que el valor puede ser null.
record DeckResponse(String name, CounterResponse counter, boolean inProgress, @Nullable LocalDate nextReviewOn) {

    /** Copia los datos del mazo. */
    static DeckResponse of(DeckView deck) {
        return new DeckResponse(
                deck.name(), CounterResponse.of(deck.counter()), deck.inProgress(), deck.nextReviewOn());
    }
}
