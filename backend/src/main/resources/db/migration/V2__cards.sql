-- Tablas de cards: el contenido de las tarjetas, el progreso, la sesión y el límite de nuevas.
-- El contenido y el progreso van separados: así corregir una frase nunca toca el avance del usuario.

-- GENERATED ALWAYS AS IDENTITY: la base pone el número sola, uno distinto por fila.
-- PRIMARY KEY: identifica la fila y no se repite. NOT NULL: el dato es obligatorio.
-- UNIQUE: no puede haber dos filas con el mismo valor. CHECK: la base rechaza la fila si no se cumple la condición.
CREATE TABLE word_card
(
    id         BIGINT  GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- Puesto: 1 es la palabra más frecuente. Sin UNIQUE, porque al corregir el orden dos palabras cambian de puesto.
    rank       INTEGER NOT NULL CHECK (rank >= 1),
    -- La palabra identifica a la tarjeta en el archivo: si ya existe, se corrige en lugar de agregar otra.
    word       TEXT    NOT NULL UNIQUE,
    ipa        TEXT    NOT NULL,
    meaning    TEXT    NOT NULL,
    example_en TEXT    NOT NULL,
    example_es TEXT    NOT NULL,
    -- Diccionario en el que se comprobó la palabra.
    source     TEXT    NOT NULL
);

-- Una fila por tarjeta ya respondida. Si una tarjeta no tiene fila, es nueva.
CREATE TABLE card_progress
(
    -- REFERENCES: solo acepta el id de una tarjeta que existe.
    card_id                 BIGINT  PRIMARY KEY REFERENCES word_card (id),
    -- 1 a 5 vista, 6 aprendida.
    level                   INTEGER NOT NULL CHECK (level BETWEEN 1 AND 6),
    -- Espera, en días.
    interval_days           INTEGER NOT NULL CHECK (interval_days BETWEEN 1 AND 120),
    -- Facilidad multiplicada por 100 (250 es 2,50), para no usar decimales.
    ease                    INTEGER NOT NULL CHECK (ease BETWEEN 130 AND 300),
    -- DATE: solo la fecha, sin hora ni zona.
    next_review_on          DATE    NOT NULL,
    first_seen_on           DATE    NOT NULL,
    has_unrecovered_failure BOOLEAN NOT NULL
);

CREATE TABLE review_session
(
    id             BIGINT  GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- UNIQUE: hay una sola sesión por día.
    started_on     DATE    NOT NULL UNIQUE,
    finished       BOOLEAN NOT NULL,
    -- Sube con cada cambio, para detectar una pantalla desactualizada.
    version        INTEGER NOT NULL,
    -- UUID: identificador que se genera sin consultar la base. Queda vacío hasta la primera respuesta.
    last_answer_id UUID
);

-- Las tarjetas de cada sesión, en orden: primero las terminadas y después las que faltan.
CREATE TABLE session_card
(
    session_id BIGINT  NOT NULL REFERENCES review_session (id),
    position   INTEGER NOT NULL,
    card_id    BIGINT  NOT NULL REFERENCES word_card (id),
    is_new     BOOLEAN NOT NULL,
    failed     BOOLEAN NOT NULL,
    completed  BOOLEAN NOT NULL,
    PRIMARY KEY (session_id, position),
    -- Una tarjeta no se repite en la sesión. DEFERRABLE INITIALLY DEFERRED: se comprueba al terminar la transacción,
    -- porque al cambiar el orden las filas se escriben de a una y por un momento hay dos iguales.
    UNIQUE (session_id, card_id) DEFERRABLE INITIALLY DEFERRED
);

-- La configuración del usuario. Tiene una sola fila, porque todavía hay un solo usuario.
CREATE TABLE study_settings
(
    id                INTEGER PRIMARY KEY CHECK (id = 1),
    new_cards_per_day INTEGER NOT NULL CHECK (new_cards_per_day BETWEEN 1 AND 999)
);

INSERT INTO study_settings (id, new_cards_per_day) VALUES (1, 20);

-- GRANT: da permisos al usuario de la app, solo los que necesita cada tabla.
-- El contenido y el progreso no se pueden borrar. De session_card sí se borra, cuando sale una tarjeta de la sesión.
GRANT SELECT, INSERT, UPDATE ON word_card, card_progress, review_session TO tutor_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON session_card TO tutor_app;
GRANT SELECT, UPDATE ON study_settings TO tutor_app;
