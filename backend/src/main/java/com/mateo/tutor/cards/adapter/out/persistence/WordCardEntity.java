package com.mateo.tutor.cards.adapter.out.persistence;

import com.mateo.tutor.cards.domain.CardContent;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Una fila de word_card: lo que está escrito en una tarjeta. */
// @Entity: clase unida a una tabla, como un modelo de Mongoose. Cada campo es una columna: exampleEn es example_en.
// @Table: el nombre de la tabla.
@Entity
@Table(name = "word_card")
class WordCardEntity {

    // @Id: la clave de la fila. @GeneratedValue con IDENTITY: la pone la base al agregarla.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int rank;
    private String word;
    private String ipa;
    private String meaning;
    private String exampleEn;
    private String exampleEs;
    private String source;
    private boolean hidden;

    /** Constructor vacío: JPA lo necesita para crear el objeto antes de completar sus campos. */
    // protected: lo pueden llamar las clases que heredan de esta (y las de su mismo paquete).
    protected WordCardEntity() {
    }

    /** Crea una fila nueva con ese contenido. */
    WordCardEntity(CardContent content) {
        update(content);
    }

    /** Reemplaza el contenido. JPA nota los cambios y los guarda al terminar la transacción. */
    // final: una clase que herede de esta no lo puede cambiar. Hace falta porque lo llama el constructor.
    final void update(CardContent content) {
        rank = content.rank();
        word = content.word();
        ipa = content.ipa();
        meaning = content.meaning();
        exampleEn = content.exampleEn();
        exampleEs = content.exampleEs();
        source = content.source();
    }

    /** La oculta, porque su palabra ya no está en la lista. */
    void hide() {
        hidden = true;
    }

    /** La vuelve a mostrar, porque su palabra está en la lista. */
    void show() {
        hidden = false;
    }

    /** Dice si está oculta. */
    boolean isHidden() {
        return hidden;
    }

    /** Devuelve el contenido como lo usa la app, sin nada de JPA. */
    CardContent toContent() {
        return new CardContent(rank, word, ipa, meaning, exampleEn, exampleEs, source);
    }

    /** Devuelve el id de la tarjeta. */
    long id() {
        return id;
    }

    /** Devuelve el puesto de la palabra. */
    int rank() {
        return rank;
    }

    /** Devuelve la palabra. */
    String word() {
        return word;
    }
}
