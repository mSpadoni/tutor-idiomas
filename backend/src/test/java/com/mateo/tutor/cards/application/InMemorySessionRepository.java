package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.SessionRepository;
import com.mateo.tutor.cards.domain.ReviewSession;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Guarda las sesiones en memoria. Reemplaza a la base en los tests de los casos de uso. */
// implements: cumple la misma interfaz que el repositorio real, así el caso de uso no nota la diferencia.
class InMemorySessionRepository implements SessionRepository {

    // TreeMap: guarda pares de clave y valor, ordenados por clave.
    private final Map<Long, ReviewSession> sessions = new TreeMap<>();

    /** Devuelve la del día más nuevo. */
    // @Override: cumple un método de la interfaz.
    // Optional: una caja que puede estar vacía.
    @Override
    public Optional<ReviewSession> findLatest() {
        // stream: recorre la lista. max: se queda con la mayor. Comparator: dice cómo compararlas.
        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada sesión.
        return sessions.values().stream().max(Comparator.comparing(ReviewSession::startedOn));
    }

    /** Igual que findLatest: en memoria hay un solo hilo y no hace falta reservar nada. */
    @Override
    public Optional<ReviewSession> findLatestForUpdate() {
        return findLatest();
    }

    /** Devuelve la que tiene ese id. */
    @Override
    public Optional<ReviewSession> findByIdForUpdate(long id) {
        // ofNullable: la caja queda vacía si el valor es null.
        return Optional.ofNullable(sessions.get(id));
    }

    /** Guarda la sesión. Si es nueva, le pone el id siguiente. */
    @Override
    public ReviewSession save(ReviewSession session) {
        long id = session.id() == null ? sessions.size() + 1 : session.id();
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var saved = new ReviewSession(
                id, session.startedOn(), session.version(), session.lastAnswerId(), session.queue());
        sessions.put(id, saved);
        return saved;
    }

    /** Cuenta las sesiones guardadas. */
    int count() {
        return sessions.size();
    }
}
