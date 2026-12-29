package com.mateo.tutor.cards.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.mateo.tutor.TestDatabaseConfig;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;

/** Los endpoints del mazo, la sesión y el límite, con la app completa y las 10 tarjetas de muestra. */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @AutoConfigureMockMvc: prepara el MockMvcTester, que simula pedidos HTTP.
@AutoConfigureMockMvc
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
// @Transactional en un test: al terminar cada uno, deshace lo que guardó en la base.
@Transactional
class StudyApiTest {

    private static final String LIMIT_PATH = "/api/settings/new-cards-limit";

    // @Autowired: Spring completa este campo con el objeto que ya creó.
    @Autowired
    private MockMvcTester mvc;

    /** El mazo responde con los nombres de campos que espera la pantalla. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void deckHasTheFieldsTheScreenExpects() {
        // isLenientlyEqualTo: compara el JSON sin importar el orden, y permite campos de más.
        // """ abre y cierra un texto de varias líneas.
        assertThat(mvc.get().uri("/api/deck")).hasStatusOk().bodyJson().isLenientlyEqualTo("""
                {"name": "Palabras más frecuentes", "counter": {"newCards": 10, "failed": 0, "toReview": 0},
                 "inProgress": false, "nextReviewOn": null}
                """);
    }

    /** Abrir el repaso devuelve la primera tarjeta con todos sus datos. Abrirlo otra vez devuelve lo mismo. */
    @Test
    void openingASessionReturnsItsFirstCard() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var first = mvc.post().uri("/api/review-sessions").exchange();

        assertThat(first).hasStatusOk().bodyJson().isLenientlyEqualTo("""
                {"version": 1, "finished": false, "group": "NEW", "reviewedCount": 0, "nextReviewOn": null,
                 "counter": {"newCards": 10, "failed": 0, "toReview": 0},
                 "card": {"word": "house", "ipa": "/haʊs/", "meaning": "casa",
                          "exampleEn": "The house has a green door.",
                          "exampleEs": "La casa tiene una puerta verde.", "canMarkKnown": true}}
                """);
        assertThat(first).bodyJson().extractingPath("$.id").isInstanceOf(Integer.class);
        assertThat(first).bodyJson().extractingPath("$.card.id").isInstanceOf(Integer.class);

        // isStrictlyEqualTo: compara el JSON entero, sin permitir campos de más.
        assertThat(mvc.post().uri("/api/review-sessions")).hasStatusOk()
                .bodyJson().isStrictlyEqualTo(readBody(first));
        assertThat(mvc.get().uri("/api/deck")).bodyJson().extractingPath("$.inProgress").isEqualTo(true);
    }

    /** El límite empieza en 20. Cambiarlo lo devuelve, lo guarda y cambia el contador del mazo. */
    @Test
    void limitCanBeReadAndChanged() {
        assertThat(mvc.get().uri(LIMIT_PATH)).hasStatusOk().bodyJson().isStrictlyEqualTo("{\"newCardsPerDay\": 20}");

        assertThat(putLimit("4")).hasStatusOk().bodyJson().isStrictlyEqualTo("{\"newCardsPerDay\": 4}");

        assertThat(mvc.get().uri(LIMIT_PATH)).bodyJson().isStrictlyEqualTo("{\"newCardsPerDay\": 4}");
        assertThat(mvc.get().uri("/api/deck")).bodyJson().extractingPath("$.counter.newCards").isEqualTo(4);
    }

    /** Fuera de rango, texto, decimal, vacío o gigante: 400, dice qué valores acepta y queda el anterior (RF-34). */
    // @ParameterizedTest: repite el test con cada valor de @ValueSource. Cada uno va tal cual en el JSON.
    @ParameterizedTest
    @ValueSource(strings = {"0", "1000", "-1", "\"veinte\"", "\"20\"", "20.5", "null", "true", "99999999999"})
    void invalidLimitsAreRejected(String value) {
        assertThat(putLimit(value)).hasStatus(400).hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.detail").asString().contains("número entero de 1 a 999");

        assertThat(mvc.get().uri(LIMIT_PATH)).bodyJson().isStrictlyEqualTo("{\"newCardsPerDay\": 20}");
    }

    /** Los endpoints de esta clase figuran en la documentación que usa Swagger. */
    @Test
    void endpointsAreInSwagger() {
        assertThat(mvc.get().uri("/v3/api-docs")).hasStatusOk().bodyJson().extractingPath("$.paths").asMap()
                .containsKeys("/api/deck", "/api/review-sessions", LIMIT_PATH);
    }

    /** Pide cambiar el límite por ese valor. */
    private MvcTestResult putLimit(String value) {
        return mvc.put().uri(LIMIT_PATH).contentType(MediaType.APPLICATION_JSON)
                .content("{\"newCardsPerDay\": " + value + "}").exchange();
    }

    /** Lee el texto de una respuesta. */
    private static String readBody(MvcTestResult result) {
        // UTF-8: sin indicarlo, los símbolos de la pronunciación se leerían mal.
        return new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
    }
}
