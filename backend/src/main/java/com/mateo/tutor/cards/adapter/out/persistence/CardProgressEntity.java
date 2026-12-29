package com.mateo.tutor.cards.adapter.out.persistence;

import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.Level;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Una fila de card_progress: el avance del usuario con una tarjeta que ya respondió. */
// @Entity: clase unida a una tabla, como un modelo de Mongoose. @Table: el nombre de la tabla.
@Entity
@Table(name = "card_progress")
class CardProgressEntity {

    // @Id: la clave de la fila. No se genera: es el id de la tarjeta.
    @Id
    private Long cardId;
    private int level;
    private int intervalDays;
    private int ease;
    private LocalDate nextReviewOn;
    private LocalDate firstSeenOn;
    private boolean hasUnrecoveredFailure;

    /** Constructor vacío: JPA lo necesita para crear el objeto antes de completar sus campos. */
    // protected: lo pueden llamar las clases que heredan de esta (y las de su mismo paquete).
    protected CardProgressEntity() {
    }

    /** Copia el progreso de una tarjeta ya respondida. */
    CardProgressEntity(Card card) {
        cardId = card.id();
        level = card.level().number();
        intervalDays = card.intervalDays();
        ease = card.ease();
        nextReviewOn = card.nextReviewOn();
        firstSeenOn = card.firstSeenOn();
        hasUnrecoveredFailure = card.hasUnrecoveredFailure();
    }

    /** Devuelve la tarjeta como la usan las reglas, sin nada de JPA. El puesto está en la otra tabla. */
    Card toCard(int rank) {
        return new Card(cardId, rank, Level.fromNumber(level), intervalDays, ease,
                nextReviewOn, firstSeenOn, hasUnrecoveredFailure);
    }
}
