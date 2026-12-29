package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.CardContent;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Guarda las tarjetas en memoria. Reemplaza a la base en los tests de los casos de uso. */
// implements: cumple la misma interfaz que el repositorio real, así el caso de uso no nota la diferencia.
class InMemoryCardRepository implements CardRepository {

    // TreeMap: guarda pares de clave y valor, ordenados por clave.
    private final Map<Long, Card> cards = new TreeMap<>();
    private final Map<Long, CardContent> contents = new TreeMap<>();

    /** Busca una tarjeta con su progreso. */
    // @Override: cumple un método de la interfaz.
    // Optional: una caja que puede estar vacía.
    @Override
    public Optional<Card> findById(long id) {
        // ofNullable: la caja queda vacía si el valor es null.
        return Optional.ofNullable(cards.get(id));
    }

    /** Busca lo que está escrito en una tarjeta. */
    @Override
    public Optional<CardContent> findContent(long id) {
        return Optional.ofNullable(contents.get(id));
    }

    /** Trae las que tocaban ese día o antes. */
    @Override
    public List<Card> findDue(LocalDate today) {
        // stream: recorre la lista. filter crea otra, como filter en JavaScript.
        // "card -> ..." es una función que recibe un dato: en este caso, cada tarjeta de la lista.
        return cards.values().stream().filter(card -> card.isDue(today)).toList();
    }

    /** Trae las nuevas más frecuentes, hasta esa cantidad. */
    @Override
    public List<Card> findNew(int max) {
        // Comparator: dice cómo ordenar.
        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada tarjeta.
        return cards.values().stream()
                .filter(Card::isNew)
                .sorted(Comparator.comparing(Card::rank))
                .limit(max)
                .toList();
    }

    /** Cuenta las que se respondieron por primera vez ese día. */
    @Override
    public int countFirstSeenOn(LocalDate day) {
        return (int) cards.values().stream().filter(card -> day.equals(card.firstSeenOn())).count();
    }

    /** Devuelve la fecha del próximo repaso más cercano. */
    @Override
    public Optional<LocalDate> findNextReviewDate() {
        return cards.values().stream()
                .filter(card -> !card.isNew())
                .map(Card::nextReviewOn)
                .min(Comparator.naturalOrder());
    }

    /** Guarda el progreso de la tarjeta. */
    @Override
    public void save(Card card) {
        cards.put(card.id(), card);
    }

    /** Agrega cada contenido con una tarjeta nueva. El id es el puesto, para que los tests sean fáciles de leer. */
    @Override
    public void saveContents(List<CardContent> newContents) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        for (var content : newContents) {
            contents.put((long) content.rank(), content);
            cards.putIfAbsent((long) content.rank(), Card.createNew(content.rank(), content.rank()));
        }
    }

    /** Devuelve todos los contenidos guardados. */
    List<CardContent> findAllContents() {
        return List.copyOf(contents.values());
    }
}
