package com.mateo.tutor.cards.adapter.in.file;

import com.mateo.tutor.cards.domain.CardContent;
import org.jspecify.annotations.Nullable;

/** Una tarjeta tal como está escrita en el archivo. Un campo que falta llega como null. */
// record: clase para llevar datos que no cambian. @Nullable: avisa que el valor puede ser null.
// Integer, y no int: es el número que admite null, para notar que el puesto falta.
record CardFileEntry(
        @Nullable Integer rank, @Nullable String word, @Nullable String ipa, @Nullable String meaning,
        @Nullable String exampleEn, @Nullable String exampleEs, @Nullable String source) {

    /** La convierte en el contenido que usa la app. Un puesto que falta queda en 0, que no es válido. */
    CardContent toContent() {
        return new CardContent(rank == null ? 0 : rank, word, ipa, meaning, exampleEn, exampleEs, source);
    }
}
