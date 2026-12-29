package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.CardContent;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Guarda las tarjetas en memoria. Reemplaza a la base en los tests de los casos de uso. */
// implements: cumple la misma interfaz que el repositorio real, así el caso de uso no nota la diferencia.
class InMemoryCardRepository implements CardRepository {

    // TreeMap: guarda pares de clave y valor, ordenados por clave.
    private final TreeMap<Long, Card> cards = new TreeMap<>();
    private final Map<Long, CardContent> contents = new TreeMap<>();
    // Set: conjunto sin repetidos, como Set en JavaScript. HashSet es el que se usa siempre que no importe el orden.
    private final Set<Long> hiddenIds = new HashSet<>();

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
        // visibleCards devuelve un Stream: una lista que se recorre una sola vez, con funciones como filter y map.
        // filter: crea otra lista con las que cumplen la condición, como filter en JavaScript.
        // "card -> ..." es una función que recibe un dato: en este caso, cada tarjeta de la lista.
        return visibleCards().filter(card -> card.isDue(today)).toList();
    }

    /** Trae las nuevas más frecuentes, hasta esa cantidad. */
    @Override
    public List<Card> findNew(int max) {
        // Comparator: dice cómo ordenar.
        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada tarjeta.
        return visibleCards()
                .filter(Card::isNew)
                .sorted(Comparator.comparing(Card::rank))
                .limit(max)
                .toList();
    }

    /** Cuenta las que se respondieron por primera vez ese día, también las ocultas. */
    @Override
    public int countFirstSeenOn(LocalDate day) {
        // stream: convierte los datos en un Stream, para poder recorrerlos.
        return (int) cards.values().stream().filter(card -> day.equals(card.firstSeenOn())).count();
    }

    /** Devuelve la fecha del próximo repaso más cercano. */
    @Override
    public Optional<LocalDate> findNextReviewDate() {
        // map: crea otra lista con el resultado de la función, como map en JavaScript. min: devuelve el menor.
        return visibleCards()
                .filter(card -> !card.isNew())
                .map(Card::nextReviewOn)
                .min(Comparator.naturalOrder());
    }

    /** Guarda el progreso de la tarjeta. */
    @Override
    public void save(Card card) {
        cards.put(card.id(), card);
    }

    /** Dice si no hay ninguna tarjeta guardada, ni siquiera oculta. */
    @Override
    public boolean isDeckEmpty() {
        return cards.isEmpty();
    }

    /** Agrega y corrige las de la lista, y oculta las demás. Devuelve los ids de las que ocultó ahora. */
    @Override
    public Set<Long> replaceDeck(List<CardContent> newContents) {
        // "this::método" es una función corta: llama a ese método de este mismo objeto.
        newContents.forEach(this::addOrCorrect);
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        // collect(toSet()): junta los datos en un conjunto.
        var listedWords = newContents.stream().map(CardContent::word).collect(Collectors.toSet());
        var newlyHidden = contents.keySet().stream()
                .filter(id -> !hiddenIds.contains(id))
                .filter(id -> !listedWords.contains(contents.get(id).word()))
                .collect(Collectors.toSet());
        hiddenIds.addAll(newlyHidden);
        return newlyHidden;
    }

    /** Agrega una tarjeta nueva o, si la palabra ya está, la corrige y la vuelve a mostrar con su progreso. */
    void addOrCorrect(CardContent content) {
        // orElseGet: si la caja está vacía, usa lo que devuelve la función.
        // "() -> ..." es una función sin datos de entrada: se ejecuta solo si hace falta.
        long id = findId(content.word()).orElseGet(() -> createId(content.rank()));
        contents.put(id, content);
        hiddenIds.remove(id);
        // getOrDefault: si no hay nada con esa clave, devuelve el segundo valor.
        var saved = cards.getOrDefault(id, Card.createNew(id, content.rank()));
        // El puesto puede haber cambiado; lo demás queda igual.
        cards.put(id, new Card(id, content.rank(), saved.level(), saved.intervalDays(), saved.ease(),
                saved.nextReviewOn(), saved.firstSeenOn(), saved.hasUnrecoveredFailure()));
    }

    /** Busca el id de una palabra. La palabra identifica a la tarjeta, no su puesto. */
    Optional<Long> findId(String word) {
        return contents.keySet().stream().filter(id -> contents.get(id).word().equals(word)).findFirst();
    }

    /** Devuelve los contenidos de las tarjetas que no están ocultas. */
    List<CardContent> findVisibleContents() {
        return visibleCards().map(card -> contents.get(card.id())).toList();
    }

    /** Elige el id de una tarjeta nueva: su puesto, para que los tests sean fáciles de leer, si está libre. */
    private long createId(int rank) {
        // El puesto puede ser el de una tarjeta oculta: en ese caso usa el número que sigue al más alto.
        return cards.containsKey((long) rank) ? cards.lastKey() + 1 : rank;
    }

    /** Recorre las tarjetas que no están ocultas. */
    private Stream<Card> visibleCards() {
        return cards.values().stream().filter(card -> !hiddenIds.contains(card.id()));
    }
}
