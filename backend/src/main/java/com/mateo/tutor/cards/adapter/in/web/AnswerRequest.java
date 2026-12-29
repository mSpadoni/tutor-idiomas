package com.mateo.tutor.cards.adapter.in.web;

import com.mateo.tutor.cards.ReviewType;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * La respuesta que manda la pantalla.
 *
 * @param answerId la identifica: al reintentar se manda el mismo
 * @param version  la versión de la sesión que se veía
 * @param cardId   la tarjeta que se veía
 * @param type     AGAIN, GOOD o KNOWN
 */
// record: clase para llevar datos que no cambian.
// @NotNull: el dato es obligatorio; si falta, se responde 400 con ese mensaje.
// Integer y Long, y no int y long: son los números que admiten null, para notar que el dato falta.
record AnswerRequest(
        @NotNull(message = "Falta answerId.") UUID answerId,
        @NotNull(message = "Falta version.") Integer version,
        @NotNull(message = "Falta cardId.") Long cardId,
        @NotNull(message = "Falta type.") ReviewType type) {
}
