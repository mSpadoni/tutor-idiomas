package com.mateo.tutor.cards.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** La única fila de study_settings: la configuración del usuario. La crea la migración V2. */
// @Entity: clase unida a una tabla, como un modelo de Mongoose. @Table: el nombre de la tabla.
@Entity
@Table(name = "study_settings")
class StudySettingsEntity {

    /** El id de la única fila. */
    static final int ONLY_ID = 1;

    // @Id: la clave de la fila.
    @Id
    private Integer id;
    private int newCardsPerDay;

    /** Constructor vacío: JPA lo necesita para crear el objeto antes de completar sus campos. */
    // protected: lo pueden llamar las clases que heredan de esta (y las de su mismo paquete).
    protected StudySettingsEntity() {
    }

    /** Devuelve el límite de nuevas. */
    int newCardsPerDay() {
        return newCardsPerDay;
    }

    /** Cambia el límite. JPA nota el cambio y lo guarda al terminar la transacción. */
    void changeNewCardsPerDay(int newLimit) {
        newCardsPerDay = newLimit;
    }
}
