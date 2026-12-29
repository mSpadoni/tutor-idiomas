package com.mateo.tutor.cards.adapter.in.file;

import com.mateo.tutor.cards.application.ImportCardsUseCase;
import java.io.IOException;
import java.nio.file.Files;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/** Decide qué tarjetas se cargan al arrancar: las del archivo propio o las de muestra. */
// @Component: Spring crea un objeto de esta clase al arrancar.
@Component
// implements ApplicationRunner: Spring llama a run una vez, cuando la app terminó de armarse.
// Si run falla, la app no arranca.
class CardFileLoader implements ApplicationRunner {

    // Logger: escribe mensajes en el registro del servidor.
    private static final Logger LOG = LoggerFactory.getLogger(CardFileLoader.class);
    // ClassPathResource: un archivo que viaja dentro de la app; está en src/main/resources.
    // Resource: un archivo, exista o no.
    private static final Resource SAMPLE = new ClassPathResource("cards-sample.json");

    private final Resource ownFile;
    private final CardFileReader fileReader;
    private final ImportCardsUseCase importCards;

    /** Recibe de Spring la ruta del archivo propio, el que lee archivos y el caso de uso que carga las tarjetas. */
    // @Value: trae un valor de application.yml.
    CardFileLoader(
            @Value("${tutor.cards.file}") Resource ownFile, CardFileReader fileReader,
            ImportCardsUseCase importCards) {
        this.ownFile = ownFile;
        this.fileReader = fileReader;
        this.importCards = importCards;
    }

    /** Carga el archivo propio. Si falta, conserva el mazo, y solo si está vacío carga la muestra (RF-47). */
    // @Override: cumple un método de la interfaz. @Nullable: avisa que el valor puede ser null.
    @Override
    public void run(@Nullable ApplicationArguments arguments) throws IOException {
        // notExists da true solo si es seguro que falta. Si hay algo que no se puede leer, sigue y falla más abajo.
        if (Files.notExists(ownFile.getFile().toPath())) {
            importCards.importSampleIfDeckIsEmpty(fileReader.readCards(SAMPLE));
            LOG.info("Falta el archivo de tarjetas ({}): el mazo queda como estaba o, si estaba vacío, con la muestra",
                    ownFile.getDescription());
            return;
        }
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var contents = fileReader.readCards(ownFile);
        importCards.importCards(contents);
        LOG.info("Tarjetas cargadas: {}, desde el archivo de tarjetas ({})",
                contents.size(), ownFile.getDescription());
    }
}
