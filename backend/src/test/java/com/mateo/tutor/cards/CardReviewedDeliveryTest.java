package com.mateo.tutor.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.mateo.tutor.TestDatabaseConfig;
import java.time.Duration;
import java.time.Instant;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.transaction.support.TransactionTemplate;

/** El aviso llega a quien lo escucha y, si ese falla, queda guardado como pendiente. */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
class CardReviewedDeliveryTest {

    private static final Duration LIMIT = Duration.ofSeconds(10);
    private static final long BROKEN_CARD = 999;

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
    private RecordingListener listener;

    /**
     * Publica un aviso y espera a que llegue a quien lo escucha y quede marcado como entregado (COMPLETED).
     * Espera porque la entrega ocurre en segundo plano.
     */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void deliveredReviewIsMarkedAsCompleted() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia. En JavaScript, var sí permite cambiarlo.
        var review = reviewOf(1);

        publish(review);

        // await: repite la comprobación hasta que se cumpla o pasen 10 segundos.
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        await().atMost(LIMIT).untilAsserted(() -> assertThat(listener.hasReceived(review)).isTrue());
        await().atMost(LIMIT).untilAsserted(() -> assertThat(findPublicationStatus(review)).isEqualTo("COMPLETED"));
    }

    /** Si quien escucha da error, el aviso no se pierde: queda guardado como fallido (FAILED) para reintentarlo. */
    @Test
    void reviewStaysStoredWhenTheListenerFails() {
        var review = reviewOf(BROKEN_CARD);

        publish(review);

        await().atMost(LIMIT).untilAsserted(() -> assertThat(findPublicationStatus(review)).isEqualTo("FAILED"));
    }

    /** Si se cancela el guardado de la respuesta, el aviso también se cancela: no se guarda ni se entrega. */
    @Test
    void reviewIsNotDeliveredWhenTheTransactionIsRolledBack() {
        var review = reviewOf(2);

        // "status -> { ... }" es una función que recibe un dato: Spring la llama y le pasa la transacción en curso.
        // setRollbackOnly: pide deshacer todo al terminar la transacción, en lugar de guardarlo.
        transaction.executeWithoutResult(status -> {
            events.publishEvent(review);
            status.setRollbackOnly();
        });

        assertThat(countPublications(review)).isZero();
        assertThat(listener.hasReceived(review)).isFalse();
    }

    /** Publica el aviso dentro de una transacción, como lo va a hacer la app al guardar una respuesta. */
    private void publish(CardReviewed review) {
        transaction.executeWithoutResult(status -> events.publishEvent(review));
    }

    /** Busca en la base en qué estado quedó el aviso: COMPLETED o FAILED. */
    private String findPublicationStatus(CardReviewed review) {
        // """ abre y cierra un texto de varias líneas. ":review" se reemplaza por el valor que se pasa en param.
        return jdbcClient.sql("""
                        SELECT status FROM event_publication
                        WHERE serialized_event LIKE :review AND listener_id LIKE '%RecordingListener%'
                        """)
                .param("review", "%" + review.reviewId() + "%")
                .query(String.class).single();
    }

    /** Cuenta cuántas veces está guardado el aviso en la base. */
    private long countPublications(CardReviewed review) {
        return jdbcClient.sql("SELECT count(*) FROM event_publication WHERE serialized_event LIKE :review")
                .param("review", "%" + review.reviewId() + "%")
                .query(Long.class).single();
    }

    /** Crea un aviso de ejemplo para esa tarjeta: "Bien", de vista 1 a vista 2 y de 1 a 3 días de espera. */
    private static CardReviewed reviewOf(long cardId) {
        return new CardReviewed(
                UUID.randomUUID(), cardId, ReviewType.GOOD, Instant.parse("2027-03-10T12:00:00Z"),
                // En orden, antes y después: nivel, espera en días y facilidad (250 es 2,50; "Bien" no la cambia).
                1, 2, 1, 3, 250, 250);
    }

    /** Imita a un módulo que escucha los avisos, como progress más adelante. Anota los que recibe. */
    static class RecordingListener {

        // ConcurrentLinkedQueue: lista que dos hilos pueden usar a la vez: uno anota avisos y el del test los consulta.
        private final Queue<CardReviewed> received = new ConcurrentLinkedQueue<>();

        /** Recibe cada aviso. Con la tarjeta 999 falla a propósito, para probar qué pasa ante un error. */
        // @ApplicationModuleListener: Spring llama al método cuando se guardó la transacción que publicó el aviso.
        // Lo hace en otro hilo y con una transacción propia.
        @ApplicationModuleListener
        void receive(CardReviewed review) {
            if (review.cardId() == BROKEN_CARD) {
                throw new IllegalStateException("Falla a propósito para el test");
            }
            received.add(review);
        }

        /** Dice si recibió ese aviso. Es un método porque Spring entrega un proxy, con los campos vacíos. */
        // Proxy: objeto que Spring pone delante del oyente. Recibe las llamadas y se las pasa.
        boolean hasReceived(CardReviewed review) {
            return received.contains(review);
        }
    }

    /** Agrega ese oyente de prueba a la app, solo durante este test. */
    // @TestConfiguration: configuración que existe solo en los tests y se suma a la de la app.
    // proxyBeanMethods = false: Spring usa la clase tal cual. Alcanza porque ningún método @Bean llama a otro.
    @TestConfiguration(proxyBeanMethods = false)
    static class ListenerConfig {

        /** Crea el oyente para que Spring lo conecte con los avisos. */
        // @Bean: Spring guarda el objeto que devuelve el método y lo entrega a quien lo pida.
        @Bean
        RecordingListener recordingListener() {
            return new RecordingListener();
        }
    }
}
