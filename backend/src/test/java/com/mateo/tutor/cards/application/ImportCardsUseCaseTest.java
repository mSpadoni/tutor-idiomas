package com.mateo.tutor.cards.application;

import static com.mateo.tutor.cards.ReviewType.AGAIN;
import static com.mateo.tutor.cards.ReviewType.GOOD;
import static com.mateo.tutor.cards.application.StudyScenario.DAY;
import static com.mateo.tutor.cards.application.StudyScenario.content;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mateo.tutor.cards.ReviewType;
import com.mateo.tutor.cards.domain.Card;
import com.mateo.tutor.cards.domain.CardContent;
import com.mateo.tutor.cards.domain.Level;
import com.mateo.tutor.cards.domain.QueuedCard;
import com.mateo.tutor.cards.domain.ReviewSession;
import com.mateo.tutor.cards.domain.SessionCounter;
import com.mateo.tutor.cards.errors.OutdatedSessionException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Cargar la lista: el mazo queda igual que ella, no se pierde progreso y una lista con errores no cambia nada. */
class ImportCardsUseCaseTest {

    private final StudyScenario study = new StudyScenario();
    // Los avisos publicados al responder, en orden.
    private final List<Object> published = new ArrayList<>();
    // "objeto::método" es una función corta: en este caso, anota cada aviso en la lista en lugar de publicarlo.
    private final AnswerCardUseCase answerCard = new AnswerCardUseCase(
            study.cards, study.sessions, study.viewBuilder, study.studyDay, study.clock, published::add);

    /** Carga dos tarjetas completas: tienen que quedar guardadas las dos. */
    // @Test: marca un método que JUnit ejecuta como test.
    @Test
    void completeCardsAreSaved() {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var contents = List.of(content(1, "lamp"), content(2, "spoon"));

        study.importCards.importCards(contents);

        assertThat(study.cards.findVisibleContents()).containsExactlyElementsOf(contents);
    }

    /** Corrige "hause" por "house": la mal escrita deja de salir y la nueva entra sin nada de su progreso (RF-41). */
    @Test
    void correctingAWordHidesTheOldOneAndAddsTheNewOne() {
        importWords("lamp", "hause");
        saveProgress("hause");

        importWords("lamp", "house");

        assertThat(study.cards.findDue(DAY)).isEmpty();
        assertThat(study.cards.findNextReviewDate()).isEmpty();
        // "Clase::método" es una función corta: en este caso, le pide ese dato a cada tarjeta.
        assertThat(study.cards.findNew(10)).extracting(Card::id).containsExactly(idOf("lamp"), idOf("house"));
        assertThat(study.getDeck.getDeck().counter()).isEqualTo(new SessionCounter(2, 0, 0));
    }

    /** Saca una palabra y la vuelve a poner: tiene los mismos datos que antes y está pendiente otra vez (RF-43). */
    @Test
    void returningWordKeepsItsProgress() {
        importWords("lamp", "hause");
        var progress = saveProgress("hause");

        importWords("lamp", "house");
        importWords("lamp", "hause");

        assertThat(study.cards.findDue(DAY)).containsExactly(progress);
        assertThat(study.cards.findVisibleContents()).extracting(CardContent::word).containsExactly("lamp", "hause");
    }

    /** Corrige solo la frase de una palabra ya vista: cambia la frase y el progreso queda igual (RF-41). */
    @Test
    void correctingASentenceKeepsTheProgress() {
        importWords("lamp");
        var progress = saveProgress("lamp");
        var corrected = new CardContent(1, "lamp", "/ipa/", "lámpara", "The lamp is on.", "Está prendida.", "Prueba");

        study.importCards.importCards(List.of(corrected));

        assertThat(study.cards.findVisibleContents()).containsExactly(corrected);
        assertThat(study.cards.findDue(DAY)).containsExactly(progress);
    }

    /** Se oculta la tarjeta a la vista: la sesión sigue con la próxima, y responder la oculta se rechaza (RF-42). */
    @Test
    void hiddenCardLeavesTheOpenSession() {
        importWords("lamp", "hause", "spoon");
        var opened = open();

        importWords("house", "hause", "spoon");

        var changed = open();
        assertThat(changed.session().queue().pending()).extracting(QueuedCard::cardId)
                .containsExactly(idOf("hause"), idOf("spoon"));
        // La versión sube: así, la pantalla que quedó abierta con la tarjeta vieja recibe un 409.
        assertThat(changed.session().version()).isEqualTo(opened.session().version() + 1);
        // "() -> ..." es una función, como en JavaScript: se pasa sin ejecutar y la llama quien la recibe.
        assertThatThrownBy(() -> answer(opened, GOOD)).isInstanceOf(OutdatedSessionException.class);
        assertThat(published).isEmpty();
    }

