package com.mateo.tutor.cards.application;

import com.mateo.tutor.cards.application.port.StudySettingsRepository;

/** Guarda la configuración en memoria. Reemplaza a la base en los tests de los casos de uso. */
// implements: cumple la misma interfaz que el repositorio real, así el caso de uso no nota la diferencia.
class InMemoryStudySettingsRepository implements StudySettingsRepository {

    private int newCardsPerDay = 20;

    /** Devuelve el límite. */
    // @Override: cumple un método de la interfaz.
    @Override
    public int findNewCardsPerDay() {
        return newCardsPerDay;
    }

    /** Devuelve el límite: en memoria hay un solo hilo y no hace falta reservar nada. */
    @Override
    public int findNewCardsPerDayForUpdate() {
        return newCardsPerDay;
    }

    /** Cambia el límite. */
    @Override
    public void saveNewCardsPerDay(int newLimit) {
        newCardsPerDay = newLimit;
    }
}
