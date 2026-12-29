package com.mateo.tutor.cards.adapter.in.web;

import com.mateo.tutor.cards.application.ChangeNewLimitUseCase;
import com.mateo.tutor.cards.application.GetNewLimitUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Recibe los pedidos para ver y cambiar cuántas nuevas hay por día. */
// @RestController: clase que recibe pedidos HTTP y responde JSON, como un router de Express.
// @RequestMapping: la ruta de todos sus métodos. @Tag: el grupo en el que aparece en Swagger.
@RestController
@RequestMapping("/api/settings/new-cards-limit")
@Tag(name = "Configuración")
class NewLimitController {

    private final GetNewLimitUseCase getNewLimit;
    private final ChangeNewLimitUseCase changeNewLimit;

    /** Recibe de Spring los dos casos de uso. */
    NewLimitController(GetNewLimitUseCase getNewLimit, ChangeNewLimitUseCase changeNewLimit) {
        this.getNewLimit = getNewLimit;
        this.changeNewLimit = changeNewLimit;
    }

    /** Devuelve el límite guardado. */
    // @GetMapping: atiende los GET. @Operation: la explicación que muestra Swagger.
    @GetMapping
    @Operation(summary = "Dice cuántas tarjetas nuevas se ven por día")
    NewLimitResponse getNewLimit() {
        return new NewLimitResponse(getNewLimit.getNewLimit());
    }

    /** Guarda el límite y lo devuelve. */
    // @PutMapping: atiende los PUT. @RequestBody: convierte el JSON del pedido en un objeto.
    // @ApiResponse: una respuesta posible, para Swagger. Al nombrar el 400, también hay que nombrar el 200.
    @PutMapping
    @Operation(summary = "Cambia cuántas tarjetas nuevas se ven por día y acomoda la sesión en curso")
    @ApiResponse(responseCode = "200", description = "El límite guardado")
    @ApiResponse(responseCode = "400", description = "No es un número entero de 1 a 999")
    NewLimitResponse changeNewLimit(@RequestBody NewLimitRequest request) {
        int newLimit = request.toLimit();
        changeNewLimit.changeNewLimit(newLimit);
        return new NewLimitResponse(newLimit);
    }
}
