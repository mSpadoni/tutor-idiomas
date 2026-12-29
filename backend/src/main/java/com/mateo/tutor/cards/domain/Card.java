package com.mateo.tutor.cards.domain;

import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * El progreso del usuario con una tarjeta. No cambia: cada respuesta crea una tarjeta con los datos nuevos.
 *
 * @param id                   identifica la tarjeta
 * @param rank                 puesto de la palabra: 1 es la más frecuente
 * @param level                cuánto la conoce el usuario
 * @param intervalDays         espera: días hasta el próximo repaso. 0 si es nueva, o de 1 a 120
 * @param ease                 facilidad multiplicada por 100 (250 es 2,50). 0 si es nueva, o de 130 a 300
 * @param nextReviewOn         fecha del próximo repaso, o null si es nueva
 * @param firstSeenOn          día en que se respondió por primera vez, o null si es nueva
 * @param hasUnrecoveredFailure si falló y todavía no recibió un "Bien" en una sesión posterior
 */
// record: clase para llevar datos que no cambian. Java genera el constructor y un método para leer cada dato.
// @Nullable: avisa que el valor puede ser null.
public record Card(
        long id, int rank, Level level, int intervalDays, int ease,
        @Nullable LocalDate nextReviewOn, @Nullable LocalDate firstSeenOn, boolean hasUnrecoveredFailure) {

    /** Crea una tarjeta que nunca se respondió: todavía no tiene espera, facilidad ni fechas. */
    public static Card createNew(long id, int rank) {
        return new Card(id, rank, Level.NEW, 0, 0, null, null, false);
    }

    /** Dice si nunca se respondió. */
    public boolean isNew() {
        return level == Level.NEW;
    }

    /** Dice si está pendiente ese día: ya se vio y le tocaba en esa fecha o antes (RF-39). */
    public boolean isDue(LocalDate today) {
        return nextReviewOn != null && !nextReviewOn.isAfter(today);
    }

    /** Dice si se puede usar "Ya la sé": no, mientras tenga un fallo sin recuperar (RF-35). */
    public boolean canBeMarkedKnown() {
        return !hasUnrecoveredFailure;
    }
}
