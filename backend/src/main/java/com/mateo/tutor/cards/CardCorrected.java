package com.mateo.tutor.cards;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Aviso de que se corrigió el progreso de una tarjeta sin responderla, con sus datos antes y después (RF-25 y RF-49).
 * Lo que ya está en el historial no se cambia: se agrega un registro más.
 *
 * <p>Los datos tienen el mismo formato que en {@link CardReviewed}. La diferencia es que acá el 0 también vale
 * después, porque la tarjeta puede volver a ser nueva. Una nueva tiene los tres en 0: nivel, espera y facilidad.
 *
 * @param correctionId   identifica el aviso: si llega dos veces, se guarda una sola
 * @param cardId         la tarjeta que se corrigió
 * @param type           qué se corrigió
 * @param correctedAt    el momento exacto en que se corrigió
 * @param levelBefore    0 nueva, 1 a 5 vista, 6 aprendida
 * @param levelAfter     0 nueva, 1 a 5 vista, 6 aprendida
 * @param intervalBefore espera en días hasta el próximo repaso: 0 si era nueva, o de 1 a 120
 * @param intervalAfter  espera en días hasta el próximo repaso: 0 si quedó nueva, o de 1 a 120
 * @param easeBefore     facilidad multiplicada por 100: 0 si era nueva, o de 130 a 300
 * @param easeAfter      facilidad multiplicada por 100: 0 si quedó nueva, o de 130 a 300
 */
// record: clase para llevar datos que no cambian. Java genera el constructor y un método para leer cada dato.
public record CardCorrected(
        UUID correctionId, long cardId, Type type, Instant correctedAt,
        int levelBefore, int levelAfter,
        int intervalBefore, int intervalAfter,
        int easeBefore, int easeAfter) {

    /** Las tres correcciones posibles. */
    // enum: un tipo que solo admite los valores de esta lista. Cualquier otro no compila.
    // Va dentro del aviso porque solo tiene sentido con él: desde otra clase se escribe CardCorrected.Type.
    public enum Type {
        /** Se deshizo una respuesta. */
        ANSWER_UNDONE,
        /** Se reactivó una suspendida, y su progreso volvió a cero. */
        CARD_RESET,
        /** Se deshizo una reactivación, y la tarjeta recuperó su progreso. */
        RESET_UNDONE
    }

    // Valor del nivel, la espera y la facilidad de una tarjeta nueva.
    private static final int NEW_CARD = 0;
    private static final int MIN_SEEN_LEVEL = 1;
    private static final int LEARNED_LEVEL = 6;
    private static final int MIN_INTERVAL_DAYS = 1;
    private static final int MAX_INTERVAL_DAYS = 120;
    private static final int MIN_EASE = 130;
    private static final int MAX_EASE = 300;

    /**
     * Se ejecuta al crear un aviso: comprueba que no falte ningún dato y que los de antes y los de después sean
     * posibles. Si algo está mal, el aviso no se crea.
     */
    // Constructor compacto: no repite los parámetros. Java guarda los datos solo, al terminar este bloque.
    public CardCorrected {
        Objects.requireNonNull(correctionId, "correctionId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(correctedAt, "correctedAt");
        requirePossibleProgress("Before", levelBefore, intervalBefore, easeBefore);
        requirePossibleProgress("After", levelAfter, intervalAfter, easeAfter);
    }

    /** Lanza un error si los tres datos no son los de una nueva (todos en 0) ni los de una vista o aprendida. */
    private static void requirePossibleProgress(String moment, int level, int interval, int ease) {
        // Se miran juntos porque una nueva con espera, o una vista sin facilidad, no existe.
        if (level == NEW_CARD && interval == NEW_CARD && ease == NEW_CARD) {
            return;
        }
        requireInRange("level" + moment, level, MIN_SEEN_LEVEL, LEARNED_LEVEL);
        requireInRange("interval" + moment, interval, MIN_INTERVAL_DAYS, MAX_INTERVAL_DAYS);
        requireInRange("ease" + moment, ease, MIN_EASE, MAX_EASE);
    }

    /** Lanza un error si el valor no está entre el mínimo y el máximo. Los dos extremos se aceptan. */
    private static void requireInRange(String field, int value, int min, int max) {
        if (value < min || value > max) {
            // IllegalArgumentException, y no una base de shared/errors: un aviso imposible es una falla del código,
            // no del usuario.
            throw new IllegalArgumentException(
                    field + " va de " + min + " a " + max + ", o es 0 si la tarjeta es nueva, y llegó " + value);
        }
    }
}
