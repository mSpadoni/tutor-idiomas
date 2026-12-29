package com.mateo.tutor.cards.adapter.out.persistence;

import com.mateo.tutor.cards.application.port.SessionRepository;
import com.mateo.tutor.cards.domain.ReviewSession;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Guarda las sesiones en PostgreSQL. Traduce entre la clase de las reglas y la de las tablas. */
// implements: cumple la interfaz que piden los casos de uso.
// @Repository: Spring crea un objeto de esta clase y lo entrega a quien pida un SessionRepository.
@Repository
class JpaSessionRepository implements SessionRepository {

    private final ReviewSessionJpa sessions;

    /** Recibe de Spring el acceso a la tabla. */
    JpaSessionRepository(ReviewSessionJpa sessions) {
        this.sessions = sessions;
    }

    /** Busca la del día más nuevo, solo para leerla. */
    // Optional: una caja que puede estar vacía. map trabaja con lo que hay adentro, si hay algo.
    // @Override: cumple un método de la interfaz.
    @Override
    public Optional<ReviewSession> findLatest() {
        // "Clase::método" es una función corta: en este caso, convierte la fila en la sesión que usan las reglas.
        return sessions.findFirstByOrderByStartedOnDesc().map(ReviewSessionEntity::toSession);
    }

    /** Busca la del día más nuevo y la reserva. */
    @Override
    public Optional<ReviewSession> findLatestForUpdate() {
        return sessions.findLatestForUpdate().map(ReviewSessionEntity::toSession);
    }

    /** Busca una por su id y la reserva. */
    @Override
    public Optional<ReviewSession> findByIdForUpdate(long id) {
        return sessions.findByIdForUpdate(id).map(ReviewSessionEntity::toSession);
    }

    /** Agrega la sesión o guarda sus cambios. */
    @Override
    public ReviewSession save(ReviewSession session) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        // Una sesión que ya existe se busca antes de cambiarla, para que JPA sepa qué filas cambiaron.
        // orElseThrow: falla si la caja está vacía.
        var entity = session.id() == null
                ? new ReviewSessionEntity()
                : sessions.findById(session.id()).orElseThrow();
        entity.update(session);
        return sessions.save(entity).toSession();
    }
}
