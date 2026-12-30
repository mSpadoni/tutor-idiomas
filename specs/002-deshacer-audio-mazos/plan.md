# Plan 002 — Mazos, ajustes, deshacer y significados en el servidor

Estado: aprobado

## Resumen
Hoy la sesión guarda una cola de tarjetas ya armada. Con ocho mazos habría que mantener ocho colas iguales entre sí. En su lugar, la base guarda **qué pasó hoy con cada tarjeta**, y lo que muestra cada mazo se calcula a partir de eso con funciones puras. Deshacer es devolver una tarjeta a los datos que tenía antes. Las pantallas actuales siguen usando la misma API.

```
pedido ─► caso de uso ─► lee tarjetas, lo que pasó hoy y límites
                              │
                              ▼
                         StudyBoard (reglas puras) ─► qué da cada mazo y sus números
                              │
             guarda el paso y la tarjeta ─► avisa a progress (historial)
```

No hay módulos ni dependencias nuevas. Cambia la API pública entre módulos: hay un aviso nuevo. `CardReviewed` queda igual.

## Archivos y responsabilidades

### `cards/domain/`: las reglas, sin Spring ni base
- `Deck` (nuevo): un mazo, con su nombre, su orden y los puestos que incluye. Se lee de la base. RF-1, 2
- `DeckCard` (nuevo): una tarjeta con su submazo y si está oculta, suspendida o pospuesta. RF-2, 47, 50
- `DayCard` (nuevo): cómo se respondió hoy una tarjeta y si quedó en rojo. RF-19, 20, 71
- `ReviewSession` (cambia): el día, la versión, el último pedido aplicado y sus `DayCard`. RF-23, 28, 45
- `StudyLimits` (nuevo): los dos límites y su control de 1 a 999. RF-9, 10
- `StudyBoard` (nuevo): qué nuevas, falladas y repasos da cada mazo. RF-4, 5, 6, 12 a 15, 17
- `DeckQueue` (nuevo, reemplaza a `SessionQueue`): en qué orden van. RF-16, 21, 22, 73
- `CardMixer` (cambia): ordena por fecha, submazo y puesto. El reparto de las nuevas pasa a `DeckQueue`. RF-14, 15
- `DeckNumbers` (nuevo): total, cantidades, porcentajes, días que faltan y resumen al terminar. RF-5, 7, 8, 18, 47
- `NextSession` (nuevo): arma la sesión de un día a partir de la anterior. RF-71, 72
- `UndoStep` (nuevo): algo que hizo el usuario, con la tarjeta o los límites como estaban antes. RF-24, 26, 31
- `ReviewSchedule` (cambia): recibe quién elige la espera definitiva, y acertar una repetición la programa para mañana. RF-44, 71
- `IntervalCalculator` (cambia): "Ya la sé" da al menos 1 día más que antes. RF-43
- `IntervalVariation` (nuevo, interfaz) y `EvenLoadVariation` (nueva): el rango, las chances y el sorteo. RF-43, 60
- `CardContent` (cambia) y `Meaning` (nuevo): la palabra y sus significados. RF-32, 33

### `cards/application/`: los pasos de cada acción
- `StudyDeckUseCase` (reemplaza a `OpenSessionUseCase`): entra a un mazo; si hace falta, empieza el día. RF-4, 22, 23, 71 a 73
- `AnswerCardUseCase` (cambia): responde en un mazo y guarda el paso. RF-19 a 21, 44, 45
- `SetCardAsideUseCase` (nuevo): suspende o pospone. RF-46, 50, 51, 62
- `ReactivateCardUseCase` y `GetSuspendedCardsUseCase` (nuevos). RF-48, 49, 64
- `UndoUseCase` (nuevo). RF-24 a 28, 31
- `GetDecksUseCase` (nuevo): los números de todos los mazos. `GetDeckUseCase` queda para la pantalla actual y usa lo mismo. RF-5 a 8, 30
- `ChangeStudySettingsUseCase` y `GetStudySettingsUseCase` (reemplazan a los dos del límite de nuevas). RF-9 a 12
- `StudyStateLoader` (nuevo, reemplaza a `DailyCards`): junta tarjetas, sesión y límites, y entrega el `StudyBoard`.
- `SessionViewBuilder` y `SessionView` (cambian): lo que se muestra de un mazo. RF-18, 30
- `ImportCardsUseCase` y `CardListValidator` (cambian): el formato con significados y el submazo. RF-2, 35, 36
- `port/`: cambian `CardRepository`, `SessionRepository` y `StudySettingsRepository`; se suman `DeckRepository` y `UndoStepRepository`.

