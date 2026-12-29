package com.mateo.tutor.cards.errors;

import com.mateo.tutor.shared.errors.ConflictException;

/** "Ya la sé" no se acepta mientras la tarjeta tiene un fallo sin recuperar (RF-35). */
// extends ConflictException: con esa base, ApiErrorHandler responde 409 sin conocer esta clase.
public class KnownNotAllowedException extends ConflictException {

    /** Crea el error con el mensaje que va a leer el usuario. */
    public KnownNotAllowedException() {
        // super(...): llama al constructor de la clase de la que hereda.
        super("Fallaste esta tarjeta hace poco. Vas a poder usar \"Ya la sé\" después de acertarla otro día.");
    }
}
