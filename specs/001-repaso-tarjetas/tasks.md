# Tareas 001 — Repaso de tarjetas

Estado: aprobadas
Mismo grupo: en orden. Grupos distintos: en paralelo, cuando el grupo 0 esté terminado.
Los nombres y las carpetas salen de `plan.md`. Los tests del backend van en `backend/src/test/java/com/mateo/tutor/`, con la carpeta de su módulo.

## Grupo 0: base común
- [ ] **T0.0. Proyecto que arranca.** Crea el servidor vacío, la base en Docker, el reloj, el día desde las 6:00, el formato de errores y el aviso `CardReviewed`. Es la base de todos los RF; empieza RF-29.
  - Archivos: `infra/`, `backend/pom.xml`, `application.yml`, `V1__event_publication.sql`, clase principal, `shared/`, `cards/CardReviewed`, `cards/ReviewType`, configuración de Checkstyle y de Testcontainers, test de límites y `.gitignore` (agrega `content/`).
  - Hecho cuando: `mvn -f backend verify` pasa, la app arranca contra la base de Docker y un test muestra que las 5:59 y las 6:01 son días distintos.

## Grupo 1: `cards`, el servidor
- [ ] **T1.0. Las reglas.** Niveles, esperas, facilidad, atraso, orden de la cola, "5 tarjetas después" y contador, sin base ni Spring. RF-5, 6, 9, 16, 17, 19, 20, 22, 23, 26, 35, 37, 39, 40
  - Archivos: `cards/domain/` y sus tests.
  - Hecho cuando: hay un test en verde por cada caso límite de la spec que habla de niveles, esperas, facilidad, atraso o cola, y `domain/` no importa nada de Spring.
- [ ] **T1.1. Las tablas y la carga de tarjetas.** RF-1, 2
  - Archivos: `V2__cards.sql`, `cards/application/port/`, `ImportCardsUseCase`, `cards/adapter/in/file/`, `cards/adapter/out/persistence/`, `cards-sample.json` y sus tests.
  - Hecho cuando: al iniciar se cargan las 10 de muestra; cargar dos veces no duplica; corregir una frase no cambia el progreso; un archivo incompleto se rechaza e indica qué tarjeta está mal.
- [ ] **T1.2. Ver el mazo, entrar al repaso y cambiar las nuevas por día.** RF-4, 7, 8, 12 a 14, 34, 36
  - Archivos: `GetDeckUseCase`, `OpenSessionUseCase`, `ChangeNewLimitUseCase`, sus controllers y DTO en `cards/adapter/in/web/`, `cards/errors/` y sus tests.
  - Hecho cuando: los tests muestran que se retoma en la misma tarjeta, que al volver después de las 6:00 empieza el día nuevo, que subir el límite agrega nuevas aunque la sesión haya terminado y que 0, 1000 o un texto devuelven 400. Los endpoints se ven en Swagger.
- [ ] **T1.3. Responder una tarjeta.** RF-9, 15, 19, 22, 23, 26, 27, 30, 35, 36
  - Depende de: T6.0.
  - Archivos: `AnswerCardUseCase`, su controller y DTO, `cards/errors/` y sus tests.
  - Hecho cuando: los tests muestran que la misma respuesta enviada dos veces se registra una vez, que una versión vieja recibe 409, que "Ya la sé" se rechaza con un fallo sin recuperar, que después de las 6:00 cuenta para el día en que empezó y que cada respuesta publica su aviso.

## Grupo 2: `progress`, el historial
- [ ] **T2.0. Guardar el historial.** Escucha el aviso y agrega una fila, con el nivel, la espera y la facilidad antes y después. RF-29
  - Depende de: T6.0.
  - Archivos: `V3__progress.sql`, `progress/` y sus tests.
  - Hecho cuando: un aviso publicado en un test crea una fila con todos sus datos, el mismo aviso dos veces crea una sola, y el usuario de la app no puede modificar ni borrar filas.

