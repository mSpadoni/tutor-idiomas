package com.mateo.tutor.cards.domain;

import com.mateo.tutor.cards.ReviewType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Las tarjetas de una sesión: cuáles faltan y cuáles ya se terminaron. El orden inicial lo decide {@link CardMixer}.
 * No cambia: cada acción devuelve una cola nueva.
 *
 * @param pending   las que faltan. La primera es la que se está mostrando
 * @param completed las que ya se acertaron, y las falladas que se ocultaron antes de volver
 */
// record: clase para llevar datos que no cambian.
public record SessionQueue(List<QueuedCard> pending, List<QueuedCard> completed) {

    // Cuántas tarjetas se muestran antes de que vuelva una fallada (RF-19).
    private static final int CARDS_BEFORE_REPEATING = 5;

    /** Se ejecuta al crear la cola: guarda copias, para que nadie pueda cambiar las listas desde afuera. */
    // Constructor compacto: no repite los parámetros. Java guarda los datos solo, al terminar este bloque.
    public SessionQueue {
        pending = List.copyOf(pending);
        completed = List.copyOf(completed);
    }

    /** Crea la cola del día, con todas las tarjetas por responder. */
    public static SessionQueue create(List<Card> due, List<Card> newCards) {
        return new SessionQueue(CardMixer.mix(due, newCards), List.of());
    }

    /** Devuelve la tarjeta que se está mostrando, o vacío si la sesión terminó. */
    // Optional: una caja que puede estar vacía. Obliga a quien la recibe a pensar en ese caso.
    public Optional<QueuedCard> current() {
        // stream: recorre la lista.
        return pending.stream().findFirst();
    }

    /** Dice si ya no falta ninguna tarjeta. */
    public boolean isFinished() {
        return pending.isEmpty();
    }

    /** Cuenta las tarjetas repasadas. Cada una vale uno, aunque se haya respondido varias veces (RF-15). */
    public int reviewedCount() {
        return completed.size();
    }

    /** Cuenta cuántas faltan de cada grupo (RF-9). */
    public SessionCounter counter() {
        return new SessionCounter(
                pendingOf(CounterGroup.NEW).size(),
                pendingOf(CounterGroup.FAILED).size(),
                pendingOf(CounterGroup.REVIEW).size());
    }

    /** Saca la tarjeta actual: si falló, la pone 5 lugares después; si no, la da por terminada (RF-19 y RF-22). */
    public SessionQueue answerCurrent(ReviewType type) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var remaining = new ArrayList<>(pending);
        var answered = remaining.removeFirst();
        if (type == ReviewType.AGAIN) {
            // Si quedan menos de 5, va al final.
            remaining.add(Math.min(CARDS_BEFORE_REPEATING, remaining.size()), answered.markFailed());
            return new SessionQueue(remaining, completed);
        }
        var done = new ArrayList<>(completed);
        done.add(answered);
        return new SessionQueue(remaining, done);
    }

    /**
     * Reemplaza las nuevas que faltan por estas y las vuelve a repartir (RF-8). La tarjeta actual sigue primera,
     * salvo que sea una nueva que ya no entra, y las falladas quedan en su lugar.
     */
    public SessionQueue withNewCards(List<Card> newCards) {
        var reordered = new ArrayList<>(mixReviewsWith(newCards));
        putFailedCardsBack(reordered);
        return new SessionQueue(reordered, completed);
    }

    /**
     * Saca de las que faltan las tarjetas que se ocultaron (RF-42). Una fallada pasa a terminada, porque ya se
     * respondió y sigue contando como repasada. Las terminadas no cambian.
     */
    // Set: conjunto sin repetidos, como Set en JavaScript.
    public SessionQueue withoutCards(Set<Long> hiddenIds) {
        var remaining = new ArrayList<QueuedCard>();
        var done = new ArrayList<>(completed);
        for (var card : pending) {
            if (!hiddenIds.contains(card.cardId())) {
                remaining.add(card);
            } else if (card.failed()) {
                done.add(card);
            }
        }
        return new SessionQueue(remaining, done);
    }

    /** Descarta las que faltan. Las terminadas se conservan. */
    public SessionQueue dropPending() {
        return new SessionQueue(List.of(), completed);
    }

    /** Reparte estas nuevas entre los repasos que faltan. Si se está mostrando un repaso, lo deja primero. */
    private List<QueuedCard> mixReviewsWith(List<Card> newCards) {
        var reviews = pendingOf(CounterGroup.REVIEW);
        boolean isShowingReview = !isFinished() && pending.getFirst().group() == CounterGroup.REVIEW;
        if (!isShowingReview) {
            return CardMixer.spreadNewCards(reviews, newCards);
        }
        // Al repartir, una nueva queda primera. Por eso el repaso actual se aparta y se reparte solo en el resto.
        var mixed = new ArrayList<QueuedCard>();
        mixed.add(reviews.getFirst());
        // subList: una parte de la lista, como slice en JavaScript.
        mixed.addAll(CardMixer.spreadNewCards(reviews.subList(1, reviews.size()), newCards));
        return mixed;
    }

    /** Agrega a esa lista las falladas, cada una en la posición que tiene ahora en la cola. */
    private void putFailedCardsBack(List<QueuedCard> reordered) {
        for (int position = 0; position < pending.size(); position++) {
            var card = pending.get(position);
            if (card.failed()) {
                // Si salieron nuevas, la lista puede ser más corta que esa posición: en ese caso va al final.
                reordered.add(Math.min(position, reordered.size()), card);
            }
        }
    }

    /** Devuelve las que faltan de un grupo, en orden. */
    private List<QueuedCard> pendingOf(CounterGroup group) {
        // filter: crea otra lista con las que cumplen la condición, como filter en JavaScript.
        // "card -> ..." es una función que recibe un dato: en este caso, cada tarjeta de la lista.
        return pending.stream().filter(card -> card.group() == group).toList();
    }
}
