# Tareas 001 — Repaso de tarjetas

Estado: aprobadas
Cada grupo se hace en orden y se aprueba entero. Dos grupos van en paralelo si ninguno depende del otro y el grupo 0 está aprobado.
Orden: 0 → 6 → 7 → 1 → 8. El 2 espera al 6. El 3 y el 4 esperan solo al 0. El 5 va al final.
Los nombres y las carpetas salen de `plan.md`. Los tests del backend van en `backend/src/test/java/com/mateo/tutor/`, con la carpeta de su módulo.

## Grupo 0: base común
- [x] **T0.0. Proyecto que arranca.** Crea el servidor vacío, la base en Docker, el reloj, el día desde las 6:00, el formato de errores y el aviso `CardReviewed`. Es la base de todos los RF; empieza RF-29.
  - Archivos: `infra/`, `backend/pom.xml`, `application.yml`, `V1__event_publication.sql`, clase principal, `shared/`, `cards/CardReviewed`, `cards/ReviewType`, configuración de Checkstyle y de Testcontainers, test de límites y `.gitignore` (agrega `content/`).
  - Hecho cuando: `mvn -f backend verify` pasa, la app arranca contra la base de Docker y un test muestra que las 5:59 y las 6:01 son días distintos.

## Grupo 1: `cards`, el servidor
- [x] **T1.0. Las reglas.** Niveles, esperas, facilidad, atraso, orden de la cola, "5 tarjetas después" y contador, sin base ni Spring. RF-5, 6, 9, 16, 17, 19, 20, 22, 23, 26, 35, 37, 39, 40
  - Depende de: T7.0.
  - Archivos: `cards/domain/`, `cards/errors/KnownNotAllowedException` y sus tests.
  - Hecho cuando: hay un test en verde por cada caso límite de la spec que habla de niveles, esperas, facilidad, atraso o cola; "Ya la sé" con un fallo sin recuperar lanza `KnownNotAllowedException`; y ni `domain/` ni `cards/errors/` importan nada de Spring.
- [x] **T1.1. Las tablas y la carga de tarjetas.** RF-1, 2
  - Archivos: `V2__cards.sql`, `cards/application/port/`, `ImportCardsUseCase`, `cards/adapter/in/file/`, `cards/adapter/out/persistence/`, `cards-sample.json` y sus tests.
  - Hecho cuando: al iniciar se cargan las 10 de muestra; cargar dos veces no duplica; corregir una frase no cambia el progreso; un archivo incompleto se rechaza e indica qué tarjeta está mal.
- [x] **T1.2. Ver el mazo, entrar al repaso y cambiar las nuevas por día.** RF-4, 7, 8, 12 a 14, 34, 36
  - Archivos: `GetDeckUseCase`, `OpenSessionUseCase`, `ChangeNewLimitUseCase`, sus controllers y DTO en `cards/adapter/in/web/`, `cards/errors/InvalidNewLimitException` y sus tests. Sin manejador propio.
  - Hecho cuando: los tests muestran que se retoma en la misma tarjeta, que al volver después de las 6:00 empieza el día nuevo, que subir el límite agrega nuevas aunque la sesión haya terminado y que 0, 1000 o un texto devuelven 400. Los endpoints se ven en Swagger.
- [x] **T1.3. Responder una tarjeta.** RF-9, 15, 19, 22, 23, 26, 27, 30, 35, 36
  - Depende de: T6.0.
  - Archivos: `AnswerCardUseCase`, su controller y DTO, `cards/errors/SessionNotFoundException`, `cards/errors/OutdatedSessionException` y sus tests. Sin manejador propio.
  - Hecho cuando: los tests muestran que la misma respuesta enviada dos veces se registra una vez, que una sesión que no existe recibe 404, que una versión vieja recibe 409, que "Ya la sé" con un fallo sin recuperar recibe 409, que después de las 6:00 cuenta para el día en que empezó y que cada respuesta publica su aviso.

