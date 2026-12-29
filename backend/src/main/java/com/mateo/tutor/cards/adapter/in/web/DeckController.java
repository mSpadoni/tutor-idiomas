package com.mateo.tutor.cards.adapter.in.web;

import com.mateo.tutor.cards.application.GetDeckUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Recibe los pedidos de la pantalla inicial. */
// @RestController: clase que recibe pedidos HTTP y responde JSON, como un router de Express.
// @Tag: el grupo en el que aparece en Swagger.
@RestController
@Tag(name = "Mazo")
class DeckController {

    private final GetDeckUseCase getDeck;

    /** Recibe de Spring el caso de uso. */
    DeckController(GetDeckUseCase getDeck) {
        this.getDeck = getDeck;
    }

    /** Devuelve el mazo con su contador. */
    // @GetMapping: atiende los GET a esa ruta. @Operation: la explicación que muestra Swagger.
    @GetMapping("/api/deck")
    @Operation(summary = "Muestra el mazo, lo que falta hoy y la fecha del próximo repaso")
    DeckResponse getDeck() {
        return DeckResponse.of(getDeck.getDeck());
    }
}
