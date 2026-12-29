package com.mateo.tutor.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

/** Comprueba que el día del usuario cambie a las 6:00 de Buenos Aires. */
class StudyDayTest {

    private static final ZoneId BUENOS_AIRES = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final LocalDate MARCH_9 = LocalDate.of(2027, 3, 9);
    private static final LocalDate MARCH_10 = LocalDate.of(2027, 3, 10);

    /** A las 5:59 del 10 de marzo todavía es 9; a las 6:01 ya es 10. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void dayChangesBetween0559And0601() {
        assertThat(studyDayAt(MARCH_10.atTime(5, 59)).today()).isEqualTo(MARCH_9);
        assertThat(studyDayAt(MARCH_10.atTime(6, 1)).today()).isEqualTo(MARCH_10);
    }

    /** A las 6:00 en punto ya es el día nuevo. */
    @Test
    void newDayStartsExactlyAt0600() {
        assertThat(studyDayAt(MARCH_10.atTime(6, 0)).today()).isEqualTo(MARCH_10);
    }

    /** A las 23:50 y a las 0:10 es el mismo día de estudio. */
    @Test
    void midnightDoesNotChangeTheDay() {
        assertThat(studyDayAt(MARCH_9.atTime(23, 50)).today()).isEqualTo(MARCH_9);
        assertThat(studyDayAt(MARCH_10.atTime(0, 10)).today()).isEqualTo(MARCH_9);
    }

    /** Usa la hora de Buenos Aires aunque el reloj del servidor esté en UTC. */
    @Test
    void usesTheUserZoneWhenTheServerIsInUtc() {
        // Son las 8:59 en UTC: si se usara esa hora, el día ya habría cambiado.
        assertThat(studyDayAt(MARCH_10.atTime(5, 59)).today()).isEqualTo(MARCH_9);
    }

    /** Crea un StudyDay con la hora fija. Se escribe la del usuario; el reloj queda en UTC, como en un servidor. */
    private static StudyDay studyDayAt(LocalDateTime userTime) {
        // Clock.fixed: reloj detenido en un momento. Se puede usar porque StudyDay recibe el reloj por constructor.
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia. En JavaScript, var sí permite cambiarlo.
        var clock = Clock.fixed(userTime.atZone(BUENOS_AIRES).toInstant(), ZoneOffset.UTC);
        return new StudyDay(clock, BUENOS_AIRES);
    }
}