## Grupo 3: las pantallas
- [ ] **T3.0. Proyecto de React y pantalla del mazo.** RF-7, 9, 12, 33, 34
  - Archivos: `frontend/` (configuración), `services/reviewApi`, `pages/DeckPage`, `SessionCounter`, `NewLimitForm`, `ErrorNotice` y sus tests.
  - Hecho cuando: con respuestas simuladas, los tests muestran el mazo, el contador con su texto, el mensaje "al día", el error con "Reintentar" y el rechazo de un límite no válido. `npm --prefix frontend run lint` pasa.
- [ ] **T3.1. Pantalla de repaso.** RF-9 a 11, 15, 28, 31 a 33, 35
  - Archivos: `pages/ReviewPage`, `CardFace`, `AnswerButtons` y sus tests.
  - Hecho cuando: los tests muestran que los botones aparecen solo al dar vuelta la tarjeta, que "Ya la sé" se deshabilita cuando corresponde, que un error al guardar no pasa de tarjeta y reintenta con el mismo `answerId`, y que un 409 actualiza la pantalla. Se recorre entera con el teclado.

## Grupo 4: el contenido
- [ ] **T4.0. Escribir las 250 tarjetas.** Frases propias, con "in", "on" y "at" en su significado de lugar. RF-1 a 3
  - Archivos: `content/cards.json` (no se sube a Git; se trabaja en la carpeta principal, no en una copia) y `backend/src/test/java/com/mateo/tutor/cards/CardContentTest.java`, que se saltea si el archivo no está.
  - Hecho cuando: el test confirma 250 palabras con puestos 1 a 250, sin repetidas y con todos los campos; ninguna frase coincide con la del Anki; y `git status` no muestra el archivo.

## Grupo 5: integración
- [ ] **T5.0. Unir y probar todo.** Conecta la pantalla con el servidor y las 250 tarjetas. Todos los RF.
  - Depende de: T1.3, T2.0, T3.1, T4.0.
  - Archivos: configuración del proxy en `frontend/`, un test del recorrido completo en el backend y las correcciones que aparezcan.
  - Hecho cuando: pasan los comandos de verificación de `AGENTS.md` y se probó a mano, en 375 px y escritorio: repasar, fallar dos veces, "Ya la sé", salir y volver, cambiar el límite y terminar la sesión.

## Grupo 6: cambio de reglas
- [ ] **T6.0. Actualizar el aviso `CardReviewed`.** Saca el tipo `OVERDUE`, porque el atraso ya no genera registros, y suma la espera y la facilidad antes y después. Corrige lo hecho en T0.0. RF-29
  - Archivos: `cards/CardReviewed`, `cards/ReviewType`, `CardReviewedTest`, `CardReviewedDeliveryTest` y `docs/explicaciones/`, solo si nombra lo que cambia.
  - Hecho cuando: los tests muestran que el aviso acepta esperas de 0 a 120 y facilidades de 0 o de 1,30 a 3,00, que rechaza otros valores y que se sigue entregando; `OVERDUE` no aparece en el código y `mvn -f backend verify` pasa.

## Cobertura
- RF-1, 2: T1.1, T4.0
- RF-3: T4.0
- RF-4, 13, 14, 36: T1.2 (RF-36 también T1.3)
- RF-5, 6, 16, 17, 20, 37, 39, 40: T1.0
- RF-23: T1.0, T1.3
- RF-7, 34: T1.2, T3.0
- RF-8: T1.2
- RF-9: T1.0, T1.3, T3.0, T3.1
- RF-10, 11, 28, 31, 32: T3.1
- RF-12: T1.2, T3.0
- RF-15: T1.3, T3.1
- RF-19, 22, 26: T1.0, T1.3
- RF-27, 30: T1.3
- RF-29: T0.0, T2.0, T6.0
- RF-33: T3.0, T3.1
- RF-35: T1.0, T1.3, T3.1
