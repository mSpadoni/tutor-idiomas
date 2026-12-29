package com.mateo.tutor.cards.adapter.in.file;

import com.mateo.tutor.cards.application.ImportCardsUseCase;
import java.io.IOException;
import java.util.Arrays;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** Lee el archivo de tarjetas al arrancar y las carga en la base. Si el archivo está mal, la app no arranca. */
// @Component: Spring crea un objeto de esta clase al arrancar.
@Component
// implements ApplicationRunner: Spring llama a run una vez, cuando la app terminó de armarse.
class CardFileLoader implements ApplicationRunner {

    // Logger: escribe mensajes en el registro del servidor.
    private static final Logger LOG = LoggerFactory.getLogger(CardFileLoader.class);
    // ClassPathResource: un archivo que viaja dentro de la app; está en src/main/resources.
    // Resource: un archivo, exista o no.
    private static final Resource SAMPLE = new ClassPathResource("cards-sample.json");

    private final Resource ownFile;
    // JsonMapper: convierte JSON en objetos, como JSON.parse, pero con tipos.
    private final JsonMapper jsonMapper;
    private final ImportCardsUseCase importCards;

    /** Recibe de Spring la ruta del archivo propio, el lector de JSON y el caso de uso que carga las tarjetas. */
    // @Value: trae un valor de application.yml.
    CardFileLoader(
            @Value("${tutor.cards.file}") Resource ownFile, JsonMapper jsonMapper, ImportCardsUseCase importCards) {
        this.ownFile = ownFile;
        this.jsonMapper = jsonMapper;
        this.importCards = importCards;
    }

    /** Carga el archivo propio o, si no está, el de muestra. */
    // @Override: cumple un método de la interfaz. @Nullable: avisa que el valor puede ser null.
    @Override
    public void run(@Nullable ApplicationArguments arguments) throws IOException {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var file = ownFile.exists() ? ownFile : SAMPLE;
        // try con paréntesis: cierra el archivo al terminar, aunque haya un error.
        try (var json = file.getInputStream()) {
            var entries = jsonMapper.readValue(json, CardFileEntry[].class);
            // stream: recorre la lista. map crea otra, como map en JavaScript.
            // "Clase::método" es una función corta: en este caso, convierte cada tarjeta del archivo.
            importCards.importCards(Arrays.stream(entries).map(CardFileEntry::toContent).toList());
            LOG.info("Tarjetas cargadas: {}, desde {}", entries.length, file.getDescription());
        }
    }
}
