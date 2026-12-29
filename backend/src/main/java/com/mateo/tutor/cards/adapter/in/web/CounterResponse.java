package com.mateo.tutor.cards.adapter.in.web;

import com.mateo.tutor.cards.domain.SessionCounter;

/** El contador, como lo recibe la pantalla: nuevas, falladas y para repasar (RF-9). */
// record: clase para llevar datos que no cambian. Spring la convierte en JSON con esos mismos nombres.
record CounterResponse(int newCards, int failed, int toReview) {

    /** Copia los números del contador. */
    static CounterResponse of(SessionCounter counter) {
        return new CounterResponse(counter.newCards(), counter.failed(), counter.toReview());
    }
}
