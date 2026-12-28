package com.mateo.tutor.progress.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mateo.tutor.TestDatabaseConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/** El historial no se puede cambiar: la base se lo impide al usuario con el que se conecta la app. */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
class ReviewRecordPermissionsTest {

    // @Autowired: Spring completa este campo con el objeto que ya creó.
    // JdbcClient: ejecuta SQL directo en la base.
    @Autowired
    private JdbcClient jdbcClient;

    /** Intenta modificar filas del historial: la base tiene que rechazarlo. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void appCannotModifyRecords() {
        assertRejected("UPDATE review_record SET level_after = 1");
    }

    /** Intenta borrar filas del historial: la base tiene que rechazarlo. */
    @Test
    void appCannotDeleteRecords() {
        assertRejected("DELETE FROM review_record");
    }

    /** Intenta vaciar la tabla entera, que en PostgreSQL es un permiso aparte: la base tiene que rechazarlo. */
    @Test
    void appCannotEmptyTheTable() {
        assertRejected("TRUNCATE review_record");
    }

    /** Ejecuta la orden y comprueba que la base la rechace por falta de permiso. */
    private void assertRejected(String sql) {
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        // El permiso se revisa antes de buscar filas: el error aparece aunque la tabla esté vacía.
        assertThatThrownBy(() -> jdbcClient.sql(sql).update())
                .rootCause().hasMessageContaining("permission denied for table review_record");
    }
}