### `cards/adapter/`: la conexión con el exterior
- `in/web/`: `DecksController`, `StudyController`, `SetAsideController`, `SuspendedCardsController`, `UndoController` y `StudySettingsController`, con sus pedidos y respuestas. Siguen los controllers actuales. RF-29, 30
- `in/file/`: `CardFileEntry` y `CardFileReader` leen el formato nuevo. RF-33 a 35
- `out/persistence/`: las tablas nuevas.

### `cards/`, a la vista de los demás módulos, y `cards/errors/`
- `CardCorrected` (nuevo): se anuló una respuesta, se reinició una tarjeta o se anuló un reinicio, con los datos de antes y de después. RF-25, 49
- `DeckNotFoundException` y `CardNotFoundException` (404), `PostponeNotAllowedException` (409) e `InvalidStudySettingsException` (400, reemplaza a `InvalidNewLimitException`).

### `progress/`
- `ReviewRecorder` y `ReviewRecord` (cambian): guardan también las anulaciones y los reinicios, en la misma tabla. RF-25, 49

### Lo demás
- `content/cards.json` (fuera de Git) y `cards-sample.json`: formato nuevo. RF-34, 37
- `infra/backup.ps1` y `infra/restore.ps1` (nuevos): el primero guarda en `backups/` (fuera de Git) la base, con `pg_dump`, y `content/cards.json`, con la fecha en el nombre, comprueba que la copia se pueda leer y deja las 2 más recientes. El segundo recupera una copia y pide confirmación antes de reemplazar algo.
- `frontend/`: sin cambios de código. Se vuelve a probar. RF-30

## Datos
Tres migraciones nuevas. V1 a V4 no se tocan. En total quedan nueve tablas propias, más la de avisos de Spring Modulith.

**V5 — contenido y submazos**
- `deck` (nueva): número, nombre, orden, y primer y último puesto. La migración carga 8 filas: 0 es el principal y del 1 al 7, los submazos. El 0, el 6 y el 7 no tienen puestos. La app solo puede leerla: en esta spec no se crean ni se cambian mazos. RF-1, 2
- `word_card`: suma `deck_id`, que apunta a `deck` y no puede ser 0: el principal reúne las de todos y no tiene tarjetas propias. Para las que ya están, se calcula por puesto. Pierde `meaning`, `example_en` y `example_es`.
- `card_meaning` (nueva): `card_id`, que apunta a `word_card`, lugar (1 a 5), traducción, frase, traducción de la frase y pronunciación, si es distinta. Lo que había pasa a ser el primer significado hasta que se carga la lista nueva.

**V6 — el día de estudio** (toda columna que nombra un mazo apunta a `deck`)
- `word_card`: suma `suspended` y `postponed`, en falso. `hidden` ya existe. RF-47, 50
- `study_settings`: suma `reviews_per_day`, de 1 a 999, que empieza en 999.
- `review_session`: `last_answer_id` pasa a llamarse `last_request_id` y vale para cualquier pedido. Pierde `finished`, que se deduce.
- `day_card` (reemplaza a `session_card`): sesión, tarjeta y estos datos:
  - `answered_as`: `NEW`, `REVIEW`, `FAILED` (era una fallada de otro día) o vacío. Es la primera respuesta del día y dice qué límite gastó.
  - `failed_in`: el mazo donde espera, en rojo, o vacío. `failed_at`: cuándo falló, para ordenar las de otro día.
  - `returns_after`: cuántas respuestas tiene que haber en ese mazo para que vuelva. Vacío si la fallada viene de otro día o cambió de submazo: esas van primero. El 0 es distinto de vacío.
- `undo_step` (nueva): id, que también da el orden; día para el que cuenta, tipo, mazo (vacío si es una reactivación o un cambio de límites), tarjeta (vacía si es un cambio de límites) y los datos de antes: el progreso, el `day_card`, `suspended` y `postponed` de la tarjeta, o los dos límites. Un CHECK controla que cada tipo tenga los suyos. Al deshacer se borra la fila. Al empezar una sesión se borran las de días anteriores.
- **Paso de los datos.** Solo la última sesión pasa a `day_card`, como del principal. RF-3
  - Las que ya se respondieron, con `answered_as` según `is_new`. Así el límite de hoy sigue gastado.
  - Las falladas sin acertar, además, con `failed_in` = principal, `failed_at` en el orden que tenían y `returns_after` = cuántas tenían delante, hasta 5.
  - Las que faltaba responder no pasan: se calculan.
  - De las sesiones anteriores queda su fila en `review_session`. Sus respuestas ya están en el historial.

