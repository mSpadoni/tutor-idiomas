package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.StudySettingsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Dice cuántas nuevas se ven por día (RF-7). */
// @Service: Spring crea un objeto de esta clase y lo entrega a quien lo pida. Marca que tiene los pasos de una acción.
@Service
public class GetNewLimitUseCase {

    private final StudySettingsRepository settings;

    /** Recibe de Spring el repositorio de la configuración. */
    public GetNewLimitUseCase(StudySettingsRepository settings) {
        this.settings = settings;
    }

    /** Devuelve el límite guardado. */
    // @Transactional(readOnly = true): lee de la base y no guarda nada.
    @Transactional(readOnly = true)
    public int getNewLimit() {
        return settings.findNewCardsPerDay();
    }
}
