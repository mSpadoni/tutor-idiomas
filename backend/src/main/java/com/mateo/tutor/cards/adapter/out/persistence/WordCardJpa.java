package com.mateo.tutor.cards.adapter.out.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Las consultas sobre las tarjetas, unidas a su progreso. */
// JpaRepository: Spring escribe esta clase solo. Ya trae findById, findAll, save y otros.
// @Query: la consulta que ejecuta el método. Es JPQL: parecido a SQL, pero con las clases y sus campos en lugar de
// las tablas y sus columnas. Cada ":nombre" se reemplaza por el parámetro que se llama igual.
// LEFT JOIN: trae la tarjeta aunque no tenga progreso; en ese caso, p es null.
interface WordCardJpa extends JpaRepository<WordCardEntity, Long> {

    /** Busca una tarjeta con su progreso. */
    // Optional: una caja que puede estar vacía. Acá, si la tarjeta no existe.
    // """ abre y cierra un texto de varias líneas.
    @Query("""
            SELECT w, p FROM WordCardEntity w LEFT JOIN CardProgressEntity p ON p.cardId = w.id
            WHERE w.id = :id
            """)
    Optional<CardRow> findRow(long id);

    /** Trae las que tocaban ese día o antes, sin las ocultas. */
    @Query("""
            SELECT w, p FROM WordCardEntity w JOIN CardProgressEntity p ON p.cardId = w.id
            WHERE p.nextReviewOn <= :today AND w.hidden = false
            """)
    List<CardRow> findDue(LocalDate today);

    /** Trae las que no tienen progreso, sin las ocultas, de la más frecuente a la menos. */
    // Limit: la cantidad máxima de filas.
    @Query("""
            SELECT w, p FROM WordCardEntity w LEFT JOIN CardProgressEntity p ON p.cardId = w.id
            WHERE p.cardId IS NULL AND w.hidden = false
            ORDER BY w.rank, w.id
            """)
    List<CardRow> findNew(Limit max);
}
