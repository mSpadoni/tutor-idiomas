# Tareas 002 — Mazos, ajustes, deshacer y significados en el servidor

Estado: aprobadas
Cada grupo se hace en orden y se aprueba entero. Dos grupos van en paralelo si ninguno depende del otro y el grupo 0 está aprobado.
Orden: 0 → 1 y 2 → 3 → 6. El 4 espera solo al 0. El 5 espera al 1.
Son más de 10 porque el usuario decidió no dividir la spec. Los nombres y las carpetas salen de `plan.md`. Los tests del backend van en `backend/src/test/java/com/mateo/tutor/`, con la carpeta de su módulo.

**Hasta T6.1, no se toca la base real ni `content/cards.json`.** Se trabaja con las bases de los tests, y la lista nueva se escribe en `content/cards-002.json`. Así la app actual se puede seguir usando, y las migraciones no llegan a la base real en desorden si el grupo 4 termina antes que el 3.

## Grupo 0: base común
- [ ] **T0.0. Copia de seguridad.** Un comando guarda la base y la lista del mazo, y otro las recupera. RF-3, 37
  - Archivos: `infra/backup.ps1`, `infra/restore.ps1`, `.gitignore` (agrega `backups/`) y `docs/explicaciones/postgresql-docker.md`.
  - Hecho cuando: la copia se recupera en otra base y cada tabla tiene la misma cantidad de filas; una copia que no se puede leer da error y no cuenta como hecha; con tres copias quedan las 2 más recientes; y recuperar pide confirmación antes de reemplazar algo.
- [ ] **T0.1. Lo que usan varios grupos.** El aviso `CardCorrected`, la clase `Deck` y las reglas nuevas en la skill. Base de RF-1, 2, 25 y 49
  - Archivos: `cards/CardCorrected`, `cards/domain/Deck`, sus tests y `.claude/skills/fechas-y-repasos/SKILL.md`.
  - Hecho cuando: los tests muestran que `CardCorrected` acepta el 0 después, pero rechaza valores imposibles, y que cada puesto de 1 a 2000 cae en su submazo; la skill no contradice a la spec; y `mvn -f backend verify` pasa.

## Grupo 1: el contenido, con submazos y significados
- [ ] **T1.0. Los submazos.** La tabla `deck` y el submazo de cada tarjeta. RF-1, 2
  - Archivos: `V5__decks_and_meanings.sql`, `DeckRepository` y su adaptador, `WordCardEntity`, `WordCardJpa`, `JpaCardRepository`, `CardContent`, `CardFileEntry`, `CardListValidator`, `InMemoryCardRepository`, sus tests y `docs/explicaciones/flyway.md`.
  - Hecho cuando: los tests muestran que hay 8 mazos y que la app no los puede cambiar; que las tarjetas guardadas quedan en su submazo sin perder progreso; y que un puesto mayor que 2000 sin mazo, o uno que lo contradice, no deja arrancar y dice cuál es.
- [ ] **T1.1. Los significados.** De 1 a 5 por palabra, cada uno con su frase. RF-32, 33, 35 a 37
  - Archivos: `V5__decks_and_meanings.sql`, `Meaning`, `CardContent`, `CardFileEntry`, `CardFileReader`, `CardListValidator`, `ImportCardsUseCase`, la persistencia de `card_meaning`, `SessionResponse`, `cards-sample.json`, `content/cards-002.json` (las 250 pasadas al formato nuevo), sus tests y `docs/explicaciones/jpa-hibernate.md`.
  - Hecho cuando: los tests muestran que sin significados, con 6, con dos iguales o con un dato que falta no arranca y dice en qué palabra y en cuál; que agregar, corregir o sacar uno conserva el progreso; y que las pantallas reciben los mismos campos que hoy, con todas las traducciones en un renglón. El contenido de las 250 sigue igual.

