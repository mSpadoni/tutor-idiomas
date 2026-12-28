package com.mateo.tutor.cards;

/** Por qué cambió una tarjeta: una de las tres respuestas del usuario, o un atraso. */
// enum: un tipo que solo admite los valores de esta lista. Cualquier otro no compila.
public enum ReviewType {
    /** "Otra vez". */
    AGAIN,
    /** "Bien". */
    GOOD,
    /** "Ya la sé". */
    KNOWN,
    /** Bajó sola por no repasarla a tiempo. */
    OVERDUE
}
