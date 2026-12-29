# Flyway

## Qué es
Es una herramienta que aplica cambios a la estructura de la base con archivos SQL numerados, llamados migraciones. Anota en una tabla cuáles ya aplicó.

## Para qué la usamos en este proyecto
Hace que cualquier copia de la base tenga las mismas tablas, creadas en el mismo orden. La alternativa era que Hibernate las creara a partir de las clases: es más rápido al principio, pero no deja historial y puede cambiar la base sin que nadie lo revise.

## Cómo funciona
1. La app arranca y Flyway se conecta con `tutor_owner`.
2. Lee la tabla `flyway_schema_history` y la compara con `db/migration/`.
3. Ejecuta las que faltan, en orden, y las anota.
4. Recién entonces la app se conecta con `tutor_app`. Si una falla, la app no arranca.

## Conceptos
- **`V1__event_publication.sql`:** `V`, el número, dos guiones bajos y el nombre.
- **Checksum:** número calculado con el contenido del archivo. Si una migración aplicada cambia, no coincide y Flyway se detiene.
- **`ALTER TABLE ... ADD COLUMN`:** agrega una columna a una tabla que ya existe, sin tocar las demás ni el `GRANT` de la tabla.
- **`ddl-auto: validate`:** Hibernate solo comprueba que las tablas coincidan con las clases.

## Ejemplo de nuestro código
`backend/src/main/resources/application.yml`:
```yaml
flyway:
  user: tutor_owner
  password: ${DB_OWNER_PASSWORD}
```

`backend/src/main/resources/db/migration/V4__hidden_cards.sql`, un cambio sobre una tabla que ya tenía datos:
```sql
ALTER TABLE word_card ADD COLUMN hidden BOOLEAN NOT NULL DEFAULT FALSE;
```
Las tarjetas que ya estaban quedan con `false`, o sea, visibles. Se escribió una V4 en lugar de cambiar la V2 porque la V2 ya podía estar aplicada en alguna base.

## Errores comunes
- **Editar una migración aplicada:** la app deja de arrancar. Se crea otra con el número siguiente.
- **Un solo guion bajo en el nombre:** Flyway no la reconoce como migración.
- **Agregar una columna `NOT NULL` sin `DEFAULT`:** si la tabla ya tiene filas, PostgreSQL la rechaza, porque no sabe qué valor ponerles.
- **Olvidar el `GRANT` a `tutor_app`:** la tabla existe, pero la app no puede usarla.

## Preguntas de entrevista
**¿Qué pasa si modificás una migración que ya se aplicó?**
El checksum deja de coincidir y Flyway frena el arranque. Es a propósito: obliga a escribir una migración nueva, así todas las bases pasan por los mismos pasos.

**¿Cómo agregás una columna obligatoria a una tabla con datos?**
Con una migración nueva que la crea `NOT NULL` y con un `DEFAULT`. Las filas que ya estaban toman ese valor y no se pierde nada.
