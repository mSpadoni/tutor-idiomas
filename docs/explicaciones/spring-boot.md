# Spring Boot

## Qué es
Es un framework de Java para crear servidores. Trae el servidor web incluido y se configura solo, según las librerías que encuentra en el proyecto.

## Para qué la usamos en este proyecto
Recibe los pedidos de React, se conecta a la base y une las piezas del backend. Con Express habría que elegir y conectar cada librería a mano. Además, el proyecto sirve para aprender Java y Spring.

## Cómo funciona
1. `main` llama a `SpringApplication.run`.
2. Spring lee `application.yml` y busca clases anotadas a partir de `com.mateo.tutor`.
3. Crea un objeto de cada una (un *bean*) y le pasa por el constructor los otros que necesita.
4. Flyway actualiza la base y después se abre el puerto 8080.

Cuando un pedido falla:
1. El controller, o Spring antes de llegar a él, lanza una excepción.
2. `ApiErrorHandler` la atrapa y la convierte en un JSON con el mismo formato siempre: `{ "status": 404, "title": "Not Found", "detail": "..." }`.
3. Si el error no estaba previsto, el detalle queda en el registro del servidor y el usuario recibe un mensaje general.

## Conceptos
- **Bean:** objeto que crea y guarda Spring. En Express equivale a lo que se crea en `index.js` y se pasa a mano.
- **Inyección de dependencias:** una clase recibe lo que usa por el constructor, en lugar de crearlo. Así un test le puede pasar otra cosa, como un reloj con la hora fija.
- **`@SpringBootApplication`:** marca la clase principal y activa la configuración automática y la búsqueda de clases.
- **`@Component`:** le pide a Spring que cree un bean de esa clase.
- **`@Configuration` y `@Bean`:** métodos que crean beans de clases que no son nuestras, como `Clock`.
- **`@Value("${...}")`:** lee un valor de `application.yml`. Spring lo convierte al tipo pedido, como `ZoneId`.
- **`@RestControllerAdvice` y `@ExceptionHandler`:** manejo de errores para todos los controllers, como el middleware `(err, req, res, next)` de Express.
- **Un solo manejador:** `ApiErrorHandler` atiende los errores de todos los módulos. Cada error propio hereda de una base de `shared/errors/`, y esa base decide el código: `InvalidDataException` da 400, `NotFoundException` da 404 y `ConflictException` da 409. Si más de un `@ExceptionHandler` sirve, Spring usa el del tipo más cercano al error.
- **`ProblemDetail`:** clase de Spring con el formato estándar de errores de una API (RFC 9457).
- **`record`:** clase corta para datos que no cambian. Java genera el constructor, la comparación y los métodos para leer cada campo.
- **springdoc:** arma la página de Swagger a partir de los controllers. Está en `/swagger-ui.html`.
- **`JdbcClient`:** ejecuta SQL escrito a mano y pasa cada valor por separado, con `.param(...)`. Lo usa `ReviewRecordRepository`: `progress` solo agrega filas y necesita `ON CONFLICT`, que es propio de PostgreSQL. `cards` usa JPA (ver `jpa-hibernate.md`).
- **`JsonMapper`:** convierte JSON en objetos, como `JSON.parse`, pero con un tipo definido. Es de Jackson, la librería que Spring usa para el JSON de la API. Con ella `CardFileReader` lee las tarjetas.
- **`open-in-view: false`:** la conexión con la base se usa solo en el caso de uso y no queda abierta hasta terminar la respuesta.

En los tests:
- **`@SpringBootTest`:** enciende la app entera. Por defecto no abre un puerto y los pedidos se simulan con `MockMvcTester`, parecido a probar una app de Express con Supertest.
- **`RANDOM_PORT`:** la misma anotación, pero con el servidor abierto en un puerto libre. Lo usa solo `ReviewJourneyTest`, que recorre un repaso entero como lo haría la pantalla.
- **`RestTestClient`:** hace los pedidos a ese servidor y comprueba las respuestas. Lo prepara `@AutoConfigureRestTestClient`.
- **`@Transactional` en un test:** deshace al final lo que guardó. No sirve con `RANDOM_PORT`: el servidor trabaja en otro hilo, con su propia transacción.
- **`@BeforeAll`:** método de JUnit que se ejecuta una vez, antes del primer test de la clase, como `beforeAll` en Jest.
- **`assumeTrue`:** si la condición no se cumple, el test se saltea en lugar de fallar. `CardContentTest` lo usa porque `content/cards.json` no está en GitHub.

## Ejemplo de nuestro código
`backend/src/main/java/com/mateo/tutor/shared/StudyDay.java`:
```java
public LocalDate today() {
    return LocalDateTime.now(clock.withZone(userZone)).minusHours(DAY_START_HOUR).toLocalDate();
}
```
A las 5:59 del 10 de marzo, restar 6 horas da las 23:59 del 9: el día es 9. A las 6:01 da las 0:01 del 10: el día es 10.

`backend/src/test/java/com/mateo/tutor/cards/adapter/in/web/ReviewJourneyTest.java`:
```java
return client.get().uri("/api/deck").exchange().expectStatus().isOk()
        .expectBody(DeckResponse.class).returnResult().getResponseBody();
```
Hace el pedido, comprueba que dé 200 y convierte el JSON en un `DeckResponse`.

## Errores comunes
- **`LocalDate.now()` suelto:** usa la zona del servidor y cambia a medianoche. Hay que pedirle el día a `StudyDay`.
- **Un error propio llega como 500:** no hereda de ninguna de las tres bases de `shared/errors/`, y Spring lo trató como un error inesperado.
- **`Could not resolve placeholder 'DB_APP_PASSWORD'`:** falta `infra/.env`.
- **Unir un valor al texto del SQL:** permite que un dato cambie la consulta (inyección SQL). Con `.param(...)` viaja siempre como dato.
- **`Port 8080 was already in use`:** hay otra app en ese puerto, por ejemplo un Keycloak.

## Preguntas de entrevista
**¿Qué es la inyección de dependencias y qué ventaja tiene?**
Una clase recibe lo que necesita en lugar de crearlo. Eso la separa de los detalles y permite probarla con reemplazos: `StudyDay` recibe el reloj y en los tests uso uno con la hora fija.

**¿Cómo manejás los errores en la API?**
Con un `@RestControllerAdvice` que convierte las excepciones en `ProblemDetail`. Los controllers no tienen try/catch y el cliente siempre recibe el mismo formato, sin detalles internos.

**¿Cuándo usás SQL a mano y cuándo JPA?**
JPA cuando leo objetos, los cambio y los vuelvo a guardar. SQL con `JdbcClient` cuando la operación es una sola y depende de algo de la base, como `ON CONFLICT` en el historial.

**¿Para qué un test con un puerto real si ya simulás los pedidos?**
Los simulados son más rápidos y cubren cada caso. El del puerto real recorre un repaso completo, desde el pedido hasta la base, y comprueba que las piezas funcionan juntas.
