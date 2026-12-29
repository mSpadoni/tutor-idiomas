package com.mateo.tutor.cards.adapter.out.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/** Las consultas sobre las sesiones. */
// JpaRepository: Spring escribe esta clase solo. Ya trae findById, findAll, save y otros.
interface ReviewSessionJpa extends JpaRepository<ReviewSessionEntity, Long> {

    /** Busca la del día más nuevo, solo para leerla. */
    // Optional: una caja que puede estar vacía. Acá, si todavía no hubo sesiones.
    // Sin @Query: Spring arma la consulta leyendo el nombre. FirstBy...Desc: la primera, de mayor a menor.
    Optional<ReviewSessionEntity> findFirstByOrderByStartedOnDesc();

    /** Busca la del día más nuevo y la reserva. */
    // @Lock con PESSIMISTIC_WRITE: reserva la fila (SELECT ... FOR UPDATE). Otro pedido que la quiera cambiar espera
    // a que termine esta transacción.
    // @Query: la consulta que ejecuta el método, escrita con las clases en lugar de las tablas.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ReviewSessionEntity s ORDER BY s.startedOn DESC LIMIT 1")
    Optional<ReviewSessionEntity> findLatestForUpdate();

    /** Busca una por su id y la reserva. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM ReviewSessionEntity s WHERE s.id = :id")
    Optional<ReviewSessionEntity> findByIdForUpdate(long id);
}
