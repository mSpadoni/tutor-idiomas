package com.mateo.tutor.cards.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.awaitility.Awaitility.await;

import com.jayway.jsonpath.JsonPath;
import com.mateo.tutor.TestDatabaseConfig;
import com.mateo.tutor.cards.application.ImportCardsUseCase;
import com.mateo.tutor.cards.domain.CardContent;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.postgresql.PostgreSQLContainer;
import tools.jackson.databind.json.JsonMapper;

/**
 * Lo que ve la pantalla cuando una palabra sale de la lista, con la app completa y las 10 tarjetas de muestra.
 *
 * <p>No usa {@code @Transactional}: el historial se guarda recién cuando los datos quedan guardados de verdad.
 */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @AutoConfigureMockMvc: prepara el MockMvcTester, que simula pedidos HTTP.
@AutoConfigureMockMvc
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
class HiddenCardApiTest {

    // @Autowired: Spring completa cada campo con el objeto que ya creó.
    // JdbcClient: ejecuta SQL directo en la base. JsonMapper: convierte JSON en objetos.
    // TransactionTemplate: ejecuta código en una transacción: los cambios se guardan todos o ninguno.
    // PostgreSQLContainer: la PostgreSQL en Docker de los tests. Dice en qué dirección quedó y cuáles son sus claves.
    @Autowired
    private MockMvcTester mvc;
    @Autowired
    private ImportCardsUseCase importCards;
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private JsonMapper jsonMapper;
    @Autowired
    private TransactionTemplate transaction;
    @Autowired
    private PostgreSQLContainer postgres;

    private List<CardContent> sample;

    /** Lee las tarjetas de muestra, para armar listas a las que les falte alguna. */
    // @BeforeEach: se ejecuta antes de cada test.
    @BeforeEach
    void readSample() throws Exception {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        // try con paréntesis: cierra el archivo al terminar, aunque haya un error.
        // ClassPathResource: un archivo que viaja dentro de la app; está en src/main/resources.
        try (var json = new ClassPathResource("cards-sample.json").getInputStream()) {
            sample = List.of(jsonMapper.readValue(json, CardContent[].class));
        }
    }

    /** Vuelve a mostrar las 10 y borra la sesión y el progreso, para no afectar a otros tests. */
    // @AfterEach: se ejecuta después de cada test, aunque haya fallado.
    // Se conecta como dueño de las tablas, porque el usuario de la app no puede borrarlas.
    @AfterEach
    void restoreDeck() throws SQLException {
        importCards.importCards(sample);
        // DriverManager: abre una conexión directa a la base, sin pasar por Spring. createStatement: prepara el
        // objeto que ejecuta el SQL. TRUNCATE: borra todas las filas de esas tablas.
        try (var owner = DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
                var statement = owner.createStatement()) {
            statement.execute("TRUNCATE session_card, review_session, card_progress");
        }
    }

    /** Se oculta la que está a la vista: responderla da 409, no suma historial y la sesión sigue con la próxima. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void answeringAHiddenCardReturns409AndIsNotRecorded() {
        var oldScreen = openSession();
        assertThat(oldScreen).contains("\"house\"");
        var publicationsBefore = countPublications();
        var recordsBefore = countRecords();

        // subList: una parte de la lista, como slice en JavaScript. Acá, todas menos la primera, "house".
        importCards.importCards(sample.subList(1, 10));

        assertThat(sendAnswer(oldScreen)).hasStatus(409);
        // El aviso se guarda junto con la respuesta y el historial, después: sin aviso nuevo, no va a llegar nada.
        assertThat(countPublications()).isEqualTo(publicationsBefore);
        assertThat(countRecords()).isEqualTo(recordsBefore);
        // """ abre y cierra un texto de varias líneas.
        // isLenientlyEqualTo: compara el JSON sin importar el orden, y permite campos de más.
        assertThat(mvc.post().uri("/api/review-sessions")).bodyJson().isLenientlyEqualTo("""
                {"version": 2, "finished": false, "counter": {"newCards": 9, "failed": 0, "toReview": 0},
                 "card": {"word": "water"}}
                """);
    }

    /** Responde una tarjeta, la oculta y la vuelve a mostrar: conserva sus datos y su historial (RF-42 y RF-43). */
    @Test
    void hiddenCardKeepsItsProgressAndItsHistory() {
        var recordsBefore = countRecords();
        sendAnswer(openSession());
        var progressBefore = jdbcClient.sql("SELECT * FROM card_progress").query().listOfRows();
        // await: repite la comprobación hasta que se cumpla. El historial se guarda en segundo plano.
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        await().atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> assertThat(countRecords()).isEqualTo(recordsBefore + 1));

