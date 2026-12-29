package com.mateo.tutor.cards.adapter.out.persistence;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/** Las consultas sobre la configuración. */
// JpaRepository: Spring escribe esta clase solo. Ya trae findById, findAll, save y otros.
interface StudySettingsJpa extends JpaRepository<StudySettingsEntity, Integer> {

    /** Busca la configuración y la reserva: otro pedido que la quiera espera a que termine esta transacción. */
    // Optional: una caja que puede estar vacía.
    // @Lock con PESSIMISTIC_WRITE: reserva la fila en la base (SELECT ... FOR UPDATE).
    // @Query: la consulta que ejecuta el método, escrita con las clases en lugar de las tablas.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StudySettingsEntity s WHERE s.id = :id")
    Optional<StudySettingsEntity> findByIdForUpdate(int id);
}
