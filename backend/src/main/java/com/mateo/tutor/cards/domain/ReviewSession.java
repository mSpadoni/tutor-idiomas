package com.mateo.tutor.cards.domain;

import com.mateo.tutor.cards.ReviewType;
import java.time.LocalDate;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Una sesión de repaso. No cambia: cada acción devuelve una sesión nueva, con la versión siguiente.
 *
 * @param id           la identifica, o null si todavía no se guardó: lo pone la base
 * @param startedOn    día en que empezó. Todas sus respuestas cuentan para ese día (RF-36)
 * @param version      sube con cada cambio. Sirve para detectar una pantalla desactualizada
 * @param lastAnswerId la última respuesta recibida, o null si no hubo. Sirve para no registrarla dos veces (RF-30)
 * @param queue        sus tarjetas
 */
// record: clase para llevar datos que no cambian. @Nullable: avisa que el valor puede ser null.
public record ReviewSession(
        @Nullable Long id, LocalDate startedOn, int version, @Nullable UUID lastAnswerId, SessionQueue queue) {

    /** Crea la sesión de ese día. */
    public static ReviewSession start(LocalDate today, SessionQueue queue) {
        return new ReviewSession(null, today, 1, null, queue);
    }

    /** Dice si ya no falta ninguna tarjeta. */
    public boolean isFinished() {
        return queue.isFinished();
    }

    /** Dice si se puede responder: hasta terminarla, o como máximo hasta el segundo cambio de día (RF-14). */
    public boolean acceptsAnswersOn(LocalDate today) {
        return !isFinished() && !today.isAfter(startedOn.plusDays(1));
    }

    /** Aplica una respuesta a la tarjeta actual y anota cuál fue. */
    public ReviewSession answer(ReviewType type, UUID answerId) {
        return new ReviewSession(id, startedOn, version + 1, answerId, queue.answerCurrent(type));
    }

    /** Cambia las tarjetas de la sesión, por ejemplo al subir el límite de nuevas. */
    public ReviewSession withQueue(SessionQueue newQueue) {
        return new ReviewSession(id, startedOn, version + 1, lastAnswerId, newQueue);
    }

    /** La termina sin responder lo que faltaba, porque empieza la del día nuevo. */
    public ReviewSession close() {
        return withQueue(queue.dropPending());
    }
}
