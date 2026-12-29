package com.mateo.tutor.cards.application.port;

import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.CardContent;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Lo que los casos de uso necesitan de donde estén guardadas las tarjetas. No dice cómo se hace.
 *
 * <p>Una tarjeta oculta es la que tiene una palabra que ya no está en la lista del mazo. No sale en las
 * pendientes, en las nuevas ni en la fecha del próximo repaso (RF-42).
 */
// interface: una lista de métodos sin código. La clase que la cumple está en adapter/out/persistence.
// Así los casos de uso no dependen de la base y en los tests se usa una versión en memoria.
public interface CardRepository {

    /** Busca una tarjeta con su progreso. Si nunca se respondió, viene como nueva. */
    // Optional: una caja que puede estar vacía. Acá, si la tarjeta no existe.
    Optional<Card> findById(long id);

    /** Busca lo que está escrito en una tarjeta. */
    Optional<CardContent> findContent(long id);

    /** Trae todas las pendientes: las que tocaban ese día o antes. */
    List<Card> findDue(LocalDate today);

    /** Trae las nuevas más frecuentes, hasta esa cantidad. */
    List<Card> findNew(int max);

    /** Cuenta las tarjetas que se respondieron por primera vez ese día, también las ocultas: ya gastaron el límite. */
    int countFirstSeenOn(LocalDate day);

    /** Devuelve la fecha del próximo repaso más cercano, o vacío si no se repasó ninguna. */
    Optional<LocalDate> findNextReviewDate();

    /** Guarda el progreso de una tarjeta. */
    void save(Card card);

    /** Dice si no hay ninguna tarjeta guardada, ni siquiera oculta. */
    boolean isDeckEmpty();

    /**
     * Deja el mazo igual que la lista, sin tocar el progreso: agrega las que no están, corrige y vuelve a mostrar
     * las que ya están, y oculta las que faltan. Devuelve los ids de las que ocultó en esta carga.
     */
    // Set: conjunto sin repetidos, como Set en JavaScript.
    Set<Long> replaceDeck(List<CardContent> contents);
}