**V7 — historial**
- `review_record`: suma los tipos `ANSWER_UNDONE`, `CARD_RESET` y `RESET_UNDONE`. En esos tres, el nivel, la espera y la facilidad de después pueden ser 0, porque la tarjeta puede volver a ser nueva. En las respuestas siguen los controles de siempre.
- Una anulación se refiere a la última respuesta de esa tarjeta que siga en pie, y un reinicio anulado, a su último reinicio: por eso no se guarda cuál es.
- La app sigue sin poder cambiar ni borrar filas.

**Permisos de `tutor_app`.** Las migraciones los dan tabla por tabla:

| Tabla | Leer | Agregar | Cambiar | Borrar |
|---|---|---|---|---|
| `deck` | sí | no | no | no |
| `card_meaning`, `day_card`, `undo_step` | sí | sí | sí | sí |
| `card_progress` | sí | sí | sí | sí (nuevo) |
| `review_record` | sí | sí | no | no |

Borrar una fila de `card_progress` es la forma de volver a "nueva", al deshacer la primera respuesta y al reactivar. No se pierde ningún repaso: siguen en el historial, que no se puede borrar.

**Claves primarias.** Toda tabla tiene la suya. Cuando son dos columnas, lo que no se repite es la combinación.

| Tabla | Clave primaria | Qué impide |
|---|---|---|
| `deck` | `id` | Dos mazos con el mismo número |
| `word_card` | `id` (y `word` no se repite) | Dos tarjetas de la misma palabra |
| `card_meaning` | `card_id` + `position` | Dos significados en el mismo lugar de una tarjeta |
| `card_progress` | `card_id` | Dos progresos para una tarjeta |
| `study_settings` | `id`, siempre 1 | Más de una fila de ajustes |
| `review_session` | `id` (y `started_on` no se repite) | Dos sesiones en un día |
| `day_card` | `session_id` + `card_id` | Contar dos veces una tarjeta el mismo día |
| `undo_step` | `id` | Dos pasos con el mismo orden |
| `review_record` | `review_id` | Repetir un registro |

**Normalización.** Las tablas nuevas y las que cambian están en tercera forma normal: cada dato depende de toda la clave y de ningún otro dato. No se guarda lo que se puede calcular: cuántas se hicieron, el orden, la tarjeta actual, si una fallada es de otro día ni si la sesión terminó.

Queda una repetición, a propósito: hasta el puesto 2000, `deck_id` se puede deducir del puesto. Se guarda porque de ahí en adelante no, y `CardListValidator` rechaza la lista si los dos se contradicen.

## Lógica principal

### Qué da cada mazo (`StudyBoard`)
```
disponible(tarjeta) = no oculta, no suspendida, no pospuesta, sin responder hoy y sin estar en rojo
nuevas(mazo)
  hechas  = day_card con answered_as = NEW, de ese mazo        (también ocultas y suspendidas)
  las disponibles sin ver, por submazo y puesto, hasta máximo(0, límite de nuevas - hechas)
repasos(mazo)
  lugares = máximo(0, límite de repasos - hechos hoy en todos los mazos)
  las disponibles con fecha <= día de la sesión, por fecha, submazo y puesto, hasta esos lugares
falladas(mazo) = las que tienen failed_in = mazo
```
El principal incluye las de todos los submazos: por eso no necesita reglas propias.

### En qué orden van (`DeckQueue`)
```
N, R = nuevas y repasos que faltan hoy en ese mazo
c    = repasos respondidos en ese mazo desde la última nueva respondida en él
próxima: nueva si todavía no se respondió ninguna en ese mazo, o si c >= (c + R) / (N + 1) (división entera)
         si no, repaso; si de un grupo no queda ninguna, la del otro
después se meten las falladas: las de otro día, primeras, desde la que falló antes;
las demás, en mínimo(returns_after - respuestas del mazo, tamaño)
la tarjeta actual es la primera
```
- Reparte siempre lo que falta. Por eso, si se sube un límite o se viene de otro mazo, las nuevas no salen todas juntas. RF-16
- `c` sale de `undo_step`: qué se respondió y si la tarjeta era nueva. No hace falta guardar el orden. Al responder, el resto no cambia de lugar.
- Si se responde en otro mazo o cambia un límite, puede tocar otra tarjeta. RF-22

