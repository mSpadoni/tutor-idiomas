package com.mateo.tutor;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada: es lo que se ejecuta para encender el servidor. La anotación hace que Spring busque y arme
 * las clases de este paquete.
 */
// @SpringBootApplication: también arma la configuración básica (servidor web, base) según las dependencias.
@SpringBootApplication
public class TutorApplication {

    /** Fija la zona horaria en UTC y arranca Spring. */
    public static void main(String[] args) {
        // En Windows, Java usa el nombre "America/Buenos_Aires", que PostgreSQL 18 rechaza al conectarse.
        // La zona del usuario no sale de acá: está en tutor.time-zone.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        SpringApplication.run(TutorApplication.class, args);
    }
}
