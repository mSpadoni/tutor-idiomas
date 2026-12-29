package com.mateo.tutor.cards.adapter.in.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mateo.tutor.TestDatabaseConfig;
import com.mateo.tutor.TutorApplication;
import com.mateo.tutor.cards.application.ImportCardsUseCase;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.postgresql.util.PSQLException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * La carga de la lista guardando de verdad: con el mazo vacío, con una falla a la mitad y al arrancar otra app.
 *
 * <p>No usa {@code @Transactional}, para comprobar que la app deshace sola los cambios cuando algo falla.
 */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
class CardListStartupTest {

    // @TempDir: carpeta vacía que JUnit crea para el test y borra al final.
    @TempDir
    private Path folder;

    // @Autowired: Spring completa cada campo con el objeto que ya creó.
    // JdbcClient: ejecuta SQL directo en la base.
    // Environment: la configuración de la app que ya arrancó.
    // PostgreSQLContainer: la PostgreSQL en Docker de los tests. Dice en qué dirección quedó y cuáles son sus claves.
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private CardFileReader fileReader;
    @Autowired
    private ImportCardsUseCase importCards;
    @Autowired
    private Environment environment;
    @Autowired
    private PostgreSQLContainer postgres;

    /** Deja otra vez las 10 de muestra, para no afectar a otros tests. */
    // @AfterEach: se ejecuta después de cada test, aunque haya fallado.
    @AfterEach
    void restoreSample() throws Exception {
        deleteDeck();
        loaderFor(folder.resolve("no-existe.json")).run(null);
    }

    /** Falta el archivo y el mazo está vacío: se cargan las 10 de muestra (RF-47). */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void missingFileLoadsTheSampleIntoAnEmptyDeck() throws Exception {
        deleteDeck();

        loaderFor(folder.resolve("no-existe.json")).run(null);

        assertThat(readDeck()).hasSize(10);
    }

    /** El archivo está, pero sin tarjetas, y el mazo también está vacío: falla y no carga la muestra (RF-49). */
    @Test
    void emptyListDoesNotLoadTheSample() throws Exception {
        deleteDeck();
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var file = writeFile("[]");

        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatThrownBy(() -> loaderFor(file).run(null)).hasMessageContaining("La lista está vacía");

        assertThat(readDeck()).isEmpty();
    }

    /** La base rechaza la segunda tarjeta: tampoco queda la primera, y el mazo sigue como estaba. */
    @Test
    void failureHalfwayUndoesEverything() throws Exception {
        var deckBefore = readDeck();
        // El carácter 0 pasa la revisión de la lista, pero PostgreSQL no lo guarda: falla con la primera ya agregada.
        var file = writeFile("[" + card(1, "zzlamp", "lámpara") + "," + card(2, "zzspoon", "\\u0000") + "]");

        // rootCause: el primer error, el que causó los demás. PSQLException: un error que devuelve PostgreSQL.
        assertThatThrownBy(() -> loaderFor(file).run(null)).rootCause().isInstanceOf(PSQLException.class);

        assertThat(readDeck()).isEqualTo(deckBefore);
    }

    /** Arranca otra app con una tarjeta incompleta: no llega a arrancar, dice cuál es y no cambia el mazo (RF-49). */
    @Test
    void appDoesNotStartWithAnIncompleteCard() throws Exception {
        var deckBefore = readDeck();
        var file = writeFile("[" + card(1, "zzlamp", "lámpara") + "," + card(2, "zzspoon", "") + "]");

        assertThatThrownBy(() -> startAnotherApp(file))
                .hasStackTraceContaining("La tarjeta 2 (\"zzspoon\"): falta meaning.");

        assertThat(readDeck()).isEqualTo(deckBefore);
    }

    /** Arranca la app con ese archivo, en un puerto libre y con la misma base que este test. */
    private void startAnotherApp(Path file) {
        // try con paréntesis: si llegara a arrancar, la apaga al terminar.
        // Cada "--nombre=valor" reemplaza un valor de application.yml. El puerto 0 quiere decir "cualquiera libre".
        try (var app = SpringApplication.run(TutorApplication.class,
                "--server.port=0",
                "--tutor.cards.file=" + file.toUri(),
                "--spring.datasource.url=" + postgres.getJdbcUrl(),
                "--spring.datasource.password=" + environment.getProperty("spring.datasource.password"),
                "--spring.flyway.password=" + environment.getProperty("spring.flyway.password"))) {
            assertThat(app.isRunning()).as("la app no tenía que arrancar").isFalse();
        }
    }

    /** Crea un cargador que lee ese archivo. */
    private CardFileLoader loaderFor(Path file) {
        // FileSystemResource: un archivo de esta computadora, fuera de la app.
        return new CardFileLoader(new FileSystemResource(file), fileReader, importCards);
    }

    /** Escribe un archivo de tarjetas en la carpeta del test. */
    private Path writeFile(String json) throws IOException {
        return Files.writeString(folder.resolve("cards.json"), json);
    }

    /** Arma el JSON de una tarjeta inventada. */
    private static String card(int rank, String word, String meaning) {
        // """ abre y cierra un texto de varias líneas. formatted: reemplaza cada %d y %s por los valores, en orden.
        return """
                {"rank": %d, "word": "%s", "ipa": "/x/", "meaning": "%s",
                 "exampleEn": "Example.", "exampleEs": "Ejemplo.", "source": "Prueba"}
                """.formatted(rank, word, meaning);
    }

    /** Lee todas las filas de las tarjetas, también las ocultas. */
    // Map: pares de clave y valor. Cada fila es uno, con el nombre y el valor de cada columna.
    private List<Map<String, Object>> readDeck() {
        return jdbcClient.sql("SELECT * FROM word_card ORDER BY id").query().listOfRows();
    }

    /** Vacía el mazo. Se conecta como dueño de las tablas, porque el usuario de la app no puede borrar palabras. */
    private void deleteDeck() throws SQLException {
        // DriverManager: abre una conexión directa a la base, sin pasar por Spring. createStatement: prepara el
        // objeto que ejecuta el SQL. TRUNCATE: borra todas las filas de esas tablas.
        try (var owner = DriverManager.getConnection(
                postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
                var statement = owner.createStatement()) {
            statement.execute("TRUNCATE session_card, review_session, card_progress, word_card");
        }
    }
}
