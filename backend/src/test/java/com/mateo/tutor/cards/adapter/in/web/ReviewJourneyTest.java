package com.mateo.tutor.cards.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.mateo.tutor.TestDatabaseConfig;
import com.mateo.tutor.cards.ReviewType;
import com.mateo.tutor.shared.StudyDay;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Un repaso entero, de punta a punta: los mismos pedidos que hace la pantalla, en orden, y lo que queda guardado. */
// @SpringBootTest: arranca la app completa. RANDOM_PORT: esta vez abre un puerto de verdad, uno libre cualquiera.
// Ningún otro test arranca así: por eso Spring le da una app y una base propias, sin datos de otros.
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
// @AutoConfigureRestTestClient: prepara el RestTestClient, que hace pedidos HTTP reales, como fetch.
@AutoConfigureRestTestClient
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
class ReviewJourneyTest {

    // @Autowired: Spring completa cada campo con el objeto que ya creó.
    // JdbcClient: ejecuta SQL directo en la base.
    @Autowired
    private RestTestClient client;
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private StudyDay studyDay;

    /**
     * Con 3 nuevas por día: falla "house", marca "water" como sabida, acierta "friend", vuelve a fallar "house" y la
     * acierta. Tiene que terminar con 3 repasadas, próximo repaso mañana y 5 filas en el historial.
     */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void aWholeReviewFromTheDeckToTheHistory() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var tomorrow = studyDay.today().plusDays(1);
        client.put().uri("/api/settings/new-cards-limit").body(new NewLimitRequest(3)).exchange()
                .expectStatus().isOk();
        assertThat(readDeck().counter()).isEqualTo(new CounterResponse(3, 0, 0));

        var session = openSession();
        assertShows(session, "house", new CounterResponse(3, 0, 0));

        session = answer(session, ReviewType.AGAIN);
        assertShows(session, "water", new CounterResponse(2, 1, 0));

        session = answer(session, ReviewType.KNOWN);
        assertShows(session, "friend", new CounterResponse(1, 1, 0));

        session = answer(session, ReviewType.GOOD);
        assertShows(session, "house", new CounterResponse(0, 1, 0));
        assertThat(session.card().canMarkKnown()).isFalse();

        // Segundo fallo. Es la única que queda, así que aparece otra vez, también después de salir y volver.
        session = answer(session, ReviewType.AGAIN);
        assertShows(session, "house", new CounterResponse(0, 1, 0));
        assertThat(openSession()).isEqualTo(session);

        session = answer(session, ReviewType.GOOD);
        assertThat(session.finished()).isTrue();
        assertThat(session.reviewedCount()).isEqualTo(3);
        assertThat(session.nextReviewOn()).isEqualTo(tomorrow);

        // Al volver al mazo, no falta nada y dice lo mismo que el resumen.
        assertThat(readDeck()).isEqualTo(new DeckResponse(
                "Palabras más frecuentes", new CounterResponse(0, 0, 0), false, tomorrow));

        assertHistoryHasTheFiveAnswers();
    }

    /** Comprueba que el historial tenga las 5 respuestas, en orden, con el nivel y la espera antes y después. */
    private void assertHistoryHasTheFiveAnswers() {
        // await: repite la comprobación hasta que se cumpla. El historial se guarda en segundo plano.
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> assertThat(readHistory()).containsExactly(
                "house AGAIN: nivel 0 a 1, espera 0 a 1",
                "water KNOWN: nivel 0 a 6, espera 0 a 3",
                "friend GOOD: nivel 0 a 1, espera 0 a 1",
                "house AGAIN: nivel 1 a 1, espera 1 a 1",
                "house GOOD: nivel 1 a 1, espera 1 a 1"));
    }

    /** Pide el mazo, como la pantalla inicial. */
    private DeckResponse readDeck() {
        // expectBody: convierte el JSON de la respuesta en un objeto de esa clase.
        return client.get().uri("/api/deck").exchange().expectStatus().isOk()
                .expectBody(DeckResponse.class).returnResult().getResponseBody();
    }

    /** Empieza la sesión o la retoma. */
    private SessionResponse openSession() {
        return client.post().uri("/api/review-sessions").exchange().expectStatus().isOk()
                .expectBody(SessionResponse.class).returnResult().getResponseBody();
    }

    /** Responde la tarjeta que muestra esa sesión y devuelve cómo sigue. */
    private SessionResponse answer(SessionResponse session, ReviewType type) {
        // {id} se reemplaza por el valor que sigue.
        return client.post().uri("/api/review-sessions/{id}/answers", session.id())
                .body(new AnswerRequest(UUID.randomUUID(), session.version(), session.card().id(), type))
                .exchange().expectStatus().isOk()
                .expectBody(SessionResponse.class).returnResult().getResponseBody();
    }

    /** Comprueba qué palabra se ve y qué dice el contador. */
    private static void assertShows(SessionResponse session, String word, CounterResponse counter) {
        assertThat(session.card().word()).isEqualTo(word);
        assertThat(session.counter()).isEqualTo(counter);
    }

    /** Lee el historial en orden, con una línea de texto por respuesta. */
    private List<String> readHistory() {
        // """ abre y cierra un texto de varias líneas. format: reemplaza cada %s por los valores, en orden.
        return jdbcClient.sql("""
                SELECT format('%s %s: nivel %s a %s, espera %s a %s',
                              word, type, level_before, level_after, interval_before, interval_after)
                FROM review_record JOIN word_card ON word_card.id = card_id
                ORDER BY reviewed_at
                """).query(String.class).list();
    }
}