## Grupo 2: `progress`, el historial
- [x] **T2.0. Guardar el historial.** Escucha el aviso y agrega una fila, con el nivel, la espera y la facilidad antes y después. RF-29
  - Depende de: T6.0.
  - Archivos: `V3__progress.sql`, `progress/` y sus tests.
  - Hecho cuando: un aviso publicado en un test crea una fila con todos sus datos, el mismo aviso dos veces crea una sola, y el usuario de la app no puede modificar ni borrar filas.

## Grupo 3: las pantallas
- [x] **T3.0. Proyecto de React y pantalla del mazo.** RF-7, 9, 12, 33, 34
  - Archivos: `frontend/` (configuración), `services/reviewApi`, `pages/DeckPage`, `SessionCounter`, `NewLimitForm`, `ErrorNotice` y sus tests.
  - Hecho cuando: con respuestas simuladas, los tests muestran el mazo, el contador con su texto, el mensaje "al día", el error con "Reintentar" y el rechazo de un límite no válido. `npm --prefix frontend run lint` pasa.
- [x] **T3.1. Pantalla de repaso.** RF-9 a 11, 15, 28, 31 a 33, 35
  - Archivos: `pages/ReviewPage`, `CardFace`, `AnswerButtons` y sus tests.
  - Hecho cuando: los tests muestran que los botones aparecen solo al dar vuelta la tarjeta, que "Ya la sé" se deshabilita cuando corresponde, que un error al guardar no pasa de tarjeta y reintenta con el mismo `answerId`, y que un 409 actualiza la pantalla. Se recorre entera con el teclado.

## Grupo 4: el contenido
- [x] **T4.0. Escribir las 250 tarjetas.** Frases propias, con "in", "on" y "at" en su significado de lugar. RF-1 a 3
  - Archivos: `content/cards.json` (no se sube a Git; se trabaja en la carpeta principal, no en una copia) y `backend/src/test/java/com/mateo/tutor/cards/CardContentTest.java`, que se saltea si el archivo no está.
  - Hecho cuando: el test confirma 250 palabras con puestos 1 a 250, sin repetidas y con todos los campos; ninguna frase coincide con la del Anki; y `git status` no muestra el archivo.

## Grupo 5: integración
- [x] **T5.0. Unir y probar todo.** Conecta la pantalla con el servidor y las 250 tarjetas. Todos los RF.
  - Depende de: T1.3, T2.0, T3.1, T4.0, T8.0.
  - Archivos: configuración del proxy en `frontend/`, un test del recorrido completo en el backend y las correcciones que aparezcan.
  - Hecho cuando: pasan los comandos de verificación de `AGENTS.md` y se probó a mano, en 375 px y escritorio: repasar, fallar dos veces, "Ya la sé", salir y volver, cambiar el límite y terminar la sesión. Además, con una copia de `content/cards.json` guardada antes: corregir una palabra, reiniciar y comprobar que la vieja no aparece y que la nueva entra; y borrar un dato de una tarjeta, ver que la app no arranca y dice cuál es, corregirlo y comprobar que el progreso sigue igual.

## Grupo 6: cambio de reglas
- [x] **T6.0. Actualizar el aviso `CardReviewed`.** Saca el tipo `OVERDUE`, porque el atraso ya no genera registros, y suma la espera y la facilidad antes y después. Corrige lo hecho en T0.0. RF-29
  - Archivos: `cards/CardReviewed`, `cards/ReviewType`, `CardReviewedTest`, `CardReviewedDeliveryTest` y `docs/explicaciones/`, solo si nombra lo que cambia.
  - Hecho cuando: los tests muestran que el aviso acepta, antes de responder, esperas de 0 a 120 y facilidades de 0 o de 1,30 a 3,00 y, después de responder, esperas de 1 a 120 y facilidades de 1,30 a 3,00 (el 0 vale solo antes, porque una tarjeta nueva no tiene esos datos), que rechaza otros valores y que se sigue entregando; `OVERDUE` no aparece en el código y `mvn -f backend verify` pasa.

