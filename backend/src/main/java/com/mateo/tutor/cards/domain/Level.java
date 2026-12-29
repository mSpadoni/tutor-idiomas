package com.mateo.tutor.cards.domain;

/** Cuánto conoce el usuario una palabra: nueva, vista de 1 a 5, o aprendida. */
// enum: un tipo que solo admite los valores de esta lista. Van de menor a mayor.
public enum Level {
    NEW, SEEN_1, SEEN_2, SEEN_3, SEEN_4, SEEN_5, LEARNED;

    /** Devuelve el nivel como número, para guardarlo y para el aviso: 0 nueva, 1 a 5 vista, 6 aprendida. */
    public int number() {
        // ordinal(): la posición en la lista de arriba, desde 0. Por eso el orden no se puede cambiar.
        return ordinal();
    }

    /** Devuelve el nivel de ese número. Falla si no existe. */
    public static Level fromNumber(int number) {
        if (number < 0 || number >= values().length) {
            // IllegalArgumentException, y no una base de shared/errors: un nivel que no existe es una falla del código,
            // no un error del usuario.
            throw new IllegalArgumentException("No existe el nivel " + number);
        }
        return values()[number];
    }

    /** Sube un nivel al acertar, hasta vista 5. A aprendida no se llega por acá: solo con "Ya la sé" (RF-37). */
    Level raise() {
        // switch como valor: devuelve el resultado del caso que coincide.
        // Con "->" no hace falta break. default: los casos que no están nombrados.
        return switch (this) {
            case SEEN_5, LEARNED -> this;
            default -> fromNumber(number() + 1);
        };
    }

    /** Baja un nivel al fallar, hasta vista 1. Una aprendida pasa a vista 5 (RF-37). */
    Level lower() {
        return switch (this) {
            case NEW, SEEN_1 -> SEEN_1;
            default -> fromNumber(number() - 1);
        };
    }
}