## Grupo 2: las reglas, sin base ni Spring
- [ ] **T2.0. La variación de las fechas.** RF-43, 44, 60
  - Archivos: `IntervalVariation`, `EvenLoadVariation`, `IntervalCalculator`, `ReviewSchedule`, `AnswerCardUseCase` (por ahora, sin variación), sus tests y `docs/explicaciones/patrones-de-diseno.md` (Strategy).
  - Hecho cuando: hay un test por cada fila de la tabla de RF-43 y por cada ejemplo de "Variación"; las cuatro condiciones de RF-60 se cumplen en todas las combinaciones probadas; y con el mismo azar, el resultado es siempre el mismo.
- [ ] **T2.1. Qué da cada mazo y en qué orden.** RF-4, 6, 12 a 17, 19 a 22, 61, 73
  - Archivos: `DeckCard`, `DayCard`, `StudyLimits`, `StudyBoard`, `DeckQueue` y sus tests. `SessionQueue` y `CardMixer` siguen hasta T3.0.
  - Hecho cuando: hay un test por cada ejemplo de "Límite de nuevas y mazos", "Límite de repasos" y "Falladas y paso de un mazo a otro"; y, para todas las cantidades probadas, los repasos entre una nueva y la siguiente varían como máximo en 1, también al subir un límite y al venir de otro mazo.
- [ ] **T2.2. Los números y el cambio de día.** RF-5, 7, 8, 18, 47, 71, 72
  - Archivos: `DeckNumbers`, `NextSession` y sus tests.
  - Hecho cuando: hay un test por cada ejemplo de "De un día al siguiente" que no depende de deshacer; las falladas pasan al principal y las nuevas no se acumulan; las suspendidas no cuentan; y el próximo repaso nunca es una fecha pasada.

## Grupo 3: el servidor
- [ ] **T3.0. Entrar a un mazo y responder.** Reemplaza la cola guardada por el cálculo. RF-3, 4, 14, 18 a 23, 30, 44, 45, 61, 71 a 73
  - Depende de: T1.1, T2.2.
  - Archivos: `V6__study_day.sql`, `ReviewSession`, `UndoStep`, `StudyStateLoader`, `StudyDeckUseCase`, `AnswerCardUseCase`, `GetDeckUseCase`, `ChangeNewLimitUseCase`, `ImportCardsUseCase`, `SessionView`, `SessionViewBuilder`, sus puertos, su persistencia, `StudyController`, los controllers actuales, `DeckNotFoundException`, sus tests y los repositorios en memoria. Salen `SessionQueue`, `CardMixer`, `DailyCards` y `OpenSessionUseCase`.
  - Hecho cuando: los tests muestran que:
    - una base de la 001 con progreso, historial y una sesión a medias conserva todo; lo ya hecho hoy sigue gastando el límite y las falladas siguen en rojo;
    - responder en un submazo descuenta del principal;
    - se puede seguir después de las 6:00 sin salir, y al volver a entrar empieza el día nuevo;
    - un pedido repetido se aplica una vez, no cambia la fecha sorteada y uno con versión vieja da 409;
    - una fallada que sale de la lista deja de estar en rojo;
    - los tests de la 001 que no cambian siguen pasando, y los de las pantallas, sin tocarlos.
- [ ] **T3.1. Los números de todos los mazos y los dos límites.** RF-1, 5 a 13
  - Archivos: `GetDecksUseCase`, `ChangeStudySettingsUseCase`, `GetStudySettingsUseCase`, `DecksController`, `StudySettingsController`, `NewLimitController`, `InvalidStudySettingsException`, sus respuestas y sus tests. Salen `ChangeNewLimitUseCase` y `GetNewLimitUseCase`.
  - Hecho cuando: los tests muestran los números de cada mazo antes y después de empezar el día; que consultarlos no guarda nada; que un límite no válido no cambia ninguno; que cambiarlos agrega o saca solo las de su tipo; y que con 4929 tarjetas responde en menos de 1 segundo.
- [ ] **T3.2. Suspender, posponer y reactivar.** RF-46 a 51, 62, 64
  - Archivos: `SetCardAsideUseCase`, `ReactivateCardUseCase`, `GetSuspendedCardsUseCase`, `SetAsideController`, `SuspendedCardsController`, `PostponeNotAllowedException`, `CardNotFoundException` y sus tests.
  - Hecho cuando: hay un test por cada ejemplo de "Suspender y posponer" que no depende de deshacer; reactivar borra el progreso con el usuario real de la app y publica `CardCorrected`; y desde una pestaña vieja no se cambia nada.
