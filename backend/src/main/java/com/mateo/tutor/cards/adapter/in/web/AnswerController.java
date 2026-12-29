package com.mateo.tutor.cards.adapter.in.web;

import com.mateo.tutor.cards.application.AnswerCardUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** Recibe las respuestas del usuario a cada tarjeta. */
// @RestController: clase que recibe pedidos HTTP y responde JSON, como un router de Express.
// @Tag: el grupo en el que aparece en Swagger.
@RestController
@Tag(name = "Repaso")
class AnswerController {

    private final AnswerCardUseCase answerCard;

    /** Recibe de Spring el caso de uso. */
    AnswerController(AnswerCardUseCase answerCard) {
        this.answerCard = answerCard;
    }

    /** Registra la respuesta y devuelve la sesión con la tarjeta siguiente. */
    // @PostMapping: atiende los POST a esa ruta. @PathVariable: toma el {id} de la ruta, como req.params.id.
    // @RequestBody: convierte el JSON del pedido en un objeto. @Valid: revisa que no falte ningún dato.
    // @Operation y @ApiResponse: la explicación y las respuestas posibles que muestra Swagger.
    @PostMapping("/api/review-sessions/{id}/answers")
    @Operation(summary = "Registra la respuesta a la tarjeta actual y devuelve la sesión actualizada")
    @ApiResponse(responseCode = "200", description = "La sesión, con la tarjeta siguiente o terminada")
    @ApiResponse(responseCode = "400", description = "Falta un dato o tiene un formato que no se puede leer")
    @ApiResponse(responseCode = "404", description = "La sesión no existe")
    @ApiResponse(responseCode = "409", description = "La sesión cambió, o \"Ya la sé\" está deshabilitada")
    SessionResponse answerCard(@PathVariable long id, @Valid @RequestBody AnswerRequest request) {
        return SessionResponse.of(answerCard.answer(
                id, request.answerId(), request.version(), request.cardId(), request.type()));
    }
}
