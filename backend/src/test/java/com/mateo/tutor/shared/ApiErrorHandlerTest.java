package com.mateo.tutor.shared;

import static org.assertj.core.api.Assertions.assertThat;

import com.mateo.tutor.shared.errors.ConflictException;
import com.mateo.tutor.shared.errors.InvalidDataException;
import com.mateo.tutor.shared.errors.NotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Comprueba qué responde la API cuando algo falla. Simula los pedidos, sin encender el servidor. */
class ApiErrorHandlerTest {

    // MockMvcTester: simula pedidos HTTP sin abrir un servidor.
    // standaloneSetup: prueba solo este controller con ApiErrorHandler, sin arrancar toda la app.
    private final MockMvcTester mvc = MockMvcTester.create(
            MockMvcBuilders.standaloneSetup(new FailingController())
                    .setControllerAdvice(new ApiErrorHandler())
                    .build());

    /** Manda un 11 donde el máximo es 10: tiene que responder 400 con el mensaje de ese campo. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void invalidFieldReturns400WithItsMessage() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia. En JavaScript, var sí permite cambiarlo.
        var response = mvc.post().uri("/limit").contentType(MediaType.APPLICATION_JSON).content("{\"value\": 11}");

        assertThat(response).hasStatus(400).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response).bodyJson().extractingPath("$.detail").isEqualTo("El valor máximo es 10.");
    }

    /** Manda un JSON cortado: tiene que responder 400 con un mensaje en español. */
    @Test
    void unreadableBodyReturns400() {
        var response = mvc.post().uri("/limit").contentType(MediaType.APPLICATION_JSON).content("{\"value\": ");

        assertThat(response).hasStatus(400).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response).bodyJson().extractingPath("$.detail")
                .isEqualTo("El pedido tiene datos con un formato que no se puede leer.");
    }

    /** Usa DELETE donde solo existe POST: responde 405 con el mismo formato que los demás errores. */
    @Test
    void unsupportedMethodUsesTheSameFormat() {
        assertThat(mvc.delete().uri("/limit")).hasStatus(405)
                .bodyJson().extractingPath("$.detail").isEqualTo("No se pudo procesar el pedido.");
    }

    /** Ante un error inesperado responde 500, sin mostrar el texto interno ("tabla secreta"). */
    @Test
    void unexpectedErrorReturns500WithoutInternalDetails() {
        var response = mvc.get().uri("/broken");

        assertThat(response).hasStatus(500).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response).bodyText().doesNotContain("tabla secreta");
    }

    /** Un error que hereda de InvalidDataException tiene que responder 400, con su mensaje en detail. */
    @Test
    void invalidDataReturns400WithItsMessage() {
        var response = mvc.get().uri("/invalid-data");

        assertThat(response).hasStatus(400).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response).bodyJson().extractingPath("$.detail").isEqualTo("Ese dato no se acepta.");
    }

    /** Un error que hereda de NotFoundException tiene que responder 404, con su mensaje en detail. */
    @Test
    void notFoundReturns404WithItsMessage() {
        var response = mvc.get().uri("/not-found");

        assertThat(response).hasStatus(404).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response).bodyJson().extractingPath("$.detail").isEqualTo("Eso no existe.");
    }

    /** Un error que hereda de ConflictException tiene que responder 409, con su mensaje en detail. */
    @Test
    void conflictReturns409WithItsMessage() {
        var response = mvc.get().uri("/conflict");

        assertThat(response).hasStatus(409).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response).bodyJson().extractingPath("$.detail").isEqualTo("Ahora no se puede hacer.");
    }

    /** Un IllegalArgumentException es una falla del código: responde 500 con el mensaje general, sin su texto. */
    @Test
    void programmingErrorReturns500WithoutInternalDetails() {
        var response = mvc.get().uri("/programming-error");

        assertThat(response).hasStatus(500).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(response).bodyText().doesNotContain("dato interno");
        assertThat(response).bodyJson().extractingPath("$.detail")
                .isEqualTo("Ocurrió un error inesperado. Volvé a intentar.");
    }

    /** Controller de mentira, con una ruta para cada tipo de error. */
    // @RestController: clase que recibe pedidos HTTP y responde datos, como un router de Express.
    @RestController
    static class FailingController {

        /** Valida el dato recibido. No hace nada más: importa solo si lo rechaza. */
        // @PostMapping: atiende los POST a esa ruta. @RequestBody: convierte el JSON del pedido en un objeto.
        // @Valid: revisa las reglas de ese objeto, como @Max. Si no se cumplen, el método no se ejecuta.
        @PostMapping("/limit")
        void changeLimit(@Valid @RequestBody LimitRequest request) {
        }

        /** Falla siempre, con un texto que el usuario no tiene que ver. */
        // @GetMapping: atiende los GET a esa ruta.
        @GetMapping("/broken")
        void fail() {
            throw new IllegalStateException("tabla secreta");
        }

        /** Falla siempre con un error propio de dato no válido. */
        @GetMapping("/invalid-data")
        void failWithInvalidData() {
            throw new TestInvalidDataException();
        }

        /** Falla siempre con un error propio de algo que no existe. */
        @GetMapping("/not-found")
        void failWithNotFound() {
            throw new TestNotFoundException();
        }

        /** Falla siempre con un error propio de algo que ahora no se puede hacer. */
        @GetMapping("/conflict")
        void failWithConflict() {
            throw new TestConflictException();
        }

        /** Falla siempre como una falla del código, con un texto que el usuario no tiene que ver. */
        @GetMapping("/programming-error")
        void failWithProgrammingError() {
            throw new IllegalArgumentException("dato interno");
        }
    }

    /** Error de prueba de dato no válido. Imita a los que va a tener cada módulo en su carpeta errors. */
    // extends: hereda de la base. ApiErrorHandler no conoce esta clase: la reconoce por su base.
    static class TestInvalidDataException extends InvalidDataException {

        /** Crea el error con su mensaje fijo. */
        // super(...): llama al constructor de la clase de la que hereda.
        TestInvalidDataException() {
            super("Ese dato no se acepta.");
        }
    }

    /** Error de prueba de algo que no existe. */
    static class TestNotFoundException extends NotFoundException {

        /** Crea el error con su mensaje fijo. */
        TestNotFoundException() {
            super("Eso no existe.");
        }
    }

    /** Error de prueba de algo que ahora no se puede hacer. */
    static class TestConflictException extends ConflictException {

        /** Crea el error con su mensaje fijo. */
        TestConflictException() {
            super("Ahora no se puede hacer.");
        }
    }

    /** El dato que recibe la ruta de prueba: un número de hasta 10. */
    // record: clase para llevar datos que no cambian. @Max: valor máximo permitido y el mensaje si se supera.
    record LimitRequest(@Max(value = 10, message = "El valor máximo es 10.") int value) {
    }
}
