package com.mateo.tutor.cards.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.jayway.jsonpath.JsonPath;
import com.mateo.tutor.TestDatabaseConfig;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Responder una tarjeta, con la app completa: desde el pedido hasta la fila del historial.
 *
 * <p>No usa {@code @Transactional}: el aviso a progress sale recién cuando los datos quedan guardados de verdad.
 */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @AutoConfigureMockMvc: prepara el MockMvcTester, que simula pedidos HTTP.
@AutoConfigureMockMvc
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
class AnswerApiTest {

    private static final Duration LIMIT = Duration.ofSeconds(10);

    // @Autowired: Spring completa cada campo con el objeto que ya creó.
    // JdbcClient: ejecuta SQL directo en la base.
    @Autowired
    private MockMvcTester mvc;
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private PostgreSQLContainer postgres;

    private String session;

    /** Abre una sesión con las 10 tarjetas de muestra. */
    // @BeforeEach: se ejecuta antes de cada test.
    @BeforeEach
    void openSession() throws Exception {
        session = mvc.post().uri("/api/review-sessions").exchange().getResponse().getContentAsString();
    }

    /** Borra la sesión y el progreso, para no afectar a otros tests. */
    // @AfterEach: se ejecuta después de cada test, aunque haya fallado.
    // Se conecta como dueño de las tablas, porque el usuario de la app no puede borrarlas.
    @AfterEach
    void deleteProgress() throws SQLException {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        // try con paréntesis: cierra la conexión al terminar, aunque haya un error.
        try (var owner = DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
                var statement = owner.createStatement()) {
            statement.execute("TRUNCATE session_card, review_session, card_progress");
        }
    }

    /** Un "Bien" devuelve la tarjeta siguiente y el contador, y el aviso termina como una fila del historial. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void answerReturnsTheNextCardAndReachesTheHistory() {
        var recordsBefore = countRecords();

        var response = sendAnswer(UUID.randomUUID().toString(), "GOOD");

        // """ abre y cierra un texto de varias líneas.
        // isLenientlyEqualTo: compara el JSON sin importar el orden, y permite campos de más.
        assertThat(response).hasStatusOk().bodyJson().isLenientlyEqualTo("""
                {"version": 2, "finished": false, "group": "NEW", "reviewedCount": 1,
                 "counter": {"newCards": 9, "failed": 0, "toReview": 0}, "card": {"word": "water"}}
                """);
        // await: repite la comprobación hasta que se cumpla. El historial se guarda en segundo plano.
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        await().atMost(LIMIT).untilAsserted(() -> assertThat(countRecords()).isEqualTo(recordsBefore + 1));
    }

    /** Responde las 10: la última respuesta trae la sesión terminada, sin tarjeta y con la próxima fecha (RF-15). */
    @Test
    void lastAnswerFinishesTheSession() throws Exception {
        for (int i = 0; i < 10; i++) {
            session = sendAnswer(UUID.randomUUID().toString(), "GOOD").getResponse().getContentAsString();
        }

        // JsonPath: lee un dato de un JSON por su camino, como $.card.id.
        assertThat(JsonPath.<Boolean>read(session, "$.finished")).isTrue();
        assertThat(JsonPath.<Object>read(session, "$.card")).isNull();
        assertThat(JsonPath.<Object>read(session, "$.group")).isNull();
        assertThat(JsonPath.<Integer>read(session, "$.reviewedCount")).isEqualTo(10);
        assertThat(JsonPath.<String>read(session, "$.nextReviewOn")).matches("\\d{4}-\\d{2}-\\d{2}");
    }

    /** La misma respuesta llega dos veces al mismo tiempo: las dos dan 200 y se registra una sola (RF-30). */
    @Test
    void sameAnswerSentTwiceAtOnceIsRegisteredOnce() {
        var recordsBefore = countRecords();
        var answerId = UUID.randomUUID().toString();

        // CompletableFuture.supplyAsync: ejecuta el pedido en otro hilo. join espera su resultado.
        // Stream.generate: llama a la función una y otra vez. limit: cuántas veces.
        var requests = Stream.generate(() -> CompletableFuture.supplyAsync(() -> sendAnswer(answerId, "AGAIN")))
                .limit(2).toList();
        // "Clase::método" es una función corta: en este caso, espera cada pedido de la lista.
        var responses = requests.stream().map(CompletableFuture::join).toList();

        assertThat(responses).allSatisfy(response -> assertThat(response).hasStatusOk()
                .bodyJson().extractingPath("$.version").isEqualTo(2));
        // El aviso de esta respuesta ya se guardó junto con ella: alcanza con contar los avisos y las filas.
        await().atMost(LIMIT).untilAsserted(() -> assertThat(countRecords()).isEqualTo(recordsBefore + 1));
        assertThat(jdbcClient.sql("SELECT version FROM review_session").query(Integer.class).single()).isEqualTo(2);
    }

