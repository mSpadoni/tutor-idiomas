-- Historial de repasos: una fila por cada respuesta del usuario (RF-29).
-- UUID: identificador que se genera sin consultar la base. TIMESTAMPTZ: un momento exacto, sin importar la zona.
-- NOT NULL: el dato es obligatorio. CHECK: la base rechaza la fila si no se cumple la condición.
CREATE TABLE review_record
(
    -- PRIMARY KEY: no puede haber dos filas con el mismo valor. Así, un aviso repetido no se guarda dos veces.
    review_id       UUID        PRIMARY KEY,
    -- Sin REFERENCES (la conexión con otra tabla): las tarjetas son de cards y un módulo no usa tablas de otro.
    card_id         BIGINT      NOT NULL,
    type            TEXT        NOT NULL CHECK (type IN ('AGAIN', 'GOOD', 'KNOWN')),
    reviewed_at     TIMESTAMPTZ NOT NULL,
    -- 0 nueva, 1 a 5 vista, 6 aprendida. Después de responder, ninguna tarjeta sigue siendo nueva.
    level_before    INTEGER     NOT NULL CHECK (level_before BETWEEN 0 AND 6),
    level_after     INTEGER     NOT NULL CHECK (level_after BETWEEN 1 AND 6),
    -- En días. El 0 vale solo antes: una tarjeta nueva todavía no tiene espera.
    interval_before INTEGER     NOT NULL CHECK (interval_before BETWEEN 0 AND 120),
    interval_after  INTEGER     NOT NULL CHECK (interval_after BETWEEN 1 AND 120),
    -- Facilidad multiplicada por 100 (250 es 2,50), para no usar decimales. El 0 vale solo antes, igual que arriba.
    ease_before     INTEGER     NOT NULL CHECK (ease_before = 0 OR ease_before BETWEEN 130 AND 300),
    ease_after      INTEGER     NOT NULL CHECK (ease_after BETWEEN 130 AND 300)
);

-- GRANT: da permisos a un usuario de la base. La app puede leer y agregar filas.
-- No recibe UPDATE ni DELETE, así que ni un error en el código puede cambiar o borrar el historial.
GRANT SELECT, INSERT ON review_record TO tutor_app;
