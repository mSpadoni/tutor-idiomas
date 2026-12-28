package com.mateo.tutor.shared;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Dice qué día es para el usuario. El día empieza a las 6:00, no a medianoche. */
// @Component: Spring crea un solo objeto de esta clase y lo entrega a las que lo piden en su constructor.
@Component
public class StudyDay {

    private static final int DAY_START_HOUR = 6;

    private final Clock clock;
    private final ZoneId userZone;

    /** Spring entrega el reloj y la zona horaria, que está escrita en application.yml. */
    // @Value: trae un valor de la configuración; en este caso, tutor.time-zone.
    public StudyDay(Clock clock, @Value("${tutor.time-zone}") ZoneId userZone) {
        this.clock = clock;
        this.userZone = userZone;
    }

    /** Devuelve la fecha de hoy para el usuario. Por ejemplo, a las 5:59 del 10 de marzo todavía es 9 de marzo. */
    public LocalDate today() {
        // Restar 6 horas hace que la fecha cambie a las 6:00 y no a medianoche: las 5:59 pasan a ser las 23:59 del
        // día anterior, y las 6:00 pasan a ser las 0:00 del mismo día.
        return LocalDateTime.now(clock.withZone(userZone)).minusHours(DAY_START_HOUR).toLocalDate();
    }
}
