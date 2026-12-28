package com.mateo.tutor.shared;

import static org.assertj.core.api.Assertions.assertThat;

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
    }

    /** El dato que recibe la ruta de prueba: un número de hasta 10. */
    // record: clase para llevar datos que no cambian. @Max: valor máximo permitido y el mensaje si se supera.
    record LimitRequest(@Max(value = 10, message = "El valor máximo es 10.") int value) {
    }
}
