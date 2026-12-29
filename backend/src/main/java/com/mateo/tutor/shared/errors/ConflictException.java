package com.mateo.tutor.shared.errors;

/**
 * Base de los errores por algo que ahora no se puede hacer, como responder con una sesión desactualizada.
 *
 * <p>No nombra el código HTTP: ese lo elige {@code ApiErrorHandler}. Así las reglas pueden lanzar estos errores
 * sin depender de Spring.
 */
// abstract: no se puede crear con new. Obliga a cada módulo a definir su propio error, con un nombre que lo explique.
// extends RuntimeException: hereda de los errores que Java no obliga a declarar ni a atrapar en cada método.
public abstract class ConflictException extends RuntimeException {

    /** Recibe el mensaje que va a leer el usuario. */
    // protected: lo pueden llamar las clases que heredan de esta (y las de su mismo paquete).
    protected ConflictException(String message) {
        // super(...): le pasa el mensaje a RuntimeException, que lo guarda. Después se lee con getMessage().
        super(message);
    }
}