    /** Se oculta la única que faltaba: la sesión termina y no hay tarjeta para mostrar (RF-42). */
    @Test
    void hidingTheLastCardFinishesTheSession() {
        importWords("hause");
        open();

        importWords("house");

        assertThat(open().session().isFinished()).isTrue();
        assertThat(open().card()).isNull();
    }

    /** Se oculta una fallada que esperaba volver: sale de la sesión y sigue contando como repasada (RF-42). */
    @Test
    void hiddenFailedCardStillCountsAsReviewed() {
        importWords("hause", "lamp");
        answer(open(), AGAIN);

        importWords("house", "lamp");

        var queue = open().session().queue();
        assertThat(queue.counter()).isEqualTo(new SessionCounter(1, 0, 0));
        assertThat(queue.reviewedCount()).isEqualTo(1);
    }

    /** Se oculta una ya respondida: la sesión no cambia, y sigue gastando el límite de nuevas de hoy (RF-42). */
    @Test
    void hiddenAnsweredCardStillCountsForToday() {
        study.settings.saveNewCardsPerDay(2);
        importWords("hause", "lamp", "spoon");
        var answered = answer(open(), GOOD).session();

        importWords("house", "lamp", "spoon");

        assertThat(findSession()).isEqualTo(answered);
        assertThat(answered.queue().reviewedCount()).isEqualTo(1);
        // Con un límite de 3 y una ya usada, quedan 2 nuevas.
        study.changeNewLimit.changeNewLimit(3);
        assertThat(findSession().queue().counter()).isEqualTo(new SessionCounter(2, 0, 0));
    }

    /** Oculta una nueva sin responder y sube el límite: entra la nueva que sigue, y la oculta no vuelve (RF-42). */
    @Test
    void changingTheLimitDoesNotBringBackAHiddenCard() {
        study.settings.saveNewCardsPerDay(2);
        importWords("hause", "lamp", "spoon", "chair");
        open();

        importWords("house", "lamp", "spoon", "chair");
        study.changeNewLimit.changeNewLimit(4);

        assertThat(findSession().queue().pending()).extracting(QueuedCard::cardId)
                .containsExactlyInAnyOrder(idOf("house"), idOf("lamp"), idOf("spoon"), idOf("chair"));
    }

    /** Se oculta la tarjeta a la vista de una sesión de ayer sin terminar: sigue siendo la de ayer (RF-42). */
    @Test
    void hiddenCardLeavesYesterdaysOpenSession() {
        importWords("hause", "lamp", "spoon");
        var opened = open();
        study.moveClockTo(DAY.plusDays(1), 6, 10);

        importWords("house", "lamp", "spoon");

        // Se lee la sesión guardada, sin entrar al repaso: entrar cerraría la de ayer y empezaría la de hoy.
        var changed = findSession();
        assertThat(changed.id()).isEqualTo(opened.session().id());
        assertThat(changed.startedOn()).isEqualTo(DAY);
        assertThat(changed.queue().pending()).extracting(QueuedCard::cardId)
                .containsExactly(idOf("lamp"), idOf("spoon"));
        // La pantalla actualizada responde la próxima, y esa respuesta todavía entra en la sesión de ayer.
        var answered = answer(study.viewBuilder.build(changed), GOOD).session();
        assertThat(answered.startedOn()).isEqualTo(DAY);
        assertThat(answered.queue().pending()).extracting(QueuedCard::cardId).containsExactly(idOf("spoon"));
    }

    /** Si no sale ninguna tarjeta de la sesión, la versión no sube: la pantalla abierta sigue sirviendo. */
    @Test
    void sessionStaysTheSameIfNoneOfItsCardsIsHidden() {
        importWords("lamp", "spoon");
        var opened = open().session();

        importWords("lamp", "spoon", "house");

        assertThat(findSession()).isEqualTo(opened);
    }

    /** La muestra se carga solo con el mazo vacío. Si ya hay tarjetas, no cambia nada (RF-47). */
    @Test
    void sampleIsLoadedOnlyIntoAnEmptyDeck() {
        var sample = List.of(content(1, "lamp"));
        study.importCards.importSampleIfDeckIsEmpty(sample);
        assertThat(study.cards.findVisibleContents()).containsExactlyElementsOf(sample);

        study.importCards.importSampleIfDeckIsEmpty(List.of(content(1, "spoon")));
        assertThat(study.cards.findVisibleContents()).containsExactlyElementsOf(sample);
    }

