package com.mateo.tutor.cards.adapter.in.file;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mateo.tutor.TestDatabaseConfig;
import com.mateo.tutor.cards.application.ImportCardsUseCase;
import jakarta.persistence.EntityManager;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** Las tarjetas se cargan al arrancar, desde el archivo propio o, si no está, desde el de muestra. */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
// @Transactional en un test: al terminar cada uno, deshace lo que guardó en la base.
@Transactional
class CardFileLoaderTest {

    // @TempDir: carpeta vacía que JUnit crea para el test y borra al final.
    @TempDir
    private Path folder;

    // @Autowired: Spring completa cada campo con el objeto que ya creó.
    // JdbcClient: ejecuta SQL directo en la base. JsonMapper: convierte JSON en objetos.
    @Autowired
    private JdbcClient jdbcClient;
    @Autowired
    private ImportCardsUseCase importCards;
    @Autowired
    private JsonMapper jsonMapper;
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

    /** Si el archivo no existe, se cargan las de muestra en lugar de fallar. */
    @Test
    void missingFileFallsBackToTheSample() throws Exception {
        loaderFor(folder.resolve("no-existe.json")).run(null);

        assertThat(countCards()).isEqualTo(10);
    }

    /** Con un archivo propio, se carga su tarjeta con cada dato en su lugar. */
    @Test
    void ownFileIsLoadedWithAllItsFields() throws Exception {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        // """ abre y cierra un texto de varias líneas.
        var file = Files.writeString(folder.resolve("cards.json"), """
                [{"rank": 77, "word": "zzlamp", "ipa": "/læmp/", "meaning": "lámpara",
                  "exampleEn": "The lamp is on.", "exampleEs": "La lámpara está prendida.", "source": "Prueba"}]
                """);

        loaderFor(file).run(null);
        // JPA espera hasta el final para escribir. flush lo obliga a hacerlo ahora, para poder leerlo con SQL.
        entityManager.flush();

        // listOfRows: devuelve cada fila como un objeto con el nombre y el valor de cada columna.
        var row = jdbcClient.sql("SELECT * FROM word_card WHERE word = 'zzlamp'").query().listOfRows().getFirst();
        assertThat(row).containsEntry("rank", 77).containsEntry("ipa", "/læmp/")
                .containsEntry("meaning", "lámpara").containsEntry("example_en", "The lamp is on.")
                .containsEntry("example_es", "La lámpara está prendida.").containsEntry("source", "Prueba");
    }

    /** Un archivo al que le falta un campo se rechaza, y el error dice en qué tarjeta. */
    @Test
    void incompleteFileIsRejectedNamingTheCard() throws Exception {
        var file = Files.writeString(folder.resolve("cards.json"), "[{\"rank\": 1, \"word\": \"zzlamp\"}]");

        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatThrownBy(() -> loaderFor(file).run(null))
                .hasMessageContaining("La tarjeta 1 (\"zzlamp\"): falta ipa, meaning, exampleEn, exampleEs, source.");
        assertThat(countCards()).isEqualTo(10);
    }

    /** Crea un cargador que lee ese archivo. */
    private CardFileLoader loaderFor(Path file) {
        // FileSystemResource: un archivo de esta computadora, fuera de la app.
        return new CardFileLoader(new FileSystemResource(file), jsonMapper, importCards);
    }

    /** Cuenta las tarjetas guardadas. */
    private long countCards() {
        entityManager.flush();
        return jdbcClient.sql("SELECT count(*) FROM word_card").query(Long.class).single();
    }
}
