package com.mateo.tutor;

import java.util.TimeZone;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

/**
 * Una PostgreSQL real y descartable para los tests. Se usa con {@code @Import(TestDatabaseConfig.class)}.
 *
 * <p>No usa {@code @ServiceConnection} porque conectaría la app con el dueño de la base, y los tests no
 * notarían un permiso que falta.
 */
// @TestConfiguration: configuración que existe solo en los tests y se suma a la de la app.
// proxyBeanMethods = false: Spring usa la clase tal cual. Alcanza porque ningún método @Bean llama a otro.
@TestConfiguration(proxyBeanMethods = false)
public class TestDatabaseConfig {

    private static final String OWNER_PASSWORD = "owner-only-for-tests";
    private static final String APP_PASSWORD = "app-only-for-tests";

    // Bloque static: se ejecuta una sola vez, cuando Java carga la clase.
    static {
        // Los tests no pasan por el main de TutorApplication, donde se fija la misma zona.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    /**
     * Prepara una PostgreSQL en Docker, con los mismos dos usuarios que la real. Se borra al terminar los
     * tests.
     */
    // @Bean: Spring guarda el objeto que devuelve el método y lo entrega a quien lo pida.
    @Bean
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:18")
                .withDatabaseName("tutor")
                .withUsername("tutor_owner")
                .withPassword(OWNER_PASSWORD)
                .withEnv("DB_APP_PASSWORD", APP_PASSWORD)
                .withCopyFileToContainer(
                        MountableFile.forHostPath("../infra/postgres/create-app-user.sql"),
                        "/docker-entrypoint-initdb.d/create-app-user.sql");
    }

    /**
     * Le dice a la app que use esa base en lugar de la de application.yml. Se hace al arrancar porque la
     * dirección cambia cada vez.
     */
    @Bean
    // DynamicPropertyRegistrar: agrega valores de configuración desde el código, mientras la app arranca.
    DynamicPropertyRegistrar databaseProperties(PostgreSQLContainer postgres) {
        // "properties -> { ... }" es una función que recibe un dato: Spring la llama y le pasa dónde anotar.
        return properties -> {
            // "postgres::getJdbcUrl" es una función corta: llama a ese método cuando se necesita el valor.
            properties.add("spring.datasource.url", postgres::getJdbcUrl);
            // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
            properties.add("spring.datasource.password", () -> APP_PASSWORD);
            properties.add("spring.flyway.password", () -> OWNER_PASSWORD);
            // Siempre las 10 de muestra: así el resultado no depende de si esta PC tiene content/cards.json.
            properties.add("tutor.cards.file", () -> "classpath:cards-sample.json");
        };
    }
}
