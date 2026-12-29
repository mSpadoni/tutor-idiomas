package com.mateo.tutor.cards.adapter.in.web;

import com.mateo.tutor.cards.application.SessionView;
import com.mateo.tutor.cards.domain.CounterGroup;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/** La sesión, como la recibe la pantalla de repaso. Cuando termina, group y card son null. */
// record: clase para llevar datos que no cambian. Spring la convierte en JSON con esos mismos nombres.
// @Nullable: avisa que el valor puede ser null.
record SessionResponse(
        long id, int version, boolean finished, @Nullable CounterGroup group, @Nullable CardResponse card,
        CounterResponse counter, int reviewedCount, @Nullable LocalDate nextReviewOn) {

    /** Copia los datos de la sesión y de su tarjeta actual. */
    static SessionResponse of(SessionView view) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var session = view.session();
        return new SessionResponse(
                session.id(), session.version(), session.isFinished(), view.group(),
                view.card() == null ? null : CardResponse.of(view.card()),
                CounterResponse.of(session.queue().counter()), session.queue().reviewedCount(), view.nextReviewOn());
    }

    /** La tarjeta actual. canMarkKnown dice si "Ya la sé" se puede tocar. */
    record CardResponse(
            long id, String word, String ipa, String meaning, String exampleEn, String exampleEs,
            boolean canMarkKnown) {

        /** Copia lo que está escrito en la tarjeta. */
        static CardResponse of(SessionView.CurrentCard card) {
            var content = card.content();
            return new CardResponse(card.id(), content.word(), content.ipa(), content.meaning(),
                    content.exampleEn(), content.exampleEs(), card.canMarkKnown());
        }
    }
}