        importCards.importCards(sample.subList(1, 10));
        // extractingPath: lee un dato de la respuesta por su camino. $ es el JSON entero.
        assertThat(mvc.get().uri("/api/deck")).bodyJson().extractingPath("$.nextReviewOn").isNull();
        importCards.importCards(sample);

        assertThat(mvc.get().uri("/api/deck")).bodyJson().extractingPath("$.nextReviewOn").isNotNull();
        assertThat(jdbcClient.sql("SELECT * FROM card_progress").query().listOfRows()).isEqualTo(progressBefore);
        assertThat(countRecords()).isEqualTo(recordsBefore + 1);
    }

    /** Alguien abre el repaso mientras se carga la lista: espera a que termine y no recibe la oculta (RF-42). */
    @Test
    void openingWhileTheListIsLoadingWaitsForIt() {
        // "status -> { ... }" es una función que recibe un dato: Spring la llama y le pasa la transacción en curso.
        var request = transaction.execute(status -> {
            importCards.importCards(sample.subList(1, 10));
            // CompletableFuture.supplyAsync: ejecuta el pedido en otro hilo. "this::método" es una función corta.
            var opening = CompletableFuture.supplyAsync(this::openSession);
            // get espera ese tiempo como máximo. Tiene que vencerse, porque los cambios todavía no se guardaron.
            assertThatThrownBy(() -> opening.get(1, TimeUnit.SECONDS)).isInstanceOf(TimeoutException.class);
            return opening;
        });

        // join: espera el resultado. Acá los cambios ya se guardaron, así que el pedido puede seguir.
        // JsonPath: lee un dato de un JSON por su camino, como $.card.id.
        // <Integer>: el tipo del dato que se lee. Se escribe porque, en este lugar, Java no puede deducirlo.
        assertThat(JsonPath.<Integer>read(request.join(), "$.counter.newCards")).isEqualTo(9);
    }

    /** Entra al repaso y devuelve el JSON de la sesión. */
    private String openSession() {
        var response = mvc.post().uri("/api/review-sessions").exchange().getResponse();
        // UTF-8: sin indicarlo, los símbolos de la pronunciación se leerían mal.
        return new String(response.getContentAsByteArray(), StandardCharsets.UTF_8);
    }

    /** Responde "Bien" a la tarjeta que muestra esa sesión. */
    private MvcTestResult sendAnswer(String session) {
        int id = JsonPath.read(session, "$.id");
        int version = JsonPath.read(session, "$.version");
        int cardId = JsonPath.read(session, "$.card.id");
        // UUID: un identificador al azar, que en la práctica no se repite.
        // formatted: reemplaza cada %s y %d por los valores, en orden.
        return mvc.post().uri("/api/review-sessions/{id}/answers", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"answerId": "%s", "version": %d, "cardId": %d, "type": "GOOD"}
                        """.formatted(UUID.randomUUID(), version, cardId))
                .exchange();
    }

    /** Cuenta las filas del historial. */
    private long countRecords() {
        return jdbcClient.sql("SELECT count(*) FROM review_record").query(Long.class).single();
    }

    /** Cuenta los avisos publicados. */
    private long countPublications() {
        return jdbcClient.sql("SELECT count(*) FROM event_publication").query(Long.class).single();
    }
}