### Empezar el día (`NextSession`)
```
siguiente(anterior, día)
  falladas = todas las que seguían en rojo -> failed_in = principal, returns_after vacío
  postponed = no, en todas las tarjetas
  lo demás empieza vacío; los límites son los de la configuración
```
- Se calcula al entrar a un mazo, no a las 6:00: así entra también lo que se deshizo antes de empezar. Los números la usan igual, pero sin guardarla. RF-23, 26
- Los días sin sesión no hacen nada: la próxima se arma desde la última que hubo. RF-71

### Responder, suspender, posponer y reactivar
```
siempre:   reservar la configuración (un pedido a la vez)
           si es el último pedido de la sesión -> devolver cómo está todo, sin aplicar nada
           comprobar la versión -> si no, 409
           guardar el paso, con la tarjeta como estaba antes; subir la versión
con un mazo (responder, suspender, posponer): además, que sea la última sesión y que acepte respuestas -> si no, 409
responder: comprobar que sea la tarjeta actual -> si no, 409
           aplicar ReviewSchedule; anotar answered_as si es la primera del día
           OTRA VEZ -> failed_in = mazo, returns_after = respuestas del mazo + 5, contando esta
                       failed_at = ahora, solo si no estaba en rojo
           BIEN     -> sale del rojo
suspender / posponer: si ya no es la actual, no cambia nada. Posponer una fallada -> 409
           suspender una fallada también la saca del rojo
reactivar: si no está suspendida, no cambia nada
           suspended = no; borrar el progreso; avisar CardCorrected
           postponed = sí, si hay una sesión que todavía acepta respuestas, la de hoy o la de ayer
           el paso cuenta para hoy
```
- Las respuestas de un mazo se cuentan en `undo_step`: como al deshacer se borra la fila, las anuladas no cuentan. RF-21
- Todos los pedidos que cambian algo llevan la versión. Así, un reintento atrasado se rechaza aunque ya no sea el último. RF-28, 45, 46
- **Reactivar cuenta siempre para el día en que se hace**, aunque ayer haya quedado algo sin terminar: así se puede deshacer durante la sesión de hoy. RF-64

### Deshacer
```
se puede deshacer un paso si no empezó una sesión posterior a su día y hoy <= su día + 1
tomar el último que cumpla
  si su tarjeta está oculta -> saltearlo, sin borrarlo, anotarlo y seguir con el anterior
  si no hay ninguno         -> informar "no queda nada", sin cambios
devolver los datos de antes, borrar ese paso y subir la versión
avisar CardCorrected, si era una respuesta o una reactivación
```
- Si el paso es un cambio de límites, no hay tarjeta: se devuelven los dos valores.
- Cambiar los límites también es un paso. Entonces, al llegar a una respuesta, todo lo posterior ya se deshizo: los datos y los límites están como antes de darla, y la cuenta da otra vez esa tarjeta como actual, sin guardarla. RF-24, 31

### Próximo repaso de un mazo (`DeckNumbers`)
Es mañana si quedaron pendientes fuera del límite, si hay pospuestas o si la fecha más cercana ya pasó, como la de una fallada que está en el principal. Si no, es la fecha más cercana de sus tarjetas, sin las ocultas ni las suspendidas. RF-18

### Variación de la espera (`EvenLoadVariation`)
```
margen, en milésimas de día y con enteros: 1000 + 15 % del tramo 2,5 a 7 + 10 % del de 7 a 20 + 5 % desde 20
rango   = espera ± margen, redondeado; mínimo, la anterior + 1 (si el atraso no la acortó); máximo, 120
chance de un día = cercanía / (tarjetas de ese día + 1)²
cercanía = de 3, para el primer día del rango, a 2, para el último
elegir(chances, azar)    azar: número de 0 a 1, que llega como parámetro
```
La cercanía cambia la chance hasta 1,5 veces, y tener el doble de tarjetas la baja 2,25 veces o más: por eso gana siempre la carga. Se comprobó la tabla de RF-43 y ese mínimo con cálculos sueltos; falta llevarlos a tests.

## API
Los mazos se nombran por número: 0 es el principal y del 1 al 7, los submazos.

