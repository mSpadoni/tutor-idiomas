package com.mateo.tutor.cards;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Aviso de que se repasó una tarjeta o bajó por atraso (RF-29).
 *
 * <p>El nivel viaja como número porque el tipo {@code Level} es interno de este módulo.
 *
 * @param reviewId    identifica el aviso: si llega dos veces, se guarda una sola
 * @param cardId      la tarjeta que cambió
 * @param type        por qué cambió: la respuesta del usuario o un atraso
 * @param reviewedAt  el momento exacto en que pasó
 * @param levelBefore 0 nueva, 1 a 5 vista, 6 aprendida
 * @param levelAfter  0 nueva, 1 a 5 vista, 6 aprendida
 */
// record: clase para llevar datos que no cambian. Java genera el constructor y un método para leer cada dato.
public record CardReviewed(
        UUID reviewId, long cardId, ReviewType type, Instant reviewedAt, int levelBefore, int levelAfter) {

    private static final int NEW = 0;
    private static final int LEARNED = 6;

    /**
     * Se ejecuta al crear un aviso: comprueba que no falte ningún dato y que los niveles existan. Si algo está
     * mal, el aviso no se crea.
     */
    // Constructor compacto: no repite los parámetros. Java guarda los datos solo, al terminar este bloque.
    public CardReviewed {
        Objects.requireNonNull(reviewId, "reviewId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(reviewedAt, "reviewedAt");
        requireValidLevel(levelBefore);
        requireValidLevel(levelAfter);
    }

    /** Lanza un error si el nivel no está entre 0 (nueva) y 6 (aprendida). */
    private static void requireValidLevel(int level) {
        if (level < NEW || level > LEARNED) {
            throw new IllegalArgumentException("El nivel va de 0 a 6 y llegó " + level);
        }
    }
}
