package com.mateo.tutor.cards.adapter.in.file;

import com.mateo.tutor.cards.domain.CardContent;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.exc.StreamReadException;
import tools.jackson.databind.json.JsonMapper;

/** Lee un archivo de tarjetas y lo convierte en las que usa la app. Si no puede, dice qué hay que corregir. */
// @Component: Spring crea un objeto de esta clase al arrancar y lo entrega a quien lo pida.
@Component
class CardFileReader {

    // JsonMapper: convierte JSON en objetos, como JSON.parse, pero con tipos.
    private final JsonMapper jsonMapper;

    /** Recibe de Spring el lector de JSON. */
    CardFileReader(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    /** Lee un archivo y lo convierte en tarjetas. Si no puede, dice qué archivo es y qué le pasa (RF-49). */
    // Resource: un archivo, exista o no.
    List<CardContent> readCards(Resource file) {
        // catch: atrapa el error y lo reemplaza por uno que se entiende. El original va adentro, como causa.
        try {
            return toContents(jsonMapper.readValue(file.getContentAsByteArray(), CardFileEntry[].class));
        } catch (IOException cause) {
            throw new IllegalArgumentException("No se cargó ninguna tarjeta. No se pudo leer " + describe(file)
                    + ". Revisá que sea un archivo y que la app tenga permiso para leerlo.", cause);
        } catch (JacksonException cause) {
            throw new IllegalArgumentException("No se cargó ninguna tarjeta: " + describe(file) + " está mal escrito "
                    + locate(cause) + ". " + advise(cause), cause);
        }
    }

    /** Convierte lo que se leyó en el contenido que usa la app. */
    // @Nullable: avisa que el valor puede ser null.
    private static List<CardContent> toContents(CardFileEntry @Nullable [] entries) {
        // El archivo dice solo "null": es lo mismo que una lista vacía, y como tal se rechaza después.
        if (entries == null) {
            return List.of();
        }
        // indexOf: el lugar del primer null, o -1 si no hay ninguno.
        int emptyEntry = Arrays.asList(entries).indexOf(null);
        if (emptyEntry >= 0) {
            throw new IllegalArgumentException(
                    "No se cargó ninguna tarjeta. La tarjeta " + (emptyEntry + 1) + " está vacía: dice null.");
        }
        // stream: recorre la lista. map crea otra, como map en JavaScript.
        // "Clase::método" es una función corta: en este caso, convierte cada tarjeta del archivo.
        return Arrays.stream(entries).map(CardFileEntry::toContent).toList();
    }

    /** Dice en qué línea está el error de escritura y, si es de una tarjeta, en cuál. */
    private static String locate(JacksonException error) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var line = "cerca de la línea " + error.getLocation().getLineNr();
        // getPath: el camino hasta el error. El primer paso es el lugar de la tarjeta en la lista, desde 0.
        return error.getPath().isEmpty()
                ? line
                : line + ", en la tarjeta " + (error.getPath().getFirst().getIndex() + 1);
    }

    /** Dice cómo corregir el error de escritura, según hasta dónde se pudo leer. */
    private static String advise(JacksonException error) {
        var path = error.getPath();
        // El segundo paso del camino es el campo: si está, la tarjeta se entendió y el problema es ese valor.
        if (path.size() > 1) {
            return "El valor de " + path.get(1).getPropertyName() + " no sirve: "
                    + "rank lleva un número entero y los demás campos, un texto entre comillas.";
        }
        // StreamReadException: el texto no es JSON; por ejemplo, falta una coma o algo quedó sin cerrar.
        // instanceof: dice si el objeto es de esa clase.
        if (error instanceof StreamReadException) {
            return "Revisá las comas, las comillas, las llaves y los corchetes.";
        }
        // Es JSON, pero no lo que se esperaba: una lista por fuera y tarjetas adentro.
        return path.isEmpty()
                ? "Tiene que ser una sola lista de tarjetas, entre [ y ]."
                : "Cada tarjeta va entre { y }.";
    }

    /** Devuelve la ruta del archivo, para los mensajes. */
    private static String describe(Resource file) {
        return "el archivo de tarjetas (" + file.getDescription() + ")";
    }
}
