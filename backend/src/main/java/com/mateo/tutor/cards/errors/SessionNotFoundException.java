package com.mateo.tutor.cards.errors;

import com.mateo.tutor.shared.errors.NotFoundException;

/** Se respondió en una sesión que no existe. */
// extends NotFoundException: con esa base, ApiErrorHandler responde 404 sin conocer esta clase.
public class SessionNotFoundException extends NotFoundException {

    /** Crea el error con el mensaje que va a leer el usuario. */
    public SessionNotFoundException() {
        // super(...): llama al constructor de la clase de la que hereda.
        super("Esa sesión de repaso no existe. Volvé a entrar al repaso.");
    }
}
