package com.mateo.tutor.cards.adapter.out.persistence;

import static com.mateo.tutor.cards.ReviewType.AGAIN;
import static com.mateo.tutor.cards.ReviewType.GOOD;
import static org.assertj.core.api.Assertions.assertThat;

import com.mateo.tutor.TestDatabaseConfig;
import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.application.port.SessionRepository;
import com.mateo.tutor.cards.application.port.StudySettingsRepository;
import com.mateo.tutor.cards.domain.ReviewSession;
import com.mateo.tutor.cards.domain.SessionQueue;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

/** La sesión y el límite de nuevas se guardan y se leen bien en una PostgreSQL real. */
// @SpringBootTest: arranca la app completa para el test, sin abrir un puerto real.
@SpringBootTest
// @Import: suma otra configuración; esta prende una PostgreSQL en Docker solo para los tests.
@Import(TestDatabaseConfig.class)
// @Transactional en un test: al terminar cada uno, deshace lo que guardó en la base.
@Transactional
class JpaSessionRepositoryTest {

    // Muy adelante en el tiempo: ninguna sesión de otro test es más nueva.
    private static final LocalDate DAY = LocalDate.of(2099, 3, 10);

    // @Autowired: Spring completa cada campo con el objeto que ya creó.
    // EntityManager: el objeto de JPA que guarda los cambios.
    @Autowired
    private SessionRepository sessions;
    @Autowired
    private CardRepository cards;
    @Autowired
    private StudySettingsRepository settings;
    @Autowired
    private EntityManager entityManager;

    /** Guarda una sesión y la lee: vuelve igual, con el mismo orden de tarjetas y con el id que le puso la base. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void savedSessionIsReadBackInOrder() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var saved = sessions.save(newSession(DAY));
        writeAndForget();

        assertThat(saved.id()).isNotNull();
        assertThat(sessions.findByIdForUpdate(saved.id())).contains(saved);
        assertThat(sessions.findLatest()).contains(saved);
        assertThat(sessions.findByIdForUpdate(-1)).isEmpty();
    }

    /** Responde mal, bien y mal, y guarda cada vez: el orden, las falladas y las terminadas tienen que coincidir. */
    @Test
    void changesInTheQueueAreSaved() {
        var session = sessions.save(newSession(DAY));

        for (var type : List.of(AGAIN, GOOD, AGAIN, GOOD)) {
            writeAndForget();
            session = sessions.save(session.answer(type, UUID.randomUUID()));
        }
        writeAndForget();

        assertThat(session.queue().completed()).hasSize(2);
        assertThat(sessions.findLatest()).contains(session);
    }

    /** Con dos sesiones guardadas, la última es la del día más nuevo, aunque la otra se haya guardado después. */
    @Test
    void latestSessionIsTheOneFromTheNewestDay() {
        var newest = sessions.save(newSession(DAY));
        sessions.save(newSession(DAY.minusDays(1)));
        writeAndForget();

        assertThat(sessions.findLatestForUpdate()).contains(newest);
    }

    /** El límite empieza en 20 y, si se cambia, se lee el valor nuevo (RF-7). */
    @Test
    void newCardsLimitStartsAt20AndCanChange() {
        assertThat(settings.findNewCardsPerDay()).isEqualTo(20);

        settings.saveNewCardsPerDay(35);
        writeAndForget();

        assertThat(settings.findNewCardsPerDay()).isEqualTo(35);
        assertThat(settings.findNewCardsPerDayForUpdate()).isEqualTo(35);
    }

    /** Manda los cambios a la base y vacía la memoria de JPA, para que lo siguiente se lea de verdad de la base. */
    private void writeAndForget() {
        entityManager.flush();
        entityManager.clear();
    }

    /** Crea una sesión de ese día con las 10 tarjetas de muestra como nuevas. */
    private ReviewSession newSession(LocalDate day) {
        return ReviewSession.start(day, SessionQueue.create(List.of(), cards.findNew(10)));
    }
}
