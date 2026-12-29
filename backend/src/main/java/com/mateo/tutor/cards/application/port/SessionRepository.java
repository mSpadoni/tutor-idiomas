package com.mateo.tutor.cards.application.port;

import com.mateo.tutor.cards.domain.ReviewSession;
import java.util.Optional;

/**
 * Lo que los casos de uso necesitan de donde estén guardadas las sesiones.
 *
 * <p>Los métodos {@code ForUpdate} reservan la sesión hasta que termine la transacción: si llegan dos pedidos a
 * la vez, el segundo espera y después ve lo que guardó el primero. Se usan siempre que se la va a cambiar.
 */
// interface: una lista de métodos sin código. La clase que la cumple está en adapter/out/persistence.
public interface SessionRepository {

    /** Busca la sesión del día más nuevo, solo para leerla. */
    // Optional: una caja que puede estar vacía. Acá, si todavía no hubo sesiones.
    Optional<ReviewSession> findLatest();

    /** Busca la sesión del día más nuevo y la reserva para cambiarla. */
    Optional<ReviewSession> findLatestForUpdate();

    /** Busca una sesión por su id y la reserva para cambiarla. */
    Optional<ReviewSession> findByIdForUpdate(long id);

    /** Guarda la sesión y la devuelve con su id, que lo pone la base si es nueva. */
    ReviewSession save(ReviewSession session);
}
