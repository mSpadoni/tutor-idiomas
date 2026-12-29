package com.mateo.tutor.cards.adapter.out.persistence;

import com.mateo.tutor.cards.application.port.StudySettingsRepository;
import org.springframework.stereotype.Repository;

/** Guarda la configuración del usuario en PostgreSQL. */
// implements: cumple la interfaz que piden los casos de uso.
// @Repository: Spring crea un objeto de esta clase y lo entrega a quien pida un StudySettingsRepository.
@Repository
class JpaStudySettingsRepository implements StudySettingsRepository {

    private final StudySettingsJpa settings;

    /** Recibe de Spring el acceso a la tabla. */
    JpaStudySettingsRepository(StudySettingsJpa settings) {
        this.settings = settings;
    }

    /** Lee el límite de nuevas. */
    // @Override: cumple un método de la interfaz.
    @Override
    public int findNewCardsPerDay() {
        // findById devuelve un Optional: una caja que puede estar vacía. orElseThrow: falla si lo está.
        return settings.findById(StudySettingsEntity.ONLY_ID).orElseThrow().newCardsPerDay();
    }

    /** Lee el límite de nuevas y lo reserva. */
    @Override
    public int findNewCardsPerDayForUpdate() {
        return settings.findByIdForUpdate(StudySettingsEntity.ONLY_ID).orElseThrow().newCardsPerDay();
    }

    /** Guarda el límite de nuevas. */
    @Override
    public void saveNewCardsPerDay(int newCardsPerDay) {
        settings.findByIdForUpdate(StudySettingsEntity.ONLY_ID).orElseThrow().changeNewCardsPerDay(newCardsPerDay);
    }
}
