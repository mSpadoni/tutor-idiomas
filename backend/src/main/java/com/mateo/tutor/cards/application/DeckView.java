package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.domain.SessionCounter;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * Los datos de la pantalla inicial (RF-12).
 *
 * @param name         el nombre del mazo
 * @param counter      lo que falta hoy
 * @param inProgress   si la sesión de hoy está empezada y sin terminar
 * @param nextReviewOn la fecha más cercana en la que toca repasar algo, o null si no se repasó ninguna
 */
// record: clase para llevar datos que no cambian. @Nullable: avisa que el valor puede ser null.
public record DeckView(String name, SessionCounter counter, boolean inProgress, @Nullable LocalDate nextReviewOn) {
}