    /** Pasa de la muestra a la lista propia: quedan solo las de la lista, y la repetida conserva su progreso. */
    @Test
    void ownListReplacesTheSample() {
        study.importCards.importSampleIfDeckIsEmpty(List.of(content(1, "lamp"), content(2, "spoon")));
        var progress = saveProgress("spoon");

        importWords("house", "spoon");

        assertThat(study.cards.findVisibleContents()).extracting(CardContent::word)
                .containsExactlyInAnyOrder("house", "spoon");
        assertThat(study.cards.findDue(DAY)).containsExactly(progress);
    }

    /** A la segunda le faltan dos campos: el error la nombra, dice cuáles son y no se aplica ningún cambio. */
    @Test
    void incompleteCardIsRejectedAndNamed() {
        var incomplete = new CardContent(2, "spoon", " ", "cuchara", null, "La cuchara está limpia.", "Prueba");

        assertRejected(List.of(content(1, "lamp"), incomplete), "La tarjeta 2 (\"spoon\"): falta ipa, exampleEn.");
    }

    /** Una tarjeta sin palabra se nombra por su lugar en el archivo, y el puesto tiene que ser 1 o más. */
    @Test
    void cardWithoutWordOrRankIsRejected() {
        var nameless = new CardContent(0, null, "/x/", "x", "x", "x", "Prueba");

        assertRejected(List.of(nameless), "La tarjeta 1 (sin palabra): falta rank, word.");
    }

    /** Dos tarjetas con la misma palabra o el mismo puesto se rechazan, y el error nombra a la repetida. */
    @Test
    void repeatedWordOrRankIsRejected() {
        assertRejected(List.of(content(1, "lamp"), content(2, "lamp")), "La tarjeta 2 (\"lamp\"): repite word.");
        assertRejected(List.of(content(1, "lamp"), content(1, "spoon")), "La tarjeta 2 (\"spoon\"): repite rank.");
    }

    /** Una lista vacía se rechaza: no esconde el mazo (RF-49). */
    @Test
    void emptyListIsRejected() {
        assertRejected(List.of(), "La lista está vacía");
    }

    /** Con un mazo y una sesión abierta, comprueba que la lista se rechace y que no cambie ninguno de los dos. */
    private void assertRejected(List<CardContent> contents, String expectedMessage) {
        importWords("original");
        var deckBefore = study.cards.findVisibleContents();
        var sessionBefore = open().session();

        assertThatThrownBy(() -> study.importCards.importCards(contents)).hasMessageContaining(expectedMessage);

        assertThat(study.cards.findVisibleContents()).isEqualTo(deckBefore);
        assertThat(findSession()).isEqualTo(sessionBefore);
    }

    /** Carga una lista con esas palabras. El puesto de cada una es su lugar. */
    // "String...": acepta cualquier cantidad de textos, como los parámetros rest de JavaScript.
    private void importWords(String... words) {
        var contents = new ArrayList<CardContent>();
        for (var word : words) {
            contents.add(content(contents.size() + 1, word));
        }
        study.importCards.importCards(contents);
    }

    /** Guarda y devuelve un progreso para esa palabra, pendiente hoy y con un fallo sin recuperar. */
    private Card saveProgress(String word) {
        // findById devuelve un Optional: una caja que puede estar vacía. orElseThrow: falla si lo está.
        int rank = study.cards.findById(idOf(word)).orElseThrow().rank();
        var card = new Card(idOf(word), rank, Level.SEEN_3, 8, 230, DAY, DAY.minusDays(20), true);
        study.cards.save(card);
        return card;
    }

    /** Busca el id de una palabra, esté oculta o no. */
    private long idOf(String word) {
        return study.cards.findId(word).orElseThrow();
    }

    /** Entra al repaso. */
    private SessionView open() {
        return study.openSession.openSession();
    }

    /** Responde la tarjeta que muestra esa pantalla. */
    private SessionView answer(SessionView view, ReviewType type) {
        // UUID: un identificador al azar, que en la práctica no se repite.
        return answerCard.answer(
                view.session().id(), UUID.randomUUID(), view.session().version(), view.card().id(), type);
    }

    /** Lee la última sesión guardada. */
    private ReviewSession findSession() {
        return study.sessions.findLatest().orElseThrow();
    }
}
