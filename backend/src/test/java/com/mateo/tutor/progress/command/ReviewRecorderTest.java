package com.mateo.tutor.progress.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.mateo.tutor.TestDatabaseConfig;
import com.mateo.tutor.cards.CardReviewed;
import com.mateo.tutor.cards.ReviewType;
import com.mateo.tutor.progress.model.ReviewRecord;
import com.mateo.tutor.progress.model.ReviewRecordRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;

/** Cada aviso CardReviewed que se publica termina como una sola fila del historial, con todos sus datos. */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
class ReviewRecorderTest {

    private static final Duration LIMIT = Duration.ofSeconds(10);
    private static final Instant REVIEWED_AT = Instant.parse("2027-03-10T12:00:00Z");

    // @Autowired: Spring completa cada campo con el objeto que ya creó.
    // ApplicationEventPublisher: publica avisos, sin saber quién los escucha.
    // TransactionTemplate: ejecuta código en una transacción: los cambios se guardan todos o ninguno.
    // JdbcClient: ejecuta SQL directo en la base.
    @Autowired
    private ApplicationEventPublisher events;
    @Autowired
    private TransactionTemplate transaction;
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private ReviewRecordRepository reviewRecords;

    /** Publica un "Otra vez" y lee la fila guardada: tiene que tener cada dato del aviso en su lugar. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void publishedReviewIsStoredWithAllItsData() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var reviewId = UUID.randomUUID();

        // Todos los números son distintos: si el código cruzara dos datos, el test fallaría.
        publish(new CardReviewed(reviewId, 7, ReviewType.AGAIN, REVIEWED_AT, 4, 3, 20, 1, 250, 230));

        waitUntilDelivered(reviewId, 1);
        assertThat(findRecord(reviewId)).isEqualTo(
                new ReviewRecord(reviewId, 7, ReviewType.AGAIN, REVIEWED_AT, 4, 3, 20, 1, 250, 230));
    }

    /** Publica un "Ya la sé" de una tarjeta nueva: la fila tiene que guardar en 0 los tres datos de antes. */
    @Test
    void reviewOfNewCardIsStoredWithZerosBefore() {
        var reviewId = UUID.randomUUID();

        publish(new CardReviewed(reviewId, 8, ReviewType.KNOWN, REVIEWED_AT, 0, 6, 0, 3, 0, 300));

        waitUntilDelivered(reviewId, 1);
        assertThat(findRecord(reviewId)).isEqualTo(
                new ReviewRecord(reviewId, 8, ReviewType.KNOWN, REVIEWED_AT, 0, 6, 0, 3, 0, 300));
    }

    /** Publica dos veces el mismo aviso: las dos entregas salen bien, pero tiene que quedar una sola fila. */
    @Test
    void sameReviewDeliveredTwiceIsStoredOnce() {
        var review = goodReview();

        publish(review);
        waitUntilDelivered(review.reviewId(), 1);
        publish(review);
        waitUntilDelivered(review.reviewId(), 2);

        assertThat(countRecords(review.reviewId())).isEqualTo(1);
    }

    /**
     * El aviso llega mientras otra transacción está guardando el mismo: tiene que esperarla, terminar sin error
     * y dejar una sola fila.
     */
    @Test
    void sameReviewArrivingAtTheSameTimeIsStoredOnce() {
        var review = goodReview();

        // "status -> { ... }" es una función que recibe un dato: Spring la llama y le pasa la transacción en curso.
        transaction.executeWithoutResult(status -> {
            reviewRecords.addIfAbsent(new ReviewRecord(
                    review.reviewId(), review.cardId(), review.type(), review.reviewedAt(), 1, 2, 1, 3, 250, 250));
            // CompletableFuture.runAsync: ejecuta en otro hilo, para que el aviso salga en una transacción aparte.
            CompletableFuture.runAsync(() -> publish(review));
            // Esta transacción sigue abierta hasta que la otra quede frenada: así se cruzan siempre, no por azar.
            await().atMost(LIMIT).untilAsserted(() -> assertThat(countBlockedTransactions()).isEqualTo(1));
        });

        waitUntilDelivered(review.reviewId(), 1);
        assertThat(countRecords(review.reviewId())).isEqualTo(1);
    }

    /** Publica el aviso dentro de una transacción, como lo va a hacer la app al guardar una respuesta. */
    private void publish(CardReviewed review) {
        transaction.executeWithoutResult(status -> events.publishEvent(review));
    }

    /** Espera a que el historial haya recibido bien el aviso esa cantidad de veces. */
    private void waitUntilDelivered(UUID reviewId, int times) {
        // await: repite la comprobación hasta que se cumpla o pasen 10 segundos. La entrega va en segundo plano.
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        await().atMost(LIMIT).untilAsserted(() -> assertThat(countDeliveries(reviewId)).isEqualTo(times));
    }

    /** Cuenta las entregas del aviso al historial que terminaron sin error (COMPLETED). */
    private long countDeliveries(UUID reviewId) {
        // """ abre y cierra un texto de varias líneas. ":review" se reemplaza por el valor que se pasa en param.
        return jdbcClient.sql("""
                        SELECT count(*) FROM event_publication
                        WHERE serialized_event LIKE :review
                          AND listener_id LIKE '%ReviewRecorder%'
                          AND status = 'COMPLETED'
                        """)
                .param("review", "%" + reviewId + "%")
                .query(Long.class).single();
    }

    /** Cuenta las transacciones frenadas porque esperan a que termine otra. */
    private long countBlockedTransactions() {
        // pg_locks: tabla propia de PostgreSQL con los bloqueos. "NOT granted" son los que todavía esperan.
        return jdbcClient.sql("SELECT count(*) FROM pg_locks WHERE NOT granted").query(Long.class).single();
    }

    /** Lee de la base la fila de esa respuesta. Falla si no hay una, o si hay más. */
    private ReviewRecord findRecord(UUID reviewId) {
        // query(ReviewRecord.class): arma el objeto uniendo cada columna con el dato del mismo nombre.
        return jdbcClient.sql("SELECT * FROM review_record WHERE review_id = :reviewId")
                .param("reviewId", reviewId)
                .query(ReviewRecord.class).single();
    }

    /** Cuenta las filas guardadas de esa respuesta. */
    private long countRecords(UUID reviewId) {
        return jdbcClient.sql("SELECT count(*) FROM review_record WHERE review_id = :reviewId")
                .param("reviewId", reviewId)
                .query(Long.class).single();
    }

    /** Crea un aviso de ejemplo: "Bien", de vista 1 a vista 2 y de 1 a 3 días de espera. */
    private static CardReviewed goodReview() {
        return new CardReviewed(UUID.randomUUID(), 9, ReviewType.GOOD, REVIEWED_AT, 1, 2, 1, 3, 250, 250);
    }
}
