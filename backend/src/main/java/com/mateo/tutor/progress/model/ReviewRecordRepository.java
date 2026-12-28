package com.mateo.tutor.progress.model;

import java.time.ZoneOffset;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Guarda las filas del historial. Solo agrega: no tiene métodos para modificar ni borrar. */
// @Repository: Spring crea un objeto de esta clase y lo entrega a quien lo pida. Marca que habla con la base.
@Repository
public class ReviewRecordRepository {

    // JdbcClient: ejecuta SQL directo en la base.
    private final JdbcClient jdbcClient;

    /** Recibe de Spring el objeto que ejecuta el SQL. */
    ReviewRecordRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    /** Agrega la fila. Si ya hay una con el mismo reviewId, no hace nada. */
    public void addIfAbsent(ReviewRecord review) {
        // ON CONFLICT DO NOTHING: si la clave ya existe, la base saltea la fila en lugar de dar error.
        // Buscar antes de agregar no alcanza: dos avisos a la vez no se verían entre sí y el segundo fallaría.
        // """ abre y cierra un texto de varias líneas. Cada ":nombre" se reemplaza por el valor de su param.
        jdbcClient.sql("""
                        INSERT INTO review_record (
                            review_id, card_id, type, reviewed_at,
                            level_before, level_after,
                            interval_before, interval_after,
                            ease_before, ease_after)
                        VALUES (
                            :reviewId, :cardId, :type, :reviewedAt,
                            :levelBefore, :levelAfter,
                            :intervalBefore, :intervalAfter,
                            :easeBefore, :easeAfter)
                        ON CONFLICT (review_id) DO NOTHING
                        """)
                .param("reviewId", review.reviewId())
                .param("cardId", review.cardId())
                // name(): el nombre del valor como texto, porque la columna es TEXT.
                .param("type", review.type().name())
                // La conexión con PostgreSQL no acepta un Instant: hay que darle el mismo momento con su zona.
                .param("reviewedAt", review.reviewedAt().atOffset(ZoneOffset.UTC))
                .param("levelBefore", review.levelBefore())
                .param("levelAfter", review.levelAfter())
                .param("intervalBefore", review.intervalBefore())
                .param("intervalAfter", review.intervalAfter())
                .param("easeBefore", review.easeBefore())
                .param("easeAfter", review.easeAfter())
                .update();
    }
}
