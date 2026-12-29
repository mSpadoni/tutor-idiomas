package com.mateo.tutor.cards.domain;

/** Calcula la espera de una tarjeta: cuántos días faltan para el próximo repaso, siempre de 1 a 120. */
// Sin "public": solo la usan las clases de este paquete.
final class IntervalCalculator {

    static final int FIRST_INTERVAL_DAYS = 1;
    private static final int MAX_INTERVAL_DAYS = 120;
    private static final int KNOWN_MULTIPLIER = 3;

    // Desde cuántos días de atraso se descuenta, y qué porcentaje de la espera queda.
    private static final int LATE_DAYS = 3;
    private static final int VERY_LATE_DAYS = 8;
    private static final int LATE_PERCENT = 80;
    private static final int VERY_LATE_PERCENT = 60;

    /** Privado para que nadie cree objetos de esta clase: solo tiene funciones. */
    private IntervalCalculator() {
    }

    /**
     * Calcula la espera al acertar: la multiplica por la facilidad y, si hubo atraso, la acorta (RF-17 y RF-23).
     *
     * @param ease facilidad multiplicada por 100: 250 es 2,50
     */
    static int afterPassing(int intervalDays, int ease, long daysLate) {
        // La cuenta va en centésimos de día, porque la facilidad está multiplicada por 100.
        int hundredths = intervalDays * ease;
        if (daysLate < LATE_DAYS) {
            hundredths = Math.max(hundredths, (intervalDays + 1) * 100);
        }
        hundredths = Math.min(hundredths, MAX_INTERVAL_DAYS * 100);

        // 100 centésimos por 100 de porcentaje: hay que dividir por 10000. Sumar antes la mitad redondea al más
        // cercano, porque la división entre enteros descarta los decimales. Es el único redondeo.
        int rounded = (hundredths * percentKept(daysLate) + 5_000) / 10_000;
        return Math.max(FIRST_INTERVAL_DAYS, rounded);
    }

    /** Calcula la espera al marcar "Ya la sé": el triple, sin pasar del máximo (RF-26). */
    static int afterMarkingKnown(int intervalDays) {
        return Math.min(MAX_INTERVAL_DAYS, intervalDays * KNOWN_MULTIPLIER);
    }

    /** Dice qué porcentaje de la espera queda según los días de atraso. */
    private static int percentKept(long daysLate) {
        if (daysLate >= VERY_LATE_DAYS) {
            return VERY_LATE_PERCENT;
        }
        return daysLate >= LATE_DAYS ? LATE_PERCENT : 100;
    }
}
