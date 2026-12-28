package com.mateo.tutor.shared;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configura el reloj de la app. Se pide por constructor, así un test puede reemplazarlo por uno con la hora
 * fija.
 */
// @Configuration: clase que le dice a Spring cómo crear objetos.
// proxyBeanMethods = false: Spring usa la clase tal cual. Alcanza porque ningún método @Bean llama a otro.
@Configuration(proxyBeanMethods = false)
class ClockConfig {

    /** Crea el reloj que Spring le entrega a cada clase que lo pide. Da la hora en UTC. */
    // @Bean: Spring guarda el objeto que devuelve el método y lo entrega a quien lo pida.
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