| Pedido | Qué hace | RF |
|---|---|---|
| `GET /api/decks` | Números de todos los mazos | 1, 5 a 8, 47 |
| `POST /api/decks/{deck}/study` | Entra a un mazo | 4, 22, 23 |
| `POST /api/review-sessions/{id}/answers` | Responde. Suma `deck`; si falta, es el principal | 19 a 21, 45 |
| `POST /api/review-sessions/{id}/cards/{cardId}/suspension` y `/postponement` | Con `{ actionId, version, deck }` | 46, 50, 62 |
| `GET /api/suspended-cards` | Lista de suspendidas y la versión actual | 48 |
| `POST /api/suspended-cards/{cardId}/reactivation` | Con `{ actionId, version }` | 48, 49 |
| `POST /api/undo` | Con `{ undoId, version, deck }`. Dice qué deshizo, en qué mazo y qué salteó | 24 a 28, 31 |
| `GET` y `PUT /api/settings/study` | `{ newCardsPerDay, reviewsPerDay }` | 9, 10 |

- **Siguen iguales para las pantallas:** `GET /api/deck`, `POST /api/review-sessions` y `/api/settings/new-cards-limit`. En la tarjeta, `meaning` junta las traducciones, y `ipa` y los ejemplos son los del primer significado. Se suma `meanings`, que las pantallas ignoran. RF-30
- **La página de prueba es Swagger**, que ya está en el proyecto. Se completan los nombres, las descripciones y los ejemplos en español. RF-29

## Conexión con lo que ya existe
- **Antes de actualizar la base real** se corre `infra/backup.ps1`. Las migraciones se prueban primero sobre otra base, recuperada de esa copia. RF-3, 37
- **La lista vieja no se puede leer con esta versión**: el archivo pasa al formato nuevo en la misma tarea que cambia el lector.
- **`progress`** sigue sin leer tablas de `cards`: recibe todo en los avisos.
- **La skill `fechas-y-repasos`** se actualiza en la primera tarea: hoy contradice la variación, el mínimo de "Ya la sé" y el paso de las falladas.
- **Al cargar la lista**, una tarjeta que se oculta deja de estar en rojo. RF-61
- **Si una tarjeta cambia de submazo**, `day_card` y `undo_step` cambian el submazo viejo por el nuevo, también en los datos de antes. Si estaba en rojo ahí, `returns_after` queda vacío y aparece primera en el nuevo.

## Decisiones técnicas
- **Claves primarias de dos columnas donde la fila no existe sola**, como un significado, en lugar de agregarles un `id` propio, porque la base ya impide el duplicado y nadie más apunta a esas filas.
- **Tabla `deck`**, en lugar de un enum en el código, porque la base controla que ninguna tarjeta apunte a un mazo que no existe, y más adelante se pueden agregar o renombrar sin cambiar las reglas. Lo pidió el usuario. Qué da cada mazo hoy no se guarda: se calcula.
- **Guardar qué pasó con cada tarjeta y calcular los mazos**, en lugar de guardar ocho colas, porque responder en un mazo cambia dos o más y habría que mantenerlas iguales. Tampoco se guardan el orden ni la tarjeta actual: salen de la misma cuenta.
- **Leer todas las tarjetas, solo con sus números, en cada pedido**, en lugar de una consulta por cada dato, porque las reglas quedan en un solo lugar y se prueban sin base. Son 4929 filas chicas. Si no llega a 1 segundo, se pasan a SQL solo los conteos.
- **Guardar la tarjeta de antes en cada paso**, en lugar de recalcularla hacia atrás, porque el sorteo y los redondeos no se pueden invertir.
- **Columnas para esos datos**, en lugar de un JSON, porque la base puede controlar los valores.
- **Reservar siempre la misma fila antes de cambiar algo**, en lugar de una reserva por mazo, porque hay un solo usuario y evita que dos pedidos se esperen entre sí. La 001 ya lo hace al abrir la sesión.
- **Patrón Strategy para la variación**: `IntervalVariation` es la interfaz y los tests usan una que no mueve nada. Lo pidió el usuario. Imita la idea de Anki, con fórmula de chances y código propios.
- **Anulaciones y reinicios en `review_record`**, en lugar de una tabla aparte, porque también tienen un antes y un después, y así el historial se lee de corrido. Lo propuso el usuario. El costo es que los controles de la base dependen del tipo.
- **Tres columnas, `hidden`, `suspended` y `postponed`, en `word_card`**, en lugar de una sola de estado, porque pueden darse a la vez: una suspendida que sale de la lista y vuelve sigue suspendida. Lo decidió el usuario. Van en `word_card` y no en `card_progress` porque una nueva no tiene progreso, y también se puede suspender.
- **Reactivar con el día empezado marca `postponed`**, en lugar de una columna propia, porque el efecto es el mismo: hoy no aparece y mañana sí. Ese día, el próximo repaso del mazo se informa para mañana.
- **El último pedido y la versión en la sesión**, en lugar de guardar todos los pedidos: el primero reconoce un reintento inmediato y la segunda rechaza uno atrasado. La 001 ya lo hace así.
- **El cambio de límites se deshace como un paso más**, en lugar de guardar la tarjeta actual o de aceptar que aparezca otra. Lo propuso el usuario.
- **Pasos guardados en la base**, en lugar de en la memoria del servidor o en la pantalla, porque se tiene que poder deshacer después de salir, recargar o reiniciar.
- **Swagger como página de prueba**, en lugar de una pantalla propia, porque ya está y las pantallas se hacen una sola vez, en la 003.
- **Notas sobre las clases que se dejan afuera, solo en el archivo**, en lugar de guardarlas en la base, porque la app no las usa. RF-34

