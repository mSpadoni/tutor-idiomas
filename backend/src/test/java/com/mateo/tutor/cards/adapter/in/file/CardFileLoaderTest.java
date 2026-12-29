package com.mateo.tutor.cards.adapter.in.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mateo.tutor.TestDatabaseConfig;
import com.mateo.tutor.cards.application.ImportCardsUseCase;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

/** Lo que hace la app al arrancar según cómo esté el archivo: bien, ausente, ilegible o con errores. */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
// @Transactional en un test: al terminar cada uno, deshace lo que guardó en la base.
@Transactional
class CardFileLoaderTest {

    // """ abre y cierra un texto de varias líneas.
    private static final String LAMP = """
            [{"rank": 77, "word": "zzlamp", "ipa": "/læmp/", "meaning": "lámpara",
              "exampleEn": "The lamp is on.", "exampleEs": "La lámpara está prendida.", "source": "Prueba"}]
            """;

    // @TempDir: carpeta vacía que JUnit crea para el test y borra al final.
    @TempDir
    private Path folder;

    // @Autowired: Spring completa cada campo con el objeto que ya creó.
    // JdbcClient: ejecuta SQL directo en la base.
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private ImportCardsUseCase importCards;
    @Autowired
    private CardFileReader fileReader;
    @Autowired
    private CardFileLoader startupLoader;
    // EntityManager: el objeto de JPA que guarda los cambios.
    @Autowired
    private EntityManager entityManager;

    /** Después de arrancar, la base tiene las 10 de muestra. Cargarlas otra vez no las duplica. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void sampleCardsAreLoadedOnceAtStartup() throws Exception {
        assertThat(countCards()).isEqualTo(10);

        startupLoader.run(null);

        assertThat(countCards()).isEqualTo(10);
    }

    /** Si el archivo falta y ya hay tarjetas, el mazo queda como estaba, sin mezclarse con la muestra (RF-47). */
    @Test
    void missingFileKeepsTheDeck() throws Exception {
        loaderFor(writeFile(LAMP)).run(null);
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var deckBefore = readDeck();

        loaderFor(folder.resolve("no-existe.json")).run(null);

        assertThat(readDeck()).isEqualTo(deckBefore);
        assertThat(findVisibleWords()).containsExactly("zzlamp");
    }

    /** Con un archivo propio, se carga su tarjeta con cada dato en su lugar y se ocultan las demás (RF-41). */
    @Test
    void ownFileIsLoadedWithAllItsFields() throws Exception {
        loaderFor(writeFile(LAMP)).run(null);

        assertThat(findVisibleWords()).containsExactly("zzlamp");
        assertThat(readDeck().getLast()).containsEntry("rank", 77).containsEntry("ipa", "/læmp/")
                .containsEntry("meaning", "lámpara").containsEntry("example_en", "The lamp is on.")
                .containsEntry("example_es", "La lámpara está prendida.").containsEntry("source", "Prueba");
    }

    /** Un archivo al que le falta un campo se rechaza, y el error dice en qué tarjeta. */
    @Test
    void incompleteFileIsRejectedNamingTheCard() throws Exception {
        assertRejected(writeFile("[{\"rank\": 1, \"word\": \"zzlamp\"}]"),
                "La tarjeta 1 (\"zzlamp\"): falta ipa, meaning, exampleEn, exampleEs, source.");
    }

    /** Un archivo vacío, mal escrito o con una tarjeta en null se rechaza y dice qué corregir (RF-49). */
    // @ParameterizedTest: repite el test con cada renglón de @CsvSource. Acá, lo que tiene el archivo y el mensaje.
    // delimiter: el signo que separa los dos datos. quoteCharacter: el que los encierra; así el JSON usa sus comillas.
    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '\'', value = {
        "''                                       | está mal escrito cerca de la línea 1",
        "[]                                       | La lista está vacía",
        "null                                     | La lista está vacía",
        "[null]                                   | La tarjeta 1 está vacía"
    })
    void brokenFilesAreRejected(String json, String expectedMessage) throws Exception {
        assertRejected(writeFile(json), expectedMessage);
    }

    /** Según el error, el mensaje dice dónde está y termina con el consejo que sirve para corregirlo (RF-49). */
    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '\'', value = {
        "{\"rank\": 1}                           | línea 1. Tiene que ser una sola lista de tarjetas, entre [ y ].",
        "[{\"rank\": 1}, 5]                      | línea 1, en la tarjeta 2. Cada tarjeta va entre { y }.",
        "[{\"rank\": 1}, {\"rank\": \"uno\"}]       | línea 1, en la tarjeta 2. El valor de rank no sirve: "
                + "rank lleva un número entero y los demás campos, un texto entre comillas.",
        "[{\"rank\": 1}, {\"rank\": 2, \"word\": }] | línea 1, en la tarjeta 2. "
                + "Revisá las comas, las comillas, las llaves y los corchetes.",
        "[{\"rank\": 1}                          | línea 1. "
                + "Revisá las comas, las comillas, las llaves y los corchetes."
    })
    void messageEndsWithTheAdviceForThatError(String json, String expectedEnding) throws Exception {
        var file = writeFile(json);

        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatThrownBy(() -> loaderFor(file).run(null)).hasMessageEndingWith(expectedEnding);
    }

    /** Si la ruta existe pero no se puede leer, falla y nombra la ruta. No la trata como un archivo que falta. */
    @Test
    void unreadableFileIsRejected() {
        // Una carpeta en el lugar del archivo: existe, pero no se puede leer como archivo.
        assertRejected(folder, "No se pudo leer");
        assertRejected(folder, folder.toString());
    }

    /** Comprueba que ese archivo se rechace con ese mensaje y que el mazo quede igual. */
    private void assertRejected(Path file, String expectedMessage) {
        var deckBefore = readDeck();

        assertThatThrownBy(() -> loaderFor(file).run(null)).hasMessageContaining(expectedMessage);

        assertThat(readDeck()).isEqualTo(deckBefore);
    }

    /** Escribe un archivo de tarjetas en la carpeta del test. */
    private Path writeFile(String json) throws IOException {
        return Files.writeString(folder.resolve("cards.json"), json);
    }

    /** Crea un cargador que lee ese archivo. */
    private CardFileLoader loaderFor(Path file) {
        // FileSystemResource: un archivo de esta computadora, fuera de la app.
        return new CardFileLoader(new FileSystemResource(file), fileReader, importCards);
    }

    /** Cuenta las tarjetas guardadas. */
    private int countCards() {
        return readDeck().size();
    }

    /** Lee todas las filas de las tarjetas, también las ocultas. */
    // Map: pares de clave y valor. Cada fila es uno, con el nombre y el valor de cada columna.
    private List<Map<String, Object>> readDeck() {
        // JPA espera hasta el final para escribir. flush lo obliga a hacerlo ahora, para poder leerlo con SQL.
        entityManager.flush();
        return jdbcClient.sql("SELECT * FROM word_card ORDER BY id").query().listOfRows();
    }

    /** Lee las palabras que no están ocultas. */
    private List<String> findVisibleWords() {
        entityManager.flush();
        return jdbcClient.sql("SELECT word FROM word_card WHERE NOT hidden").query(String.class).list();
    }
}
