package com.mateo.tutor.cards;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Aviso de que el usuario respondió una tarjeta, con sus datos antes y después (RF-29).
 *
 * <p>El nivel viaja como número porque el tipo {@code Level} es interno de este módulo.
 * La facilidad viaja como entero, multiplicada por 100, porque los decimales de Java no son exactos.
 * El 0 en la espera y la facilidad vale solo antes de responder: la tarjeta nueva todavía no las tiene.
 *
 * @param reviewId       identifica el aviso: si llega dos veces, se guarda una sola
 * @param cardId         la tarjeta que se respondió
 * @param type           qué respondió el usuario
 * @param reviewedAt     el momento exacto en que respondió
 * @param levelBefore    0 nueva, 1 a 5 vista, 6 aprendida
 * @param levelAfter     0 nueva, 1 a 5 vista, 6 aprendida
 * @param intervalBefore espera en días hasta el próximo repaso: 0 si era nueva, o de 1 a 120
 * @param intervalAfter  espera en días hasta el próximo repaso, de 1 a 120
 * @param easeBefore     facilidad: por cuánto se multiplica la espera al acertar. 0 si era nueva, o de 130 a 300
 * @param easeAfter      facilidad: por cuánto se multiplica la espera al acertar. De 130 (1,30) a 300 (3,00)
 */
// record: clase para llevar datos que no cambian. Java genera el constructor y un método para leer cada dato.
public record CardReviewed(
        UUID reviewId, long cardId, ReviewType type, Instant reviewedAt,
        int levelBefore, int levelAfter,
        int intervalBefore, int intervalAfter,
        int easeBefore, int easeAfter) {

    private static final int NEW = 0;
    private static final int LEARNED = 6;
    private static final int NOT_SET = 0;
    private static final int MIN_INTERVAL_DAYS = 1;
    private static final int MAX_INTERVAL_DAYS = 120;
    private static final int MIN_EASE = 130;
    private static final int MAX_EASE = 300;

    /**
     * Se ejecuta al crear un aviso: comprueba que no falte ningún dato y que los niveles, las esperas y
     * las facilidades sean posibles. Si algo está mal, el aviso no se crea.
     */
    // Constructor compacto: no repite los parámetros. Java guarda los datos solo, al terminar este bloque.
    public CardReviewed {
        Objects.requireNonNull(reviewId, "reviewId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(reviewedAt, "reviewedAt");
        requireValidLevel(levelBefore);
        requireValidLevel(levelAfter);
        // Una tarjeta nueva todavía no tiene espera ni facilidad: por eso, antes de responder, el 0 se acepta.
        if (intervalBefore != NOT_SET) {
            requireValidInterval(intervalBefore);
        }
        if (easeBefore != NOT_SET) {
            requireValidEase(easeBefore);
        }
        // Después de responder no hay excepción: cualquier respuesta le deja a la tarjeta una espera y una facilidad.
        requireValidInterval(intervalAfter);
        requireValidEase(easeAfter);
    }

    /** Lanza un error si el nivel no está entre 0 (nueva) y 6 (aprendida). */
    private static void requireValidLevel(int level) {
        if (level < NEW || level > LEARNED) {
            throw new IllegalArgumentException("El nivel va de 0 a 6 y llegó " + level);
        }
    }

    /** Lanza un error si la espera no está entre 1 y 120 días. */
    private static void requireValidInterval(int days) {
        if (days < MIN_INTERVAL_DAYS || days > MAX_INTERVAL_DAYS) {
            throw new IllegalArgumentException("La espera va de 1 a 120 días y llegó " + days);
        }
    }

    /** Lanza un error si la facilidad no está entre 130 (1,30) y 300 (3,00). */
    private static void requireValidEase(int ease) {
        if (ease < MIN_EASE || ease > MAX_EASE) {
            throw new IllegalArgumentException("La facilidad va de 130 a 300 y llegó " + ease);
        }
    }
}
