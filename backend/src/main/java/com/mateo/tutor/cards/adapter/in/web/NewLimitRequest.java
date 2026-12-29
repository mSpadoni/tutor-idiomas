package com.mateo.tutor.cards.adapter.in.web;

import com.mateo.tutor.cards.errors.InvalidNewLimitException;
import io.swagger.v3.oas.annotations.media.Schema;
import org.jspecify.annotations.Nullable;

/** El límite que manda la pantalla. */
// record: clase para llevar datos que no cambian. @Nullable: avisa que el valor puede ser null.
// @Schema: lo que muestra Swagger de este dato.
// Object, y no int: con int, el lector de JSON convertiría 20.5 en 20 y "20" en 20, y un texto daría un error que
// no dice qué valores se aceptan (RF-34).
record NewLimitRequest(
        @Schema(type = "integer", minimum = "1", maximum = "999", example = "20") @Nullable Object newCardsPerDay) {

    /** Devuelve el número, o falla si lo que llegó no es un entero. El rango lo revisa el caso de uso. */
    int toLimit() {
        // instanceof con nombre: si es un Integer, lo deja en la variable limit, ya con ese tipo.
        if (newCardsPerDay instanceof Integer limit) {
            return limit;
        }
        throw new InvalidNewLimitException();
    }
}
