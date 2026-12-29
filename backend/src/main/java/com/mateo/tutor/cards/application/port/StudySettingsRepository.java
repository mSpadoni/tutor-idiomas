package com.mateo.tutor.cards.application.port;

/** Lo que los casos de uso necesitan de donde esté guardada la configuración del usuario. */
// interface: una lista de métodos sin código. La clase que la cumple está en adapter/out/persistence.
public interface StudySettingsRepository {

    /** Devuelve cuántas nuevas se ven por día, solo para leerlo. */
    int findNewCardsPerDay();

    /**
     * Devuelve cuántas nuevas se ven por día y reserva el dato hasta que termine la transacción. Lo usa todo lo
     * que arma o reordena una sesión: así, dos pedidos a la vez no crean dos sesiones para el mismo día.
     */
    int findNewCardsPerDayForUpdate();

    /** Guarda cuántas nuevas se ven por día. */
    void saveNewCardsPerDay(int newCardsPerDay);
}
