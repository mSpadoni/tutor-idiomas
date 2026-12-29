package com.mateo.tutor.cards.domain;

import org.jspecify.annotations.Nullable;

/**
 * Lo que está escrito en una tarjeta (RF-2). Va aparte del progreso, que está en {@link Card}.
 *
 * <p>Los textos pueden ser null solo mientras se revisa un archivo: {@code ImportCardsUseCase} rechaza los
 * incompletos, así que en la base están todos.
 *
 * @param rank      puesto de la palabra: 1 es la más frecuente
 * @param word      la palabra en inglés
 * @param ipa       su pronunciación escrita
 * @param meaning   su significado en español
 * @param exampleEn la frase de ejemplo en inglés
 * @param exampleEs la traducción de esa frase
 * @param source    el diccionario en el que se comprobó la palabra
 */
// record: clase para llevar datos que no cambian. @Nullable: avisa que el valor puede ser null.
public record CardContent(
        int rank, @Nullable String word, @Nullable String ipa, @Nullable String meaning,
        @Nullable String exampleEn, @Nullable String exampleEs, @Nullable String source) {
}
