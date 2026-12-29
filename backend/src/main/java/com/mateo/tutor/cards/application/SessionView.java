package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.domain.CardContent;
import com.mateo.tutor.cards.domain.CounterGroup;
import com.mateo.tutor.cards.domain.ReviewSession;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * Lo que se muestra de una sesión.
 *
 * @param session      la sesión, ya guardada
 * @param group        el grupo del contador de la tarjeta actual, o null si terminó
 * @param card         la tarjeta actual, o null si terminó
 * @param nextReviewOn la fecha más cercana en la que toca repasar algo, o null si no se repasó ninguna
 */
// record: clase para llevar datos que no cambian. @Nullable: avisa que el valor puede ser null.
public record SessionView(
        ReviewSession session, @Nullable CounterGroup group, @Nullable CurrentCard card,
        @Nullable LocalDate nextReviewOn) {

    /**
     * La tarjeta que se está mostrando.
     *
     * @param id           la identifica
     * @param content      lo que está escrito en ella
     * @param canMarkKnown si se puede usar "Ya la sé" (RF-35)
     */
    public record CurrentCard(long id, CardContent content, boolean canMarkKnown) {
    }
}