## Grupo 7: errores comunes
- [x] **T7.0. Base común de errores.** Crea las tres bases y hace que `ApiErrorHandler` las convierta en 400, 404 y 409. Le saca `@Order` y el comentario que pedía un manejador por módulo. Base de RF-34 y RF-35.
  - Archivos: `shared/errors/InvalidDataException`, `shared/errors/NotFoundException`, `shared/errors/ConflictException`, `shared/ApiErrorHandler`, `ApiErrorHandlerTest` y `docs/explicaciones/spring-boot.md` (lo que dice de `@Order(0)`).
  - Hecho cuando: con errores de prueba que heredan de cada base, los tests muestran su código y su mensaje en `detail`; un `IllegalArgumentException` da 500 sin su texto interno; `shared/errors/` no importa nada de Spring y `mvn -f backend verify` pasa.
- [x] **T7.1. `CardReviewed` más fácil de leer.** Reemplaza los tres controles de rango por uno, que nombra el campo, el valor y el rango, y separa a la vista los datos en los que el 0 vale. Además, el nivel de después va de 1 a 6: el 0 (nueva) vale solo antes, porque toda tarjeta respondida queda por lo menos en vista 1 (RF-16, 26, 37). Lo demás se acepta y se rechaza igual que ahora. RF-29
  - Depende de: T6.0.
  - Archivos: `cards/CardReviewed` y `CardReviewedTest`.
  - Hecho cuando: los tests que ya existen pasan sin cambiarlos, uno nuevo muestra que un nivel 0 después de responder se rechaza, otro muestra que el mensaje nombra el campo, el valor y el rango, y `mvn -f backend verify` pasa.

## Grupo 8: cambios en la lista del mazo
- [x] **T8.0. Esconder las palabras que ya no están en la lista.** Al arrancar, el mazo queda igual que el archivo: entran las palabras nuevas, se esconden las que faltan sin borrar su progreso, y salen de la sesión abierta. Solo servidor: no cambian la API ni las pantallas. RF-41, 42, 43, 47, 49
  - Depende de: T1.3.
  - Archivos: `V4__hidden_cards.sql`; en `cards/`: `SessionQueue`, `ImportCardsUseCase`, `CardListValidator`, `CardRepository`, `CardFileLoader`, `CardFileReader` (nueva), `WordCardEntity`, `WordCardJpa`, `CardProgressJpa` y `JpaCardRepository`; sus tests, con `InMemoryCardRepository` (hoy identifica la tarjeta por el puesto y tiene que hacerlo por la palabra) y `StudyScenario` (hoy agrega tarjetas con `saveContents`, que desaparece); y `docs/explicaciones/`, si aparece un concepto nuevo.
  - Hecho cuando: `mvn -f backend verify` pasa y los tests muestran que:
    - al cambiar "hause" por "house", "hause" no sale en las pendientes, las nuevas, el contador ni el próximo repaso, y "house" entra como nueva;
    - si "hause" vuelve, tiene el nivel, la espera, la facilidad, el fallo y la fecha de antes, y su historial sigue completo;
    - corregir solo una frase conserva el progreso;
    - una oculta que faltaba en la sesión abierta sale de ella, la sesión termina si era la última, y responderla da 409 sin sumar historial;
    - una oculta que ya se respondió hoy sigue contando en el límite y en las repasadas;
    - si el archivo falta, el mazo queda como estaba, y las 10 de muestra se cargan solo con el mazo vacío;
    - un archivo vacío, mal escrito, con una tarjeta incompleta o con una repetida no deja arrancar, dice qué corregir y no cambia nada en la base.

## Cobertura
- RF-1, 2: T1.1, T4.0
- RF-3: T4.0
- RF-4, 13, 14, 36: T1.2 (RF-36 también T1.3)
- RF-5, 6, 16, 17, 20, 37, 39, 40: T1.0
- RF-23: T1.0, T1.3
- RF-7, 34: T1.2, T3.0 (RF-34 también T7.0)
- RF-8: T1.2
- RF-9: T1.0, T1.3, T3.0, T3.1
- RF-10, 11, 28, 31, 32: T3.1
- RF-12: T1.2, T3.0
- RF-15: T1.3, T3.1
- RF-19, 22, 26: T1.0, T1.3
- RF-27, 30: T1.3
- RF-29: T0.0, T2.0, T6.0, T7.1
- RF-33: T3.0, T3.1
- RF-35: T1.0, T1.3, T3.1, T7.0
- RF-41, 42, 43, 47, 49: T8.0 (la demo, en T5.0)