- [ ] **T3.3. Deshacer.** RF-24 a 28, 31
  - Archivos: `UndoUseCase`, `UndoController`, `ImportCardsUseCase` (cambio de submazo), sus tests y `UndoStepRepository`, si le falta algo.
  - Hecho cuando: hay un test por cada ejemplo de "Deshacer" y por los de los otros temas que lo usan; una secuencia larga de respuestas, suspensiones y cambios de límite, deshecha entera, deja todo como al principio; deshacer la primera respuesta de una nueva funciona con el usuario real de la app; un pedido repetido o atrasado no deshace dos veces; y una tarjeta oculta se saltea y se informa.

## Grupo 4: `progress`, el historial
- [ ] **T4.0. Guardar anulaciones y reinicios.** En la misma tabla que las respuestas. RF-25, 49
  - Archivos: `V7__history_corrections.sql`, `progress/`, sus tests y `docs/explicaciones/spring-modulith.md`.
  - Hecho cuando: los tests muestran que cada tipo de `CardCorrected` agrega una fila con sus datos de antes y de después; que el mismo aviso dos veces crea una sola; que una respuesta con nivel 0 después se sigue rechazando; que los registros viejos quedan iguales; y que la app no puede cambiar ni borrar filas.

## Grupo 5: las 250 palabras
- [ ] **T5.0. Revisar los significados.** Se hace en 5 tandas de 50, y cada una se puede controlar aparte. RF-34, 37
  - Depende de: T1.1.
  - Archivos: `content/cards-002.json` (no se sube a Git; se trabaja en la carpeta principal, no en una copia) y `CardContentTest`.
  - Hecho cuando: el test confirma que las 250 cumplen el formato, conservan los significados que tenían y tienen anotado lo que quedó afuera y por qué; "in", "on" y "at" tienen uno que no es de lugar; cada significado se comprobó en el diccionario anotado; las frases son propias; y `git status` no muestra el archivo.

## Grupo 6: integración
- [ ] **T6.0. Unir y probar todo.** Todos los RF, y RF-29
  - Depende de: T3.3, T4.0, T5.0.
  - Archivos: las descripciones y los ejemplos de Swagger en los controllers, un test del recorrido completo, `docs/explicaciones/` y las correcciones que aparezcan.
  - Hecho cuando: pasan los comandos de verificación de `AGENTS.md`; Swagger muestra cada función en español y se puede ejecutar; y, sobre una base de prueba recuperada de una copia de la real, no se perdió nada y se hicieron las demos de la spec, menos la del cambio de día. Las pantallas se probaron en 375 px y escritorio.
- [ ] **T6.1. Actualizar la app real.** RF-3, 37
  - Archivos: ninguno del repositorio. Reemplaza `content/cards.json` por `content/cards-002.json`.
  - Hecho cuando: el usuario dio el visto bueno para empezar; hay una copia hecha en el momento; después de actualizar, la cantidad de progresos y de registros es la misma y las fechas no cambiaron; y el usuario hizo la demo del cambio de día.

## Cobertura
- RF-1, 2: T0.1, T1.0, T3.1
- RF-3: T0.0, T3.0, T6.1
- RF-4, 6, 12 a 17, 19 a 22, 61, 73: T2.1 (también T3.0 y T3.1)
- RF-5, 7, 8, 18, 47, 71, 72: T2.2 (también T3.0 a T3.2)
- RF-9 a 11: T3.1
- RF-23, 30, 45: T3.0
- RF-24, 26 a 28, 31: T3.3
- RF-25: T3.3, T4.0
- RF-29: T6.0
- RF-32, 33, 35, 36: T1.1
- RF-34: T5.0
- RF-37: T0.0, T1.1, T5.0, T6.1
- RF-43, 44, 60: T2.0
- RF-46, 48, 50, 51, 62, 64: T3.2
- RF-49: T3.2, T4.0
