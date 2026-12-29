package com.mateo.tutor.cards.errors;

import com.mateo.tutor.shared.errors.ConflictException;

/** La respuesta no coincide con el estado actual de la sesión: cambió en otro lugar, terminó o ya es otro día. */
// extends ConflictException: con esa base, ApiErrorHandler responde 409 sin conocer esta clase.
public class OutdatedSessionException extends ConflictException {

    /** Crea el error con el mensaje que va a leer el usuario. */
    public OutdatedSessionException() {
        // super(...): llama al constructor de la clase de la que hereda.
        super("La sesión cambió y esta respuesta no se guardó. Seguí desde la tarjeta actual.");
    }
}
