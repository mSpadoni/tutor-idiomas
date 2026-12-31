package com.mateo.tutor.cards.domain;

import org.jspecify.annotations.Nullable;

/**
 * Un mazo: el principal o un submazo (RF-1 y RF-2). Se lee de la base; la app no los crea ni los cambia.
 *
 * @param id        lo identifica: 0 es el principal
 * @param name      el nombre que ve el usuario
 * @param position  su lugar en la lista de mazos
 * @param firstRank primer puesto que incluye, o null si sus tarjetas no se eligen por puesto
 * @param lastRank  último puesto que incluye, o null si sus tarjetas no se eligen por puesto
 */
// record: clase para llevar datos que no cambian. @Nullable: avisa que el valor puede ser null.
// Integer, y no int, en los puestos: es el número que admite null.
public record Deck(int id, String name, int position, @Nullable Integer firstRank, @Nullable Integer lastRank) {

    private static final int MAIN_DECK_ID = 0;

    /** Dice si es el principal, que reúne las tarjetas de todos los submazos y no tiene propias. */
    public boolean isMain() {
        return id == MAIN_DECK_ID;
    }

    /** Dice si las tarjetas de ese puesto van en este mazo. Un mazo sin puestos no incluye ninguno. */
    public boolean includesRank(int rank) {
        return firstRank != null && lastRank != null && rank >= firstRank && rank <= lastRank;
    }
}
