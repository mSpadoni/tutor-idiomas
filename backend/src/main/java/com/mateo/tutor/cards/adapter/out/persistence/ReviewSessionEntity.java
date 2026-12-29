package com.mateo.tutor.cards.adapter.out.persistence;

import com.mateo.tutor.cards.domain.QueuedCard;
import com.mateo.tutor.cards.domain.ReviewSession;
import com.mateo.tutor.cards.domain.SessionQueue;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Una fila de review_session, con sus tarjetas, que están en session_card. */
// @Entity: clase unida a una tabla, como un modelo de Mongoose. @Table: el nombre de la tabla.
@Entity
@Table(name = "review_session")
class ReviewSessionEntity {

    // @Id: la clave de la fila. @GeneratedValue con IDENTITY: la pone la base al agregarla.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private LocalDate startedOn;
    private boolean finished;
    private int version;
    private UUID lastAnswerId;

    // @ElementCollection: una lista guardada en otra tabla, que se lee y se guarda junto con esta entidad.
    // @CollectionTable: cuál es esa tabla. @JoinColumn: qué columna apunta a la sesión.
    // @OrderColumn: la columna con el lugar de cada fila. Al guardar, JPA cambia solo las filas que se movieron.
    @ElementCollection
    @CollectionTable(name = "session_card", joinColumns = @JoinColumn(name = "session_id"))
    @OrderColumn(name = "position")
    private List<SessionCardRow> cards = new ArrayList<>();

    /** Constructor vacío: JPA lo necesita para crear el objeto antes de completar sus campos. */
    // protected: lo pueden llamar las clases que heredan de esta (y las de su mismo paquete).
    protected ReviewSessionEntity() {
    }

    /** Copia los datos de la sesión, menos el id, que lo maneja la base. */
    void update(ReviewSession session) {
        startedOn = session.startedOn();
        finished = session.isFinished();
        version = session.version();
        lastAnswerId = session.lastAnswerId();
        cards.clear();
        // Las terminadas van primero: así, acertar cambia una sola fila en lugar de correr todas las demás.
        // "card -> ..." es una función que recibe un dato: en este caso, cada tarjeta de la lista.
        session.queue().completed().forEach(card -> cards.add(SessionCardRow.of(card, true)));
        session.queue().pending().forEach(card -> cards.add(SessionCardRow.of(card, false)));
    }

    /** Devuelve la sesión como la usan las reglas, sin nada de JPA. */
    ReviewSession toSession() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var queue = new SessionQueue(findCards(false), findCards(true));
        return new ReviewSession(id, startedOn, version, lastAnswerId, queue);
    }

    /** Devuelve las terminadas o las que faltan, en orden. */
    private List<QueuedCard> findCards(boolean completed) {
        // stream: recorre la lista. filter y map crean otra, como filter y map en JavaScript.
        // "Clase::método" es una función corta: en este caso, convierte cada fila.
        return cards.stream()
                .filter(card -> card.completed() == completed)
                .map(SessionCardRow::toQueuedCard)
                .toList();
    }
}
