package com.mateo.tutor.cards;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Aviso de que el usuario respondió una tarjeta, con sus datos antes y después (RF-29).
 *
 * <p>El nivel viaja como número porque el tipo {@code Level} es interno de este módulo.
 * La facilidad viaja como entero, multiplicada por 100, porque los decimales de Java no son exactos.
 * El 0 en el nivel, la espera y la facilidad vale solo antes de responder: quiere decir que la tarjeta era nueva.
 *
 * @param reviewId       identifica el aviso: si llega dos veces, se guarda una sola
 * @param cardId         la tarjeta que se respondió
 * @param type           qué respondió el usuario
 * @param reviewedAt     el momento exacto en que respondió
 * @param levelBefore    0 nueva, 1 a 5 vista, 6 aprendida
 * @param levelAfter     1 a 5 vista, 6 aprendida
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

    // Valor del nivel, la espera y la facilidad de una tarjeta que nunca se respondió.
    private static final int NEW_CARD = 0;
    private static final int MIN_SEEN_LEVEL = 1;
    private static final int LEARNED_LEVEL = 6;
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

        // Antes de responder, el 0 vale: la tarjeta podía ser nueva.
        requireInRange("levelBefore", levelBefore, NEW_CARD, LEARNED_LEVEL);
        requireInRange("intervalBefore", intervalBefore, NEW_CARD, MAX_INTERVAL_DAYS);
        // La facilidad necesita el if porque entre 0 y 130 no hay valores válidos: un rango de 0 a 300 los aceptaría.
        if (easeBefore != NEW_CARD) {
            requireInRange("easeBefore", easeBefore, MIN_EASE, MAX_EASE);
        }

        // Después de responder, el 0 no vale: cualquier respuesta deja un nivel, una espera y una facilidad.
        requireInRange("levelAfter", levelAfter, MIN_SEEN_LEVEL, LEARNED_LEVEL);
        requireInRange("intervalAfter", intervalAfter, MIN_INTERVAL_DAYS, MAX_INTERVAL_DAYS);
        requireInRange("easeAfter", easeAfter, MIN_EASE, MAX_EASE);
    }

    /** Lanza un error si el valor no está entre el mínimo y el máximo. Los dos extremos se aceptan. */
    private static void requireInRange(String field, int value, int min, int max) {
        if (value < min || value > max) {
            // IllegalArgumentException, y no una base de shared/errors: un aviso imposible es una falla del código,
            // no del usuario. Termina en un 500 y este detalle queda solo en el registro del servidor.
            throw new IllegalArgumentException(field + " va de " + min + " a " + max + " y llegó " + value);
        }
    }
}
