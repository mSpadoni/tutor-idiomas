package com.mateo.tutor.cards.adapter.out.persistence;

import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Las consultas sobre el progreso. */
// JpaRepository: Spring escribe esta clase solo. Ya trae findById, findAll, save y otros.
interface CardProgressJpa extends JpaRepository<CardProgressEntity, Long> {

    /** Cuenta las que se respondieron por primera vez ese día, también las ocultas. */
    // Sin @Query: Spring arma la consulta leyendo el nombre del método.
    int countByFirstSeenOn(LocalDate day);

    /** Devuelve la fecha más cercana en la que toca repasar algo, sin contar las ocultas. */
    // Optional: una caja que puede estar vacía. Acá, si todavía no se repasó ninguna.
    // @Query: la consulta que ejecuta el método, escrita con las clases en lugar de las tablas.
    // JOIN: une cada progreso con su tarjeta, que es la que sabe si está oculta.
    // """ abre y cierra un texto de varias líneas.
    @Query("""
            SELECT min(p.nextReviewOn) FROM CardProgressEntity p JOIN WordCardEntity w ON w.id = p.cardId
            WHERE w.hidden = false
            """)
    Optional<LocalDate> findNextReviewDate();
}
