-- Marca las tarjetas cuya palabra ya no está en la lista del mazo (RF-42). No se borran: así, si la palabra vuelve,
-- vuelve con su progreso.
-- ALTER TABLE ... ADD COLUMN: agrega una columna a una tabla que ya existe, sin tocar las demás.
-- NOT NULL: el dato es obligatorio. DEFAULT FALSE: el valor de las filas que ya están y de las que no digan otro.
-- No hace falta otro GRANT: el permiso para leer, agregar y cambiar filas, de V2, vale para toda la tabla.
ALTER TABLE word_card ADD COLUMN hidden BOOLEAN NOT NULL DEFAULT FALSE;
