package com.mateo.tutor.cards.domain;

/**
 * Cuántas tarjetas faltan hoy, por grupo (RF-9).
 *
 * @param newCards nuevas, en azul
 * @param failed   falladas que tienen que volver, en rojo
 * @param toReview para repasar, en verde
 */
// record: clase para llevar datos que no cambian.
public record SessionCounter(int newCards, int failed, int toReview) {
}
