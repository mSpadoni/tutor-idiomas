package com.mateo.tutor.progress.model;

import com.mateo.tutor.cards.ReviewType;
import java.time.Instant;
import java.util.UUID;

/**
 * Una fila del historial: una respuesta del usuario, con los datos de la tarjeta antes y después (RF-29).
 *
 * @param reviewId       identifica la respuesta: no hay dos filas con el mismo
 * @param cardId         la tarjeta que se respondió
 * @param type           qué respondió el usuario
 * @param reviewedAt     el momento exacto en que respondió
 * @param levelBefore    0 nueva, 1 a 5 vista, 6 aprendida
 * @param levelAfter     1 a 5 vista, 6 aprendida
 * @param intervalBefore espera en días hasta el próximo repaso: 0 si era nueva
 * @param intervalAfter  espera en días hasta el próximo repaso
 * @param easeBefore     facilidad multiplicada por 100 (250 es 2,50): 0 si era nueva
 * @param easeAfter      facilidad multiplicada por 100
 */
// record: clase para llevar datos que no cambian. Sirve acá porque una fila del historial nunca se modifica.
public record ReviewRecord(
        UUID reviewId, long cardId, ReviewType type, Instant reviewedAt,
        int levelBefore, int levelAfter,
        int intervalBefore, int intervalAfter,
        int easeBefore, int easeAfter) {
}
