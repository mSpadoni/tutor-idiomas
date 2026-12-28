package com.mateo.tutor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/** La app completa arranca, aplica las migraciones y queda conectada con el usuario limitado. */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
class DatabaseSetupTest {

    // @Autowired: Spring completa este campo con el objeto que ya creó.
    // JdbcClient: ejecuta SQL directo en la base.
    @Autowired
    private JdbcClient jdbcClient;

    /** Le pregunta a la base con qué usuario está conectada la app: tiene que ser el limitado (tutor_app). */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void appConnectsWithItsOwnUserAndNotWithTheOwner() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia. En JavaScript, var sí permite cambiarlo.
        var user = jdbcClient.sql("SELECT current_user").query(String.class).single();

        assertThat(user).isEqualTo("tutor_app");
    }

    /**
     * Cuenta las filas de la tabla de avisos. Si no da error, la tabla existe y la app tiene permiso para
     * leerla.
     */
    @Test
    void appCanReadTheTableCreatedByTheMigration() {
        var publications = jdbcClient.sql("SELECT count(*) FROM event_publication").query(Long.class).single();

        assertThat(publications).isNotNegative();
    }

    /** Intenta crear una tabla con el usuario de la app: la base tiene que rechazarlo. */
    @Test
    void appCannotCreateTables() {
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatThrownBy(() -> jdbcClient.sql("CREATE TABLE not_allowed (id INT)").update())
                .rootCause().hasMessageContaining("permission denied");
    }

    /** Intenta borrar una tabla con el usuario de la app: la base tiene que rechazarlo. */
    @Test
    void appCannotDropTables() {
        assertThatThrownBy(() -> jdbcClient.sql("DROP TABLE event_publication").update())
                .rootCause().hasMessageContaining("must be owner");
    }
}
