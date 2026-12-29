package com.mateo.tutor.shared.errors;

/**
 * Base de los errores por un dato que no se acepta, como un límite fuera de rango.
 *
 * <p>No nombra el código HTTP: ese lo elige {@code ApiErrorHandler}. Así las reglas pueden lanzar estos errores
 * sin depender de Spring.
 */
// abstract: no se puede crear con new. Obliga a cada módulo a definir su propio error, con un nombre que lo explique.
// extends RuntimeException: hereda de los errores que Java no obliga a declarar ni a atrapar en cada método.
public abstract class InvalidDataException extends RuntimeException {

    /** Recibe el mensaje que va a leer el usuario. */
    // protected: lo pueden llamar las clases que heredan de esta (y las de su mismo paquete).
    protected InvalidDataException(String message) {
        // super(...): le pasa el mensaje a RuntimeException, que lo guarda. Después se lee con getMessage().
        super(message);
    }
}
