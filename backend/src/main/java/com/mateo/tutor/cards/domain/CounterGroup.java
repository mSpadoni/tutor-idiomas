package com.mateo.tutor.cards.domain;

/** Los tres grupos del contador. Cada tarjeta que falta está en uno solo (RF-9). */
// enum: un tipo que solo admite los valores de esta lista.
public enum CounterGroup {
    /** Nunca se respondió. */
    NEW,
    /** Falló en esta sesión y tiene que volver, aunque fuera nueva. */
    FAILED,
    /** Ya se había visto y hoy toca repasarla. */
    REVIEW
}