    /** Una sesión que no existe responde 404, con un mensaje para el usuario. */
    @Test
    void unknownSessionReturns404() {
        assertThat(post(-1, body(UUID.randomUUID().toString(), 1, 1, "GOOD")))
                .hasStatus(404).hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.detail").asString().contains("no existe");
    }

    /** Una versión vieja responde 409: la pantalla se tiene que actualizar. */
    @Test
    void oldVersionReturns409() {
        sendAnswer(UUID.randomUUID().toString(), "GOOD");

        assertThat(sendAnswer(UUID.randomUUID().toString(), "GOOD"))
                .hasStatus(409).hasContentType(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.detail").asString().contains("cambió");
    }

    /** "Ya la sé" en una tarjeta fallada responde 409, y la sesión queda como estaba (RF-35). */
    @Test
    void knownWithUnrecoveredFailureReturns409() throws Exception {
        // Falla 10 veces. Cada fallada vuelve después de otras 5, así que la que queda a la vista ya falló.
        for (int i = 0; i < 10; i++) {
            session = sendAnswer(UUID.randomUUID().toString(), "AGAIN").getResponse().getContentAsString();
        }
        assertThat(JsonPath.<String>read(session, "$.group")).isEqualTo("FAILED");
        assertThat(JsonPath.<Boolean>read(session, "$.card.canMarkKnown")).isFalse();

        assertThat(sendAnswer(UUID.randomUUID().toString(), "KNOWN"))
                .hasStatus(409).bodyJson().extractingPath("$.detail").asString().contains("Ya la sé");

        // isStrictlyEqualTo: compara el JSON entero, sin permitir campos de más.
        assertThat(mvc.post().uri("/api/review-sessions")).bodyJson().isStrictlyEqualTo(session);
    }

    /** Si falta un dato, responde 400 y no registra nada. */
    // @ParameterizedTest: repite el test con cada valor de @ValueSource. Cada uno es un pedido incompleto.
    @ParameterizedTest
    @ValueSource(strings = {
        "{}",
        "{\"version\": 1, \"cardId\": 1, \"type\": \"GOOD\"}",
        "{\"answerId\": \"no-es-un-id\", \"version\": 1, \"cardId\": 1, \"type\": \"GOOD\"}",
        "{\"answerId\": \"7b0b7c7e-0f0e-4b5e-9d53-0d8c1c2f5a11\", \"version\": 1, \"cardId\": 1, \"type\": \"EASY\"}"
    })
    void incompleteAnswersReturn400(String body) {
        assertThat(post(readSessionId(), body)).hasStatus(400).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);

        assertThat(mvc.get().uri("/api/deck")).bodyJson().extractingPath("$.counter.newCards").isEqualTo(10);
    }

    /** El endpoint figura en la documentación que usa Swagger. */
    @Test
    void endpointIsInSwagger() {
        assertThat(mvc.get().uri("/v3/api-docs")).hasStatusOk().bodyJson().extractingPath("$.paths").asMap()
                .containsKey("/api/review-sessions/{id}/answers");
    }

    /** Responde la tarjeta que muestra la última sesión leída. */
    private MvcTestResult sendAnswer(String answerId, String type) {
        int version = JsonPath.read(session, "$.version");
        int cardId = JsonPath.read(session, "$.card.id");
        return post(readSessionId(), body(answerId, version, cardId, type));
    }

    /** Manda ese JSON como respuesta a la sesión. */
    private MvcTestResult post(int sessionId, String body) {
        // {id} se reemplaza por el valor que sigue.
        return mvc.post().uri("/api/review-sessions/{id}/answers", sessionId)
                .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }

    /** Lee el id de la última sesión leída. */
    private int readSessionId() {
        return JsonPath.read(session, "$.id");
    }

    /** Arma el JSON de una respuesta. */
    private static String body(String answerId, int version, int cardId, String type) {
        // formatted: reemplaza cada %s y %d por los valores, en orden.
        return """
                {"answerId": "%s", "version": %d, "cardId": %d, "type": "%s"}
                """.formatted(answerId, version, cardId, type);
    }

    /** Cuenta las filas del historial. */
    private long countRecords() {
        return jdbcClient.sql("SELECT count(*) FROM review_record").query(Long.class).single();
    }
}
