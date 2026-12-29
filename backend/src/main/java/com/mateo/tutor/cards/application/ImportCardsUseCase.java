package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.application.port.SessionRepository;
import com.mateo.tutor.cards.application.port.StudySettingsRepository;
import com.mateo.tutor.cards.domain.CardContent;
import com.mateo.tutor.cards.domain.ReviewSession;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Deja el mazo igual que la lista y saca de la sesión abierta las tarjetas que se ocultaron (RF-41 a RF-43). */
// @Service: Spring crea un objeto de esta clase y lo entrega a quien lo pida. Marca que tiene los pasos de una acción.
@Service
public class ImportCardsUseCase {

    private final CardRepository cards;
    private final SessionRepository sessions;
    private final StudySettingsRepository settings;

    /** Recibe de Spring los repositorios de las tarjetas, de las sesiones y de la configuración. */
    public ImportCardsUseCase(CardRepository cards, SessionRepository sessions, StudySettingsRepository settings) {
        this.cards = cards;
        this.sessions = sessions;
        this.settings = settings;
    }

    /** Aplica la lista entera. Si algo está mal, no cambia nada y dice qué corregir (RF-49). */
    // @Transactional: todo lo que el método guarda en la base se confirma junto, al terminar. Si falla, se deshace.
    @Transactional
    public void importCards(List<CardContent> contents) {
        rejectIfInvalid(contents);
        // No usa el límite: lo reserva. Así, quien abre una sesión en este momento espera y ya ve el mazo nuevo.
        settings.findNewCardsPerDayForUpdate();
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var hiddenIds = cards.replaceDeck(contents);
        removeFromLatestSession(hiddenIds);
    }

    /** Carga las tarjetas de muestra, solo si todavía no hay ninguna guardada (RF-47). */
    @Transactional
    public void importSampleIfDeckIsEmpty(List<CardContent> sample) {
        if (cards.isDeckEmpty()) {
            importCards(sample);
        }
    }

    /** Falla si la lista tiene errores, con un mensaje que los junta todos. */
    private void rejectIfInvalid(List<CardContent> contents) {
        var problems = CardListValidator.findProblems(contents);
        if (!problems.isEmpty()) {
            // IllegalArgumentException, y no una base de shared/errors: esto pasa al arrancar, no en un pedido.
            throw new IllegalArgumentException(
                    "No se cargó ninguna tarjeta. Corregí el archivo:\n" + String.join("\n", problems));
        }
    }

    /** Saca esas tarjetas de la última sesión. Las anteriores ya están cerradas. */
    // Set: conjunto sin repetidos, como Set en JavaScript.
    private void removeFromLatestSession(Set<Long> hiddenIds) {
        // findLatestForUpdate devuelve un Optional: una caja que puede estar vacía.
        // ifPresent: ejecuta la función solo si hay algo adentro.
        // "session -> ..." es una función que recibe un dato: en este caso, la última sesión.
        sessions.findLatestForUpdate().ifPresent(session -> removeFromSession(session, hiddenIds));
    }

    /** Guarda la sesión sin esas tarjetas, solo si tenía que mostrar alguna. */
    private void removeFromSession(ReviewSession session, Set<Long> hiddenIds) {
        var queue = session.queue().withoutCards(hiddenIds);
        // withQueue sube la versión y deja vieja a la pantalla abierta: si no cambió nada, no hay que molestarla.
        if (!queue.equals(session.queue())) {
            sessions.save(session.withQueue(queue));
        }
    }
}
