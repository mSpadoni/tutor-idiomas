package com.mateo.tutor.cards.adapter.in.web;

import com.mateo.tutor.cards.application.OpenSessionUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** Recibe el pedido de entrar al repaso. */
// @RestController: clase que recibe pedidos HTTP y responde JSON, como un router de Express.
// @Tag: el grupo en el que aparece en Swagger.
@RestController
@Tag(name = "Repaso")
class ReviewSessionController {

    private final OpenSessionUseCase openSession;

    /** Recibe de Spring el caso de uso. */
    ReviewSessionController(OpenSessionUseCase openSession) {
        this.openSession = openSession;
    }

    /** Empieza la sesión de hoy o sigue la que está abierta. */
    // @PostMapping: atiende los POST a esa ruta. Es POST y no GET porque puede crear la sesión.
    // @Operation: la explicación que muestra Swagger.
    @PostMapping("/api/review-sessions")
    @Operation(summary = "Empieza la sesión de hoy o sigue la que está abierta, en la misma tarjeta")
    SessionResponse openSession() {
        return SessionResponse.of(openSession.openSession());
    }
}
