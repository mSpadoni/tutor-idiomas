package com.mateo.tutor.shared;

import com.mateo.tutor.shared.errors.ConflictException;
import com.mateo.tutor.shared.errors.InvalidDataException;
import com.mateo.tutor.shared.errors.NotFoundException;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Único manejador de errores de la app. Los convierte en un {@link ProblemDetail}, con el mensaje para el
 * usuario en {@code detail}.
 *
 * <p>No conoce los errores de cada módulo: los reconoce por la base de {@code shared/errors} de la que heredan.
 * Por eso un error nuevo no necesita cambios en esta clase.
 */
// @RestControllerAdvice: esta clase atiende los errores de todos los controllers y responde en JSON.
@RestControllerAdvice
// extends ResponseEntityExceptionHandler: hereda de una clase que ya reconoce los errores propios de Spring.
public class ApiErrorHandler extends ResponseEntityExceptionHandler {

    // Logger: escribe mensajes en el registro del servidor. LoggerFactory crea el de esta clase.
    private static final Logger LOG = LoggerFactory.getLogger(ApiErrorHandler.class);

    /** Responde 400, con el mensaje del error, cuando un dato no se acepta. */
    // @ExceptionHandler: indica qué error atiende el método, y también atiende a todos los que heredan de él.
    // Si más de un método sirve, Spring usa el del tipo más cercano al error.
    @ExceptionHandler(InvalidDataException.class)
    ProblemDetail handleInvalidData(InvalidDataException error) {
        // getMessage(): el mensaje que el módulo escribió para el usuario. Por eso acá sí se puede mostrar.
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    /** Responde 404, con el mensaje del error, cuando algo no existe. */
    @ExceptionHandler(NotFoundException.class)
    ProblemDetail handleNotFound(NotFoundException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, error.getMessage());
    }

    /** Responde 409, con el mensaje del error, cuando algo no se puede hacer en este momento. */
    @ExceptionHandler(ConflictException.class)
    ProblemDetail handleConflict(ConflictException error) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, error.getMessage());
    }

    /**
     * Atrapa cualquier error que nadie previó: lo anota en el registro y responde un 500 con un mensaje
     * general.
     */
    // Exception es la base de casi todos los errores: este método atiende los que no tienen uno más específico.
    @ExceptionHandler(Exception.class)
    ProblemDetail handleUnexpectedError(Exception error) {
        // El detalle queda en el registro del servidor: al usuario no se le muestra nada interno.
        LOG.error("Error inesperado", error);
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, "Ocurrió un error inesperado. Volvé a intentar.");
    }

    /**
     * Arma la respuesta de los errores propios de Spring: mantiene su código (400, 405) y cambia su texto en
     * inglés por uno en español.
     */
    // @Override: reemplaza un método de la clase de la que hereda. @Nullable: el valor puede ser null.
    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            Exception error, @Nullable Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia. En JavaScript, var sí permite cambiarlo.
        var problem = ProblemDetail.forStatusAndDetail(status, describeForUser(error));
        return super.handleExceptionInternal(error, problem, headers, status, request);
    }

    /** Elige el mensaje en español según el tipo de error: campos no válidos, JSON mal escrito o cualquier otro. */
    private static String describeForUser(Exception error) {
        // switch con tipos: usa el primer caso que coincide con el tipo del error. "_" indica que el dato no se usa.
        return switch (error) {
            case MethodArgumentNotValidException invalid -> joinFieldMessages(invalid);
            case HttpMessageNotReadableException _ -> "El pedido tiene datos con un formato que no se puede leer.";
            default -> "No se pudo procesar el pedido.";
        };
    }

    /** Junta en un solo texto los mensajes de todos los campos que fallaron. */
    private static String joinFieldMessages(MethodArgumentNotValidException invalid) {
        // stream: recorre la lista. map y joining hacen lo mismo que map y join en JavaScript.
        // "Clase::método" es una función corta: en este caso, le pide su mensaje a cada error de la lista.
        return invalid.getBindingResult().getAllErrors().stream()
                .map(DefaultMessageSourceResolvable::getDefaultMessage)
                .collect(Collectors.joining(" "));
    }
}
