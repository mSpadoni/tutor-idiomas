---
name: orm-jpa
description: "Usala siempre que planees, escribas o revises cómo se guardan las clases en la base con JPA o Hibernate: entidades, claves, relaciones, enums, listas, herencia y consultas."
---
# Pasar clases a tablas con JPA

Las tablas se deciden primero, con `diseno-de-base`. Esta skill dice cómo unir las clases con esas tablas.

De `spring-boot-skill`, no uses `references/spring-data-jpa.md` para las entidades: propone una clase base, claves envueltas en objetos y una librería para los ids, y este proyecto no usa nada de eso.

## Antes de escribir la entidad
Armá esta tabla, clase por clase, y ponela en el plan:

| Dato de la clase | ¿Se guarda? | Columna o tabla | Por qué así |
|---|---|---|---|

No se guardan lo que se puede calcular ni las clases que solo tienen comportamiento, como los casos de uso y las estrategias. De una estrategia se guarda cuál es.

## Reglas
1. **La entidad no es la clase del negocio.** En los módulos hexagonales, `Card` está en `domain`, sin JPA, y `CardProgressEntity` en `adapter/out/persistence`. La entidad tiene los dos pasajes: desde el dominio y hacia el dominio. Ningún dato se pierde en el camino.
2. **La clave.** Si la pone la base, `@GeneratedValue(IDENTITY)`. Si es el id de otra tabla, no se genera, como en `card_progress`. Si son dos columnas, una clave compuesta con las mismas columnas que la tabla.
3. **Las relaciones.** La clave foránea va del lado de "muchos". Si alcanza con el id de la otra tabla, guardá el id. Si hace falta el objeto, `@ManyToOne(fetch = LAZY)`: así no se trae siempre.
4. **Las partes que no existen solas,** como las tarjetas de una sesión, van con `@ElementCollection` y `@Embeddable`. Si el orden importa, con su columna.
5. **Cascada solo del todo a sus partes.** Nunca de una parte al todo, ni entre cosas que existen por separado.
6. **Los enums se guardan como texto,** con `@Enumerated(STRING)`. Si no se indica, se guarda el lugar que ocupan en la lista, y agregar un valor en el medio cambia el significado de lo guardado. Excepción: el nivel, que se guarda con su número a propósito, con `Level.number()`.
7. **Un dato vacío en la base** se marca `@Nullable` en la clase y usa un tipo que lo acepte: `Integer`, no `int`.
8. **Herencia:** solo si la clase del negocio ya la tiene. Decí cuál de las tres formas elegiste y por qué.
9. **Las consultas.** Si para mostrar una lista se hace una consulta por fila, traé todo junto en una. Todo lo que se lee a pedido se convierte adentro de la transacción.
10. **Las tablas las crea Flyway.** Hibernate solo comprueba que coincidan (`ddl-auto: validate`). No lo cambies.

## Tests
Cada entidad tiene un test con PostgreSQL real:
- Guarda un objeto con todos los datos, lo vuelve a leer y es igual.
- Lo mismo con los datos opcionales vacíos.
- Con listas: conserva el orden, y agregar, sacar y mover funciona.

## Cómo explicárselo al usuario
Mostrale un objeto con datos reales y las filas en las que queda. Con "right", por ejemplo: un objeto, una fila en `word_card` y dos en `card_meaning`.

## Al revisar
**Bloquea:** un dato de la clase que no se guarda ni se explica, un enum guardado por posición, una cascada que puede borrar de más, una consulta por fila, una anotación de JPA en `domain` o una entidad sin su test de guardar y leer.
