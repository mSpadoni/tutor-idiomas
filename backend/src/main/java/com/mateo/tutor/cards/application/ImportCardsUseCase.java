package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.CardRepository;
import com.mateo.tutor.cards.domain.CardContent;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carga las tarjetas en la app, si la lista está completa (RF-1 y RF-2). */
// @Service: Spring crea un objeto de esta clase y lo entrega a quien lo pida. Marca que tiene los pasos de una acción.
@Service
public class ImportCardsUseCase {

    private final CardRepository cards;

    /** Recibe de Spring el repositorio de tarjetas. */
    public ImportCardsUseCase(CardRepository cards) {
        this.cards = cards;
    }

    /** Revisa la lista entera y la guarda. Si algo está mal, no guarda ninguna y dice qué corregir. */
    // @Transactional: todo lo que el método guarda en la base se confirma junto, al terminar. Si falla, se deshace.
    @Transactional
    public void importCards(List<CardContent> contents) {
        // var: Java deduce el tipo por el valor, y ese tipo ya no cambia.
        var problems = CardListValidator.findProblems(contents);
        if (!problems.isEmpty()) {
            // IllegalArgumentException, y no una base de shared/errors: esto pasa al arrancar, no en un pedido.
            throw new IllegalArgumentException(
                    "No se cargó ninguna tarjeta. Corregí el archivo:\n" + String.join("\n", problems));
        }
        cards.saveContents(contents);
    }
}