## Estrategia de tests
- **Reglas, sin Spring ni base:** cada ejemplo con números de "Casos límite" es un test, con la fecha y el azar fijos. RF-4 a 8, 12 a 22, 43, 44, 47, 60, 61, 71 a 73
- **Orden calculado:** el reparto varía como máximo en 1, también después de subir un límite y al venir de otro mazo; no cambia al ir respondiendo y vuelve atrás al deshacer. RF-16, 22, 24
- **Permisos:** deshacer la primera respuesta y reactivar, con el usuario real de la app. RF-24, 49
- **Límites y deshacer:** subirlos o bajarlos entre respuestas y deshacer todo vuelve exactamente al principio. RF-24, 31
- **Copia:** se recupera en otra base y tiene las mismas filas.
- **Reintentos atrasados:** un deshacer y un suspender que llegan después de otro pedido. RF-28, 46
- **Chances del sorteo:** las cuatro condiciones de RF-60, probadas sobre muchas combinaciones de tarjetas por día y no sobre un resultado al azar.
- **Pasos, con repositorios en memoria:** pasar las 6:00, deshacer varias veces, pedidos repetidos, dos pestañas, suspender, reactivar y cambiar límites. RF-9 a 12, 23 a 28, 31, 46 a 51, 62, 64
- **API y base, con PostgreSQL real:** cada endpoint con su caso correcto y sus errores, y las migraciones sobre una base de la 001 con progreso y una sesión abierta. RF-1 a 3, 10, 25, 29, 32, 33, 35 a 37, 45
- **Velocidad:** los números de todos los mazos con 4929 tarjetas, en menos de 1 segundo.
- **Pantallas:** sus tests actuales sin cambios, y una prueba a mano en 375 px y escritorio. RF-30
- **Contenido, solo en esta PC:** las 250 cumplen el formato y tienen anotado lo que quedó afuera. Que cada significado esté en el diccionario se revisa palabra por palabra. RF-33, 34, 37
- **A mano, desde Swagger:** las demos de la spec, incluida la del cambio de día.
- El acceso a datos de otro usuario no se prueba: sigue la excepción de la 001, porque no hay login.

## Cobertura
- RF-1, 2: `Deck`, `DeckRepository`, `DeckCard`, V5 y `CardListValidator`.
- RF-3, 37: V5 a V7, con sus tests, y la copia previa.
- RF-4, 6, 13 a 17: `StudyBoard`, `CardMixer` y `DeckQueue`.
- RF-5, 7, 8, 18, 47: `StudyBoard`, `DeckNumbers` y `GetDecksUseCase`.
- RF-9 a 12: `StudyLimits` y `ChangeStudySettingsUseCase`.
- RF-19 a 22, 61: `DayCard`, `DeckQueue` y `AnswerCardUseCase`.
- RF-23, 71 a 73: `NextSession`, `StudyDeckUseCase` y `DeckQueue`.
- RF-24 a 28, 31: `UndoStep`, `UndoUseCase`, `CardCorrected` y `ReviewRecorder`.
- RF-29: Swagger. RF-30: los endpoints actuales.
- RF-32, 33, 35, 36: `CardContent`, `Meaning`, el lector, el validador y la importación. RF-34: revisión de las 250.
- RF-43 a 45, 60: `IntervalVariation`, `EvenLoadVariation`, `ReviewSchedule` y el último pedido de la sesión.
- RF-46, 50, 51, 62: `SetCardAsideUseCase`. RF-48, 49, 64: `ReactivateCardUseCase` y `GetSuspendedCardsUseCase`.
