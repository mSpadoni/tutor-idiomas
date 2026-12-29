package com.mateo.tutor.cards;

/** Las tres respuestas que el usuario puede dar a una tarjeta. */
// enum: un tipo que solo admite los valores de esta lista. Cualquier otro no compila.
public enum ReviewType {
    /** "Otra vez". */
    AGAIN,
    /** "Bien". */
    GOOD,
    /** "Ya la sé". */
    KNOWN
}
