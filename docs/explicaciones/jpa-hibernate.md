# JPA y Hibernate

## Qué es
JPA es el estándar de Java para guardar objetos en una base relacional. Hibernate es la librería que lo cumple: convierte los cambios en los objetos en SQL. Spring Data JPA va encima y escribe los repositorios.

## Para qué la usamos en este proyecto
Guarda las tarjetas, su progreso, la sesión y la configuración. Cumple un papel parecido al de Mongoose con MongoDB. La alternativa era escribir todo el SQL a mano, como hace `progress` con `JdbcClient`: allá conviene porque solo agrega filas; acá se leen, se cambian y se vuelven a guardar objetos con listas.

## Cómo funciona
Cuando el usuario responde una tarjeta:
1. `AnswerCardUseCase` abre una transacción y pide la sesión al puerto `SessionRepository`.
2. `JpaSessionRepository` la busca con `ReviewSessionJpa`. Hibernate ejecuta el SQL y arma una `ReviewSessionEntity`.
3. `toSession()` la convierte en la `ReviewSession` de las reglas, que no conoce JPA.
4. Las reglas devuelven una sesión y una tarjeta nuevas, y el repositorio las pasa a las entidades.
5. Al terminar la transacción, Hibernate compara cada entidad con lo que había leído y actualiza solo las filas que cambiaron.

## Conceptos
- **`@Entity`, `@Table` e `@Id`:** la clase unida a una tabla, el nombre de la tabla y la clave.
- **`@GeneratedValue(IDENTITY)`:** el id lo pone la base al agregar la fila.
- **`JpaRepository`:** interfaz que ya trae `findById`, `findAll` y `save`. Spring crea la clase que la cumple.
- **Consulta por nombre:** `countByFirstSeenOn(day)` no tiene SQL: Spring la arma leyendo el nombre del método.
- **`@Query` con JPQL:** consulta escrita con las clases y sus campos en lugar de las tablas y las columnas.
- **Entidad administrada:** la que se leyó en la transacción actual. Sus cambios se guardan sin llamar a `save`; en Mongoose hace falta `doc.save()`.
- **`@ElementCollection` y `@OrderColumn`:** una lista guardada en otra tabla, con su orden. Así se guardan las tarjetas de la sesión.
- **`@Lock(PESSIMISTIC_WRITE)`:** reserva la fila (`SELECT ... FOR UPDATE`). Otro pedido que la quiera reservar o cambiar espera, y dos respuestas a la vez no se pisan.

## Ejemplo de nuestro código
`backend/src/main/java/com/mateo/tutor/cards/adapter/out/persistence/WordCardJpa.java`:
```java
@Query("""
        SELECT w, p FROM WordCardEntity w LEFT JOIN CardProgressEntity p ON p.cardId = w.id
        WHERE p.cardId IS NULL AND w.hidden = false
        ORDER BY w.rank, w.id
        """)
List<CardRow> findNew(Limit max);
```
`LEFT JOIN` trae la tarjeta aunque no tenga progreso. Las que no lo tienen son las nuevas.

## Errores comunes
- **Entidad sin constructor vacío:** JPA lo necesita para crear el objeto. Puede ser `protected`, así el resto del código no lo usa.
- **Cambiar una entidad fuera de la transacción:** Hibernate ya no la administra y el cambio no se guarda.
- **`LazyInitializationException`:** las listas se leen recién cuando se usan. Si la transacción ya terminó, falla. Por eso `toSession()` se llama adentro.
- **Agregar un campo sin su migración:** con `ddl-auto: validate`, la app no arranca porque falta la columna.

## Preguntas de entrevista
**¿Qué diferencia hay entre JPA, Hibernate y Spring Data JPA?**
JPA es la especificación, Hibernate la implementa y genera el SQL, y Spring Data JPA agrega los repositorios para escribir menos código.

**¿Por qué separás las entidades de las clases del dominio?**
Para que las reglas no dependan de la base. `Card` se prueba sin Spring ni PostgreSQL, y si cambia una tabla solo cambia el adaptador.

**¿Cómo evitás que dos pedidos cambien la misma sesión a la vez?**
Reservo la fila al leerla, así el segundo espera. Después compara la versión: si la pantalla tenía una vieja, recibe un 409.
