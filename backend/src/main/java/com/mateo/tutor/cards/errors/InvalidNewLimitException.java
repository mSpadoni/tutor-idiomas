package com.mateo.tutor.cards.errors;

import com.mateo.tutor.shared.errors.InvalidDataException;

/** El límite de nuevas por día no es un número entero de 1 a 999 (RF-34). */
// extends InvalidDataException: con esa base, ApiErrorHandler responde 400 sin conocer esta clase.
public class InvalidNewLimitException extends InvalidDataException {

    /** Crea el error con el mensaje que va a leer el usuario. */
    public InvalidNewLimitException() {
        // super(...): llama al constructor de la clase de la que hereda.
        super("El límite tiene que ser un número entero de 1 a 999.");
    }
}
