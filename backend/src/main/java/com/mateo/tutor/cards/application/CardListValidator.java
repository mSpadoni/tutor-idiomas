package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.domain.CardContent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.jspecify.annotations.Nullable;

/** Revisa la lista de tarjetas: que no esté vacía, que no falte ningún dato y que no haya repetidas (RF-49). */
// Sin "public": solo la usan las clases de este paquete.
final class CardListValidator {

    /** Privado para que nadie cree objetos de esta clase: solo tiene funciones. */
    private CardListValidator() {
    }

    /** Devuelve un renglón por cada problema. Los junta todos para poder corregirlos de una vez. */
    static List<String> findProblems(List<CardContent> contents) {
        if (contents.isEmpty()) {
            return List.of("La lista está vacía: tiene que tener al menos una tarjeta.");
        }
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var problems = new ArrayList<String>();
        // HashSet: conjunto sin repetidos, como Set en JavaScript. add devuelve false si el valor ya estaba.
        var words = new HashSet<String>();
        var ranks = new HashSet<Integer>();
        for (int i = 0; i < contents.size(); i++) {
            var content = contents.get(i);
            var name = "La tarjeta " + (i + 1) + (isBlank(content.word())
                    ? " (sin palabra)" : " (\"" + content.word() + "\")");

            var missing = findMissingFields(content);
            if (!missing.isEmpty()) {
                problems.add(name + ": falta " + String.join(", ", missing) + ".");
            }
            if (!isBlank(content.word()) && !words.add(content.word())) {
                problems.add(name + ": repite word.");
            }
            if (content.rank() >= 1 && !ranks.add(content.rank())) {
                problems.add(name + ": repite rank.");
            }
        }
        return problems;
    }

    /** Devuelve los campos vacíos, con el nombre que tienen en el archivo. */
    private static List<String> findMissingFields(CardContent content) {
        var missing = new ArrayList<String>();
        if (content.rank() < 1) {
            missing.add("rank");
        }
        addIfBlank(missing, "word", content.word());
        addIfBlank(missing, "ipa", content.ipa());
        addIfBlank(missing, "meaning", content.meaning());
        addIfBlank(missing, "exampleEn", content.exampleEn());
        addIfBlank(missing, "exampleEs", content.exampleEs());
        addIfBlank(missing, "source", content.source());
        return missing;
    }

    /** Anota el nombre del campo si su texto está vacío. */
    // @Nullable: avisa que el valor puede ser null.
    private static void addIfBlank(List<String> missing, String field, @Nullable String value) {
        if (isBlank(value)) {
            missing.add(field);
        }
    }

    /** Dice si falta el texto o si tiene solo espacios. */
    private static boolean isBlank(@Nullable String value) {
        return value == null || value.isBlank();
    }
}
