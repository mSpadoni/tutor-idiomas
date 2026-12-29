package com.mateo.tutor.cards.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.mateo.tutor.TestDatabaseConfig;
import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.CardContent;
import com.mateo.tutor.cards.domain.Level;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;

/** Las tarjetas y su progreso se guardan y se leen bien en una PostgreSQL real. Usa las 10 de muestra. */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
// @Transactional en un test: al terminar cada uno, deshace lo que guardó en la base.
@Transactional
class JpaCardRepositoryTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 3, 10);

    // @Autowired: Spring completa cada campo con el objeto que ya creó.
    // EntityManager: el objeto de JPA que guarda los cambios. JdbcClient: ejecuta SQL directo en la base.
    @Autowired
    private CardRepository cards;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private JdbcClient jdbcClient;

    /** Una tarjeta sin progreso guardado se lee como nueva, y salen primero las más frecuentes. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void cardsWithoutProgressAreNew() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var newCards = cards.findNew(3);

        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada tarjeta.
        assertThat(newCards).extracting(Card::rank).containsExactly(1, 2, 3);
        // "card -> ..." es una función que recibe un dato: en este caso, cada tarjeta de la lista.
        assertThat(newCards).allSatisfy(card -> assertThat(card).isEqualTo(Card.createNew(card.id(), card.rank())));
        assertThat(cards.findNew(0)).isEmpty();
        assertThat(cards.findNextReviewDate()).isEmpty();
    }

    /** Guarda un progreso y lo lee: vuelven los mismos datos y la tarjeta deja de ser nueva. */
    @Test
    void savedProgressIsReadBack() {
        var card = progressOf(cards.findNew(1).getFirst(), TODAY.plusDays(20), TODAY);

        cards.save(card);
        writeAndForget();

        assertThat(cards.findById(card.id())).contains(card);
        assertThat(cards.findNew(10)).hasSize(9).doesNotContain(card);
        assertThat(cards.countFirstSeenOn(TODAY)).isEqualTo(1);
        assertThat(cards.countFirstSeenOn(TODAY.plusDays(1))).isZero();
        assertThat(cards.findNextReviewDate()).contains(TODAY.plusDays(20));
    }

    /** Trae las que tocan hoy o antes, y no las de mañana ni las nuevas. */
    @Test
    void findsOnlyDueCards() {
        var three = cards.findNew(3);
        var late = progressOf(three.get(0), TODAY.minusDays(9), TODAY.minusDays(12));
        var dueToday = progressOf(three.get(1), TODAY, TODAY.minusDays(3));
        var dueTomorrow = progressOf(three.get(2), TODAY.plusDays(1), TODAY);

        List.of(late, dueToday, dueTomorrow).forEach(cards::save);
        writeAndForget();

        assertThat(cards.findDue(TODAY)).containsExactlyInAnyOrder(late, dueToday);
    }

    /** Corrige la frase de una tarjeta ya repasada: cambia el contenido y el progreso queda igual (RF-2). */
    @Test
    void correctingContentKeepsTheProgress() {
        var card = progressOf(cards.findNew(1).getFirst(), TODAY.plusDays(8), TODAY);
        cards.save(card);
        // findContent devuelve un Optional: una caja que puede estar vacía. orElseThrow: falla si lo está.
        var original = cards.findContent(card.id()).orElseThrow();
        var corrected = new CardContent(original.rank(), original.word(), original.ipa(), original.meaning(),
                "A corrected example.", "Un ejemplo corregido.", original.source());

        cards.replaceDeck(List.of(corrected));
        writeAndForget();

        assertThat(cards.findContent(card.id())).contains(corrected);
        assertThat(cards.findById(card.id())).contains(card);
        assertThat(jdbcClient.sql("SELECT count(*) FROM word_card").query(Long.class).single()).isEqualTo(10);
    }

    /** Una oculta no sale en las pendientes ni en la próxima fecha, pero sigue contando como vista hoy (RF-42). */
    @Test
    void hiddenSeenCardIsLeftOutButStillCountsForToday() {
        var seen = progressOf(cards.findNew(1).getFirst(), TODAY, TODAY);
        cards.save(seen);

        // Set: conjunto sin repetidos, como Set en JavaScript.
        Set<Long> hidden = cards.replaceDeck(sampleWithout(seen.id()));
        writeAndForget();

        assertThat(hidden).containsExactly(seen.id());
        assertThat(cards.findDue(TODAY)).isEmpty();
        assertThat(cards.findNextReviewDate()).isEmpty();
        assertThat(cards.countFirstSeenOn(TODAY)).isEqualTo(1);
    }

    /** Una nueva que se oculta deja de salir entre las nuevas, y la que ocupa su puesto entra como nueva (RF-41). */
    @Test
    void newWordTakesThePlaceOfTheHiddenOne() {
        var old = cards.findNew(1).getFirst();
        var newList = new ArrayList<>(sampleWithout(old.id()));
        newList.add(new CardContent(old.rank(), "zzlamp", "/ipa/", "lámpara", "A lamp.", "Una lámpara.", "Prueba"));

        cards.replaceDeck(newList);
        writeAndForget();

        assertThat(cards.findNew(20)).hasSize(10).doesNotContain(old);
        assertThat(cards.findNew(1).getFirst().rank()).isEqualTo(old.rank());
    }

    /** Una oculta que vuelve a la lista tiene el progreso de antes. Solo se avisa que se ocultó la primera vez. */
    @Test
    void returningCardKeepsItsProgress() {
        var seen = progressOf(cards.findNew(1).getFirst(), TODAY, TODAY.minusDays(20));
        cards.save(seen);
        var fullList = sampleWithout(-1);
        var shortList = sampleWithout(seen.id());

        assertThat(cards.replaceDeck(shortList)).containsExactly(seen.id());
        writeAndForget();
        assertThat(cards.replaceDeck(shortList)).isEmpty();
        assertThat(cards.replaceDeck(fullList)).isEmpty();
        writeAndForget();

        assertThat(cards.findDue(TODAY)).containsExactly(seen);
    }

    /** Con las 10 de muestra cargadas, el mazo no está vacío. */
    @Test
    void deckWithCardsIsNotEmpty() {
        assertThat(cards.isDeckEmpty()).isFalse();
    }

    /** Un id que no existe devuelve vacío. */
    @Test
    void unknownCardIsEmpty() {
        assertThat(cards.findById(-1)).isEmpty();
        assertThat(cards.findContent(-1)).isEmpty();
    }

    /** Devuelve el contenido de las tarjetas de muestra, menos el de esa. */
    private List<CardContent> sampleWithout(long excludedId) {
        // ":id" se reemplaza por el valor que se pasa en param.
        // stream: recorre la lista. map crea otra con el resultado de la función, como map en JavaScript.
        return jdbcClient.sql("SELECT id FROM word_card WHERE id <> :id ORDER BY id").param("id", excludedId)
                .query(Long.class).list().stream()
                .map(id -> cards.findContent(id).orElseThrow())
                .toList();
    }

    /** Manda los cambios a la base y vacía la memoria de JPA, para que lo siguiente se lea de verdad de la base. */
    private void writeAndForget() {
        entityManager.flush();
        entityManager.clear();
    }

    /** Devuelve esa tarjeta ya vista, con valores distintos en cada campo para notar si se cruzan. */
    private static Card progressOf(Card card, LocalDate nextReviewOn, LocalDate firstSeenOn) {
        return new Card(card.id(), card.rank(), Level.SEEN_4, 20, 230, nextReviewOn, firstSeenOn, true);
    }
}
