package com.mateo.tutor.cards.adapter.out.persistence;

import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.CardContent;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;

/** Guarda las tarjetas en PostgreSQL. Traduce entre las clases de las reglas y las de las tablas. */
// implements: cumple la interfaz que piden los casos de uso.
// @Repository: Spring crea un objeto de esta clase y lo entrega a quien pida un CardRepository.
@Repository
class JpaCardRepository implements CardRepository {

    private final WordCardJpa words;
    private final CardProgressJpa progress;

    /** Recibe de Spring los accesos a las dos tablas. */
    JpaCardRepository(WordCardJpa words, CardProgressJpa progress) {
        this.words = words;
        this.progress = progress;
    }

    /** Busca una tarjeta con su progreso. */
    // Optional: una caja que puede estar vacía. map trabaja con lo que hay adentro, si hay algo.
    // @Override: cumple un método de la interfaz.
    @Override
    public Optional<Card> findById(long id) {
        // "Clase::método" es una función corta: en este caso, convierte la fila en la tarjeta que usan las reglas.
        return words.findRow(id).map(CardRow::toCard);
    }

    /** Busca lo que está escrito en una tarjeta. */
    @Override
    public Optional<CardContent> findContent(long id) {
        return words.findById(id).map(WordCardEntity::toContent);
    }

    /** Trae las que tocaban ese día o antes, sin las ocultas. */
    @Override
    public List<Card> findDue(LocalDate today) {
        // stream: recorre la lista. map crea otra, como map en JavaScript.
        return words.findDue(today).stream().map(CardRow::toCard).toList();
    }

    /** Trae las nuevas más frecuentes, hasta esa cantidad y sin las ocultas. */
    @Override
    public List<Card> findNew(int max) {
        // Sin lugar para nuevas, no hace falta consultar. Limit: la cantidad máxima de filas.
        return max <= 0 ? List.of() : words.findNew(Limit.of(max)).stream().map(CardRow::toCard).toList();
    }

    /** Cuenta las que se respondieron por primera vez ese día, también las ocultas. */
    @Override
    public int countFirstSeenOn(LocalDate day) {
        return progress.countByFirstSeenOn(day);
    }

    /** Devuelve la fecha del próximo repaso más cercano, sin contar las ocultas. */
    @Override
    public Optional<LocalDate> findNextReviewDate() {
        return progress.findNextReviewDate();
    }

    /** Guarda el progreso de la tarjeta. */
    @Override
    public void save(Card card) {
        // save: agrega la fila si no existe y, si existe, la actualiza.
        progress.save(new CardProgressEntity(card));
    }

    /** Dice si no hay ninguna tarjeta guardada, ni siquiera oculta. */
    @Override
    public boolean isDeckEmpty() {
        return words.count() == 0;
    }

    /** Agrega, corrige y vuelve a mostrar las de la lista, y oculta las demás. No toca el progreso. */
    // Set: conjunto sin repetidos, como Set en JavaScript.
    @Override
    public Set<Long> replaceDeck(List<CardContent> contents) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var saved = words.findAll();
        addOrCorrect(contents, saved);
        return hideMissing(contents, saved);
    }

    /** Agrega las palabras que no están guardadas. A las que ya están, las corrige y las vuelve a mostrar. */
    private void addOrCorrect(List<CardContent> contents, List<WordCardEntity> saved) {
        // toMap: arma un mapa con la palabra como clave, para no hacer una consulta por tarjeta.
        // Function.identity(): devuelve lo mismo que recibe. Acá, el valor del mapa es la fila entera.
        var savedByWord = saved.stream().collect(Collectors.toMap(WordCardEntity::word, Function.identity()));
        for (var content : contents) {
            var card = savedByWord.get(content.word());
            if (card == null) {
                words.save(new WordCardEntity(content));
            } else {
                // No hace falta llamar a save: JPA nota el cambio y lo guarda al terminar la transacción.
                card.update(content);
                card.show();
            }
        }
    }

    /** Oculta las guardadas que no están en la lista. Devuelve los ids, sin las que ya estaban ocultas. */
    private Set<Long> hideMissing(List<CardContent> contents, List<WordCardEntity> saved) {
        // toSet: junta los datos en un conjunto.
        var listedWords = contents.stream().map(CardContent::word).collect(Collectors.toSet());
        // filter: crea otra lista con las que cumplen la condición, como filter en JavaScript.
        // "card -> ..." es una función que recibe un dato: en este caso, cada tarjeta guardada.
        var newlyHidden = saved.stream()
                .filter(card -> !card.isHidden() && !listedWords.contains(card.word()))
                .toList();
        newlyHidden.forEach(WordCardEntity::hide);
        return newlyHidden.stream().map(WordCardEntity::id).collect(Collectors.toSet());
    }
}
