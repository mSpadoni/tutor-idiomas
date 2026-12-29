package com.mateo.tutor.cards.domain;

import com.mateo.tutor.cards.ReviewType;
import com.mateo.tutor.cards.errors.KnownNotAllowedException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Qué le hace cada botón a una tarjeta. Los días de espera los calcula {@link IntervalCalculator}.
 *
 * <p>Son funciones puras: con los mismos datos dan siempre el mismo resultado. Por eso reciben la fecha de hoy
 * en lugar de leer el reloj.
 */
public final class ReviewSchedule {

    // Facilidad multiplicada por 100, porque los decimales de Java no son exactos.
    private static final int INITIAL_EASE = 250;
    private static final int MIN_EASE = 130;
    private static final int MAX_EASE = 300;
    private static final int EASE_LOST_BY_FAILING = 20;

    /** Privado para que nadie cree objetos de esta clase: solo tiene funciones. */
    private ReviewSchedule() {
    }

    /**
     * Devuelve la tarjeta como queda después de responder.
     *
     * @param today           el día en que empezó la sesión
     * @param failedInSession si ya falló en esta sesión, es decir, si esto es una repetición
     */
    public static Card answer(Card card, ReviewType type, LocalDate today, boolean failedInSession) {
        // El primer fallo ya la programó: las repeticiones no la cambian (RF-20 y RF-22).
        // "Ya la sé" sigue de largo para que markKnown la rechace (RF-35).
        if (failedInSession && type != ReviewType.KNOWN) {
            return card;
        }
        // switch como valor: devuelve el resultado del caso que coincide. No lleva default (el caso para todo lo
        // demás) a propósito: así, si se agrega un botón, esto no compila hasta escribir qué hace.
        return switch (type) {
            case AGAIN -> fail(card, today);
            case GOOD -> pass(card, today);
            case KNOWN -> markKnown(card, today);
        };
    }

    /** "Otra vez": baja un nivel y la facilidad, y la espera vuelve a 1 día (RF-20). */
    private static Card fail(Card card, LocalDate today) {
        if (card.isNew()) {
            return startLearning(card, true, today);
        }
        int ease = Math.max(MIN_EASE, card.ease() - EASE_LOST_BY_FAILING);
        return reschedule(card, card.level().lower(), IntervalCalculator.FIRST_INTERVAL_DAYS, ease, true, today);
    }

    /** "Bien": sube un nivel y alarga la espera, sin cambiar la facilidad (RF-17 y RF-23). */
    private static Card pass(Card card, LocalDate today) {
        if (card.isNew()) {
            return startLearning(card, false, today);
        }
        long daysLate = ChronoUnit.DAYS.between(card.nextReviewOn(), today);
        int interval = IntervalCalculator.afterPassing(card.intervalDays(), card.ease(), daysLate);
        return reschedule(card, card.level().raise(), interval, card.ease(), false, today);
    }

    /** "Ya la sé": aprendida, facilidad máxima y el triple de espera (RF-26). */
    private static Card markKnown(Card card, LocalDate today) {
        if (!card.canBeMarkedKnown()) {
            throw new KnownNotAllowedException();
        }
        // Una nueva todavía no tiene espera: cuenta como si fuera de 1 día.
        int currentInterval = card.isNew() ? IntervalCalculator.FIRST_INTERVAL_DAYS : card.intervalDays();
        int interval = IntervalCalculator.afterMarkingKnown(currentInterval);
        return reschedule(card, Level.LEARNED, interval, MAX_EASE, false, today);
    }

    /** Primera respuesta a una nueva: con "Bien" o con "Otra vez" queda igual, en vista 1 y para mañana (RF-16). */
    private static Card startLearning(Card card, boolean failed, LocalDate today) {
        return reschedule(card, Level.SEEN_1, IntervalCalculator.FIRST_INTERVAL_DAYS, INITIAL_EASE, failed, today);
    }

    /** Crea la tarjeta con los datos nuevos y cuenta la próxima fecha desde hoy. */
    private static Card reschedule(
            Card card, Level level, int intervalDays, int ease, boolean hasUnrecoveredFailure, LocalDate today) {
        LocalDate firstSeenOn = card.isNew() ? today : card.firstSeenOn();
        return new Card(card.id(), card.rank(), level, intervalDays, ease,
                today.plusDays(intervalDays), firstSeenOn, hasUnrecoveredFailure);
    }
}
