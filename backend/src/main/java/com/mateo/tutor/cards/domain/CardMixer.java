package com.mateo.tutor.cards.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Decide en qué orden van las tarjetas: ordena cada grupo y reparte las nuevas entre los repasos (RF-5 y RF-6). */
// Sin "public": solo la usan las clases de este paquete.
final class CardMixer {

    /** Privado para que nadie cree objetos de esta clase: solo tiene funciones. */
    private CardMixer() {
    }

    /** Arma el orden del día con las tarjetas para repasar y las nuevas. */
    static List<QueuedCard> mix(List<Card> due, List<Card> newCards) {
        return spreadNewCards(sortReviews(due), newCards);
    }

    /**
     * Reparte las nuevas de forma pareja entre los repasos, que quedan en el orden en que llegan (RF-6).
     * Con 6 repasos y 3 nuevas: nueva, 2 repasos, nueva, 2 repasos, nueva, 2 repasos.
     */
    static List<QueuedCard> spreadNewCards(List<QueuedCard> reviews, List<Card> newCards) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var sortedNewCards = sortNewCards(newCards);
        var mixed = new ArrayList<QueuedCard>();
        int reviewsPlaced = 0;
        for (int i = 0; i < sortedNewCards.size(); i++) {
            // Cuántos repasos tienen que ir, en total, antes de esta nueva. La división entre enteros descarta los
            // decimales: por eso la cantidad entre una nueva y la siguiente varía como máximo en 1.
            int reviewsBefore = i * reviews.size() / sortedNewCards.size();
            // subList: una parte de la lista, como slice en JavaScript.
            mixed.addAll(reviews.subList(reviewsPlaced, reviewsBefore));
            mixed.add(sortedNewCards.get(i));
            reviewsPlaced = reviewsBefore;
        }
        mixed.addAll(reviews.subList(reviewsPlaced, reviews.size()));
        return mixed;
    }

    /** Ordena los repasos de la fecha más antigua a la más reciente (RF-5). */
    private static List<QueuedCard> sortReviews(List<Card> due) {
        // stream: recorre la lista. sorted y map crean otra, como sort y map en JavaScript.
        // Comparator: dice cómo ordenar. Con la misma fecha, va primero la palabra más frecuente.
        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada tarjeta.
        // "card -> ..." es una función que recibe un dato: en este caso, cada tarjeta de la lista.
        return due.stream()
                .sorted(Comparator.comparing(Card::nextReviewOn).thenComparing(Card::rank))
                .map(card -> new QueuedCard(card.id(), false, false))
                .toList();
    }

    /** Ordena las nuevas de la más frecuente a la menos frecuente (RF-5). */
    private static List<QueuedCard> sortNewCards(List<Card> newCards) {
        return newCards.stream()
                .sorted(Comparator.comparing(Card::rank))
                .map(card -> new QueuedCard(card.id(), true, false))
                .toList();
    }
}
