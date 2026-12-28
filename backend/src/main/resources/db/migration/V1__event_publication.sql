-- Avisos entre módulos: cada uno se guarda acá hasta que se entrega.
-- La tabla y los índices son los que define Spring Modulith 2.2 para PostgreSQL.
CREATE TABLE event_publication
(
    id                     UUID                     NOT NULL,
    listener_id            TEXT                     NOT NULL,
    event_type             TEXT                     NOT NULL,
    serialized_event       TEXT                     NOT NULL,
    publication_date       TIMESTAMP WITH TIME ZONE NOT NULL,
    completion_date        TIMESTAMP WITH TIME ZONE,
    status                 TEXT,
    completion_attempts    INT,
    last_resubmission_date TIMESTAMP WITH TIME ZONE,
    PRIMARY KEY (id)
);

CREATE INDEX event_publication_serialized_event_hash_idx ON event_publication USING hash (serialized_event);
CREATE INDEX event_publication_by_completion_date_idx ON event_publication (completion_date);

-- La app solo lee y escribe filas: no puede cambiar la tabla.
GRANT SELECT, INSERT, UPDATE, DELETE ON event_publication TO tutor_app;
