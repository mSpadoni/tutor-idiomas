package com.mateo.tutor.shared;

import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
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
 * Formato común de los errores: {@link ProblemDetail}, con el mensaje para el usuario en {@code detail}.
 *
 * <p>Va último porque atrapa cualquier error. El manejador de cada módulo tiene que llevar
 * {@code @Order(0)}: sin eso, este podría responder antes un 500 en lugar de su 400, 404 o 409.
 */
// @RestControllerAdvice: esta clase atiende los errores de todos los controllers y responde en JSON.
@RestControllerAdvice
// @Order: Spring consulta los manejadores de menor a mayor número. LOWEST_PRECEDENCE es el mayor posible.
@Order(Ordered.LOWEST_PRECEDENCE)
// extends ResponseEntityExceptionHandler: hereda de una clase que ya reconoce los errores propios de Spring.
public class ApiErrorHandler extends ResponseEntityExceptionHandler {

    // Logger: escribe mensajes en el registro del servidor. LoggerFactory crea el de esta clase.
    private static final Logger LOG = LoggerFactory.getLogger(ApiErrorHandler.class);

    /**
     * Atrapa cualquier error que nadie previó: lo anota en el registro y responde un 500 con un mensaje
     * general.
     */
    // @ExceptionHandler: indica qué error atiende el método. Si hay otro método más específico, Spring usa ese.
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
