# Plan 001 — Repaso de tarjetas

Estado: aprobado

## Resumen
La **pantalla** (React) muestra la tarjeta y avisa qué botón tocaste. El **servidor** (Spring Boot) decide si sube o baja de nivel y cuándo vuelve. La **base** (PostgreSQL) guarda las tarjetas, el progreso, la sesión y el historial.

```
React  ──"house, Bien"──►  cards  ──guarda──►  tarjetas, progreso y sesión
                             │
                             └─ avisa con CardReviewed ─►  progress  ──guarda──►  historial
```

## Antes de programar
- **Instalar:** JDK 25 (Java) y Maven, que baja las librerías y ejecuta los tests, como `npm`. Docker y Node ya están.
- **Librerías del servidor:** Spring Boot 4 (API, base de datos, validación y Flyway), Spring Modulith 2 (límites entre módulos y eventos), springdoc (Swagger), Testcontainers (tests con una base real) y Checkstyle (estilo del código).
- **Librerías de la pantalla:** Vite, TypeScript, React Router, ESLint, Vitest y Testing Library.
- La primera tarea elige versiones compatibles entre sí.

## Archivos y responsabilidades

### Base común
```
infra/
└── docker-compose.yml        levanta PostgreSQL y crea sus dos usuarios
backend/
├── pom.xml                   librerías y Checkstyle (como package.json)
└── src/main/
    ├── resources/
    │   ├── application.yml       zona horaria, base y ruta de las tarjetas
    │   ├── cards-sample.json     10 tarjetas de muestra
    │   └── db/migration/         crean las tablas, en orden
    │       ├── V1__event_publication.sql   avisos pendientes de entregar
    │       ├── V2__cards.sql               tablas de cards
    │       ├── V3__progress.sql            tabla del historial
    │       └── V4__hidden_cards.sql        marca las palabras ocultas. RF-42
    └── java/com/mateo/tutor/shared/
        ├── StudyDay          dice qué día es, contando desde las 6:00
        ├── ClockConfig       el reloj, que en los tests se puede fijar
        ├── ApiErrorHandler   único manejador: convierte cada error en su respuesta
        └── errors/           BASES COMUNES: Java puro, sin Spring ni códigos HTTP
            ├── InvalidDataException   un dato no se acepta    -> 400
            ├── NotFoundException      algo no existe          -> 404
            └── ConflictException      ahora no se puede hacer -> 409
```
- Las tres bases son abstractas y heredan de `RuntimeException`. Reciben un solo dato: el mensaje para el usuario. El código HTTP lo pone `ApiErrorHandler`, que atiende a cada base y, con ella, a todos sus herederos.
- La base tiene dos usuarios: uno crea las tablas y el otro, el de la app, solo lee y escribe datos.
- La app se abre solo desde esta PC (`127.0.0.1`), porque todavía no hay login.

### `cards`: las tarjetas y sus reglas (hexagonal)
```
cards/
├── CardReviewed          aviso "se repasó esta tarjeta". RF-29
├── ReviewType            AGAIN, GOOD o KNOWN
├── domain/               LAS REGLAS: Java puro, sin Spring ni base
│   ├── Card              nivel, espera, facilidad, próxima fecha y fallo
│   ├── Level             nueva, vista 1 a 5, aprendida
│   ├── ReviewSchedule    qué le hace cada botón a la tarjeta.
│   │                     RF-16, 20, 22, 26, 35, 37, 39, 40
│   ├── IntervalCalculator  cuántos días de espera, también con atraso. RF-17, 23, 26
│   ├── SessionQueue      qué falta, repeticiones y contador. RF-9, 19, 22, 42
│   └── CardMixer         ordena las tarjetas y reparte las nuevas. RF-5, 6
├── application/          LOS PASOS de cada acción
│   ├── GetDeckUseCase          datos de la pantalla inicial. RF-12
│   ├── OpenSessionUseCase      empieza o retoma. RF-4, 13, 14, 36
│   ├── AnswerCardUseCase       procesa una respuesta. RF-15, 27, 30, 36
│   ├── ChangeNewLimitUseCase   cambia las nuevas por día. RF-7, 8
│   ├── GetNewLimitUseCase      dice cuántas nuevas se ven por día. RF-7
│   ├── DailyCards              elige las tarjetas de un día; lo usan el mazo y la sesión. RF-4
│   ├── SessionViewBuilder      arma lo que se muestra de una sesión. RF-15
│   ├── ImportCardsUseCase      deja el mazo igual que la lista. RF-1, 2, 41 a 43, 47
│   ├── CardListValidator       busca los errores de la lista. RF-49
│   └── port/                   lo que necesita de afuera (interfaces)
├── adapter/              LA CONEXIÓN con el exterior
│   ├── in/web/           recibe los pedidos de React; documentado en Swagger
│   ├── in/file/          lee el archivo de tarjetas al iniciar; CardFileEntry es una
│   │                     tarjeta tal como está escrita en él
│   └── out/persistence/  lee y escribe en la base
└── errors/               LOS ERRORES de cards, con su mensaje. Java puro
    ├── InvalidNewLimitException    hereda de InvalidDataException. RF-34
    ├── SessionNotFoundException    hereda de NotFoundException
    ├── OutdatedSessionException    hereda de ConflictException
    └── KnownNotAllowedException    hereda de ConflictException. RF-35
```
- `cards` no tiene manejador propio: lo atiende el de `shared`. `domain/` y `application/` pueden lanzar estos errores, porque no dependen de Spring.

### `progress`: el historial (MVC + CQRS)
```
progress/
├── command/ReviewRecorder    escucha CardReviewed y agrega una fila. RF-29
└── model/ReviewRecord        una fila del historial, y su repositorio
```
Las consultas y la pantalla de progreso llegan en otra spec.

### `frontend/src/`
```
pages/
├── DeckPage          mazo, contador, límite y "Empezar". RF-7, 12, 34
└── ReviewPage        el repaso y el resumen final. RF-10, 11, 15, 31 a 33
components/
├── CardFace          frente y dorso. RF-10, 11
├── AnswerButtons     Otra vez · Bien · Ya la sé. RF-11, 28, 35
├── SessionCounter    azul, rojo y verde, con su texto. RF-9
├── NewLimitForm      nuevas por día. RF-7, 34
└── ErrorNotice       error y "Reintentar". RF-31, 33
services/
├── reviewApi         los fetch al servidor y sus tipos
└── formatReviewDate  escribe la fecha del próximo repaso en español. RF-12, 15
```

## Datos
- **`word_card`:** puesto, palabra, IPA, significado, frase, traducción, diccionario consultado y si está oculta (`hidden`).
- **`card_progress`:** nivel, espera, facilidad, próxima fecha, fallo sin recuperar y día en que se vio por primera vez. Si una tarjeta no tiene fila, es nueva.
- **`review_session`:** el día en que empezó, si terminó, su versión y la última respuesta recibida.
- **`session_card`:** el orden de las tarjetas, cuáles fallaste y cuáles terminaste.
- **`study_settings`:** nuevas por día, de 1 a 999.
- **`review_record`:** el historial, con el nivel, la espera y la facilidad antes y después de cada respuesta. La app puede agregar filas, pero no cambiarlas ni borrarlas.

El contenido y el progreso van en tablas separadas, así corregir una frase nunca toca tu avance.

## Lógica principal

### Las reglas, en pseudocódigo
```
facilidad inicial=2,50, mínima=1,30, máxima=3,00; espera máxima=120

responder(tarjeta, tipo, hoy, yaFallóEnEstaSesión)
  YA_LA_SÉ:  si hay fallo sin recuperar -> error
             espera = mínimo(120, (es nueva ? 1 : espera) * 3)
             facilidad = 3,00; nivel = aprendida
  yaFallóEnEstaSesión: no cambia nada (ya vuelve mañana) y termina acá
  NUEVA:     nivel = vista1; espera = 1; facilidad = 2,50
             falló = (tipo es OTRA_VEZ)
  BIEN:      espera = esperaAlAcertar(espera, facilidad, hoy - próxima)
             si no es aprendida -> nivel+1, máximo vista5
             falló = no
  OTRA_VEZ:  espera = 1; facilidad - 0,20, mínimo 1,30
             nivel = aprendida ? vista5 : nivel-1, mínimo vista1
             falló = sí
  siempre:   próxima = hoy + espera

esperaAlAcertar(espera, facilidad, díasDeAtraso)
  nueva = espera * facilidad
  si díasDeAtraso < 3 -> nueva = máximo(nueva, espera + 1)
  nueva = mínimo(nueva, 120)
  de 3 a 7 días -> nueva * 0,80;  8 o más -> nueva * 0,60
  redondear una sola vez, al final; nunca menos que 1

armarCola(pendientes, nuevas)
  la nueva i va después de i * pendientes / nuevas (división entera)

fallar(cola): sacar la primera e insertarla en min(5, tamaño)
```

### Qué pasa en cada acción
- **Entrar al repaso:** si hay sesión de hoy, sigue en la misma tarjeta. Si no, cierra la anterior y arma la cola. Las atrasadas no cambian hasta que las respondés.
- **Responder:** aplica la regla, con el atraso contado hasta el día en que empezó la sesión, mueve la cola, guarda todo junto y avisa a `progress`.
- **Pasar las 6:00 repasando:** la sesión sigue y cuenta para el día en que empezó, como máximo hasta el cambio de día siguiente. Al salir y volver, empieza la del día nuevo.
- **Cambiar las nuevas por día:** agrega o saca nuevas de la cola, reabre la sesión si había terminado y deja las falladas en su lugar.
- **Respuesta repetida:** cada una lleva un id (`answerId`). Si llega dos veces, se registra una sola.
- **App abierta en dos lugares:** la sesión tiene un número de versión. Si un lugar responde con una versión vieja, recibe 409 y se actualiza.

### API
- `GET /api/deck` → `{ name, counter, inProgress, nextReviewOn }`
- `POST /api/review-sessions` → abre o retoma, y devuelve una **sesión**.
- `POST /api/review-sessions/{id}/answers`, con `{ answerId, version, cardId, type }` → devuelve la **sesión** actualizada.
- `GET` y `PUT /api/settings/new-cards-limit` → `{ newCardsPerDay }`

```
sesión  = { id, version, finished, group, card, counter, reviewedCount, nextReviewOn }
card    = { id, word, ipa, meaning, exampleEn, exampleEs, canMarkKnown }
counter = { newCards, failed, toReview }
group   = NEW, FAILED o REVIEW
```

## Cambios en la lista del mazo

### Al arrancar
```
CardFileLoader (decide qué cargar; CardFileReader lee y traduce)
  si el archivo está  -> importCards(lista)
  si falta            -> importSampleIfDeckIsEmpty(muestra)      RF-47
  si no se puede leer -> error con la ruta y la causa            RF-49

importCards(lista)                          todo en una transacción
  si CardListValidator encuentra errores -> falla, sin tocar la base
  reservar la configuración, como al abrir una sesión
  ocultadas = replaceDeck(lista): agrega, corrige, vuelve a mostrar y oculta las que faltan
  cola = la de la última sesión, sin las ocultadas
  si la cola cambió -> guardar la sesión, con la versión siguiente

importSampleIfDeckIsEmpty(muestra)
  si hay alguna tarjeta guardada -> no hace nada
  si no -> importCards(muestra)
```
- **Lista vacía:** es una regla más de `CardListValidator`. Un archivo sin contenido, mal escrito o con una tarjeta `null` lo rechaza `CardFileReader`, con un mensaje en español. RF-49
- **Reserva:** el servidor puede recibir pedidos mientras carga la lista. Con ella, abrir una sesión en ese momento espera. RF-42
- **Repositorio:** `CardRepository` cambia `saveContents` por `replaceDeck`, que devuelve los ids de las que ocultó en esa carga, y suma `isDeckEmpty`.
- **Una tarea por clase:** `CardFileLoader` decide qué cargar, `CardFileReader` lee el archivo, `CardListValidator` busca errores, `JpaCardRepository` guarda y `SessionQueue` saca tarjetas de la cola. `ImportCardsUseCase` solo los llama en orden.

### Qué pasa con lo que ya existía
- **Consultas:** `findDue`, `findNew` y `findNextReviewDate` ignoran las ocultas. `countFirstSeenOn` las sigue contando, porque esas respuestas gastaron el límite de hoy. RF-42
- **Progreso:** ocultar cambia solo `hidden`. Al volver la palabra, `card_progress` está como quedó. RF-43
- **Sesión abierta:** `SessionQueue.withoutCards(ids)` saca las que faltaban. Las que esperaban volver por un fallo pasan a terminadas, porque ya se respondieron y siguen contando como repasadas. Las terminadas no cambian. Si no queda ninguna, la sesión termina. RF-42
- **Pantalla de repaso abierta:** al sacar tarjetas, sube la versión de la sesión. Una respuesta con la versión vieja recibe el 409 de siempre y la pantalla se actualiza. `AnswerCardUseCase`, la API y las pantallas no cambian. RF-42

### Archivos
```
NUEVO                  db/migration/V4__hidden_cards.sql   agrega word_card.hidden, en falso
CAMBIAN en cards/
├── domain/            SessionQueue          suma withoutCards
├── application/       ImportCardsUseCase    deja el mazo igual que la lista
│                      CardListValidator     rechaza también una lista vacía
│                      port/CardRepository   replaceDeck e isDeckEmpty
└── adapter/
    ├── in/file/           CardFileLoader    distingue si el archivo falta o no se puede leer
    │                      CardFileReader    nueva: lee el archivo y arma los mensajes de error
    └── out/persistence/   WordCardEntity    la columna hidden
                           JpaCardRepository agrega, corrige, oculta y vuelve a mostrar
                           WordCardJpa       pendientes y nuevas, sin ocultas
                           CardProgressJpa   próximo repaso, sin ocultas
```

## Contenido de las tarjetas
```
content/cards.json  ──al iniciar──►  in/file  ──►  tabla word_card  ──►  la app
```
- El archivo decide qué palabras están en el mazo, pero la app siempre las lee de la base. RF-1, 2, 41
- Queda fuera de Git. Si no está y el mazo está vacío, se cargan las 10 de muestra, para los tests y para quien clone el repo. RF-47
- Cada tarjeta tiene `rank`, `word`, `ipa`, `meaning`, `exampleEn`, `exampleEs` y `source`. Para corregir una frase, se cambia el archivo y se reinicia la app.
- Las 250 frases son propias, y `source` dice en qué diccionario se comprobó la palabra. RF-3

## Conexión con lo que ya existe
Es el primer código del proyecto. `progress` conoce a `cards` solo por el aviso. El lector usará después el nivel guardado en `cards`.

## Decisiones técnicas
- **Sesión en la base**, en lugar de en `localStorage`, porque se retoma desde cualquier dispositivo y las reglas no dependen de lo que diga el navegador.
- **Atraso calculado al responder**, en lugar de una tarea diaria, porque sale de restar dos fechas: no hay que guardar nada más y funciona aunque la PC esté apagada.
- **Facilidad guardada como entero** (250 es 2,50), en lugar de un número con decimales, porque los decimales de Java no son exactos y un redondeo podría cambiar la espera en un día.
- **Nivel y espera por separado**, en lugar de calcular uno a partir del otro, porque la espera sigue a Anki y el nivel es el que muestra el lector.
- **Historial por aviso (evento)**, en lugar de que `cards` escriba en `progress`, porque respeta los límites entre módulos. Si falla, el aviso queda guardado y se reintenta.
- **Tarjetas desde un archivo**, en lugar de una migración, porque las migraciones se suben a GitHub y la lista no se publica.
- **TypeScript**, en lugar de JavaScript, porque avisa mientras se escribe si la pantalla usa mal un dato.
- **Sin columna de usuario todavía**, en lugar de agregarla vacía: llega con el login.
- **Zona horaria en la configuración**, en lugar de crear ya el módulo `users`.
- **El nivel viaja como número en el aviso** (0 nueva, 1 a 5 vista, 6 aprendida), en lugar de usar `Level`, porque `domain/` es interno de `cards`.
- **El aviso lleva también la espera y la facilidad, antes y después**, en lugar de solo el nivel, porque ese historial no se puede reconstruir. Antes de la primera respuesta, las dos van en 0.
- **Bases de errores en `shared` y un solo manejador**, en lugar de un manejador por módulo, porque todos harían lo mismo: elegir el código y copiar el mensaje. Cada módulo solo escribe sus errores. Tampoco se ponen todos los errores en `shared`: "sesión vieja" es de `cards`, y `shared` no conoce a los módulos.
- **Los errores de programación no usan esas bases.** Un `CardReviewed` con datos imposibles lanza `IllegalArgumentException` y termina en un 500 con mensaje general: no lo causó el usuario, y el detalle queda solo en el registro del servidor.
- **Un solo control de rango en `CardReviewed`**, en lugar de uno por dato. Es un método privado que recibe el campo, el valor, el mínimo y el máximo. No va en `shared`, porque por ahora lo usa una sola clase. El nivel, la espera y la facilidad aceptan el 0 solo antes de responder: toda tarjeta respondida queda por lo menos en vista 1.
- **Una clase por tarea en las reglas:** `IntervalCalculator`, `CardMixer` y `CardListValidator` salen de `ReviewSchedule`, `SessionQueue` e `ImportCardsUseCase`, en lugar de dejar todo junto, porque cada una se lee y se prueba sola.
- **Migración nueva, V4**, en lugar de cambiar V2, porque sirve aunque V2 ya se haya aplicado en alguna base, y nadie lo comprobó. Además, el grupo 1 queda como está. El costo es un archivo más.
- **Columna `hidden`**, en lugar de borrar la fila, porque borrarla perdería el progreso, y el historial guarda el id de esa tarjeta.
- **Un error en la lista lanza `IllegalArgumentException`**, en lugar de heredar de `shared/errors`, porque pasa al arrancar: no hay un pedido al que responder con un 400.

## Estrategia de tests
- **Reglas, sin Spring ni base:** los casos límite de la spec, con la fecha fija. RF-5, 6, 9, 16, 17, 19, 20, 22, 23, 26, 35, 37, 39, 40
- **Pasos, con repositorios en memoria:** retomar, cruzar las 6:00, cambiar el límite y respuesta repetida. RF-4, 7, 8, 13 a 15, 27, 30, 36
- **API y base, con una PostgreSQL real:** cada endpoint con su caso correcto y sus errores, el aviso que llega a `progress` y el historial que no se puede modificar. RF-12, 29, 34
- **Manejador de errores, con un controller de prueba:** cada base da su código y su mensaje, y un error de programación da 500 sin detalles.
- **Límites entre módulos:** el test de Spring Modulith.
- **Pantallas:** botones, contador, errores y reintento. RF-9 a 12, 15, 28, 31 a 33, 35
- **Cambios del mazo, reglas sin Spring:** sacar de la cola la actual, una fallada, una terminada y la última. RF-42
- **Cambios del mazo, pasos con repositorios en memoria:** corregir una palabra, corregir solo una frase, volver con su progreso, de la muestra a la lista, lista vacía o con un error que no cambia nada, y sesión abierta. RF-41 a 43, 47, 49
- **Cambios del mazo, con PostgreSQL real:** V4, las consultas sin ocultas, el límite de hoy que sí las cuenta, la respuesta a una oculta (409 y sin historial), y un archivo que falta o que no se puede leer. RF-41 a 43, 47, 49
- **Contenido, solo en esta PC:** 250 palabras, campos completos y ninguna frase igual a las del Anki. RF-1 a 3
- **A mano:** flujo completo en 375 px y escritorio, con teclado, contraste y Lighthouse.
- El acceso a datos de otro usuario no se prueba todavía: es la excepción aceptada en la spec.

## Cobertura
- RF-1 a 3: importación, archivo de contenido y su test.
- RF-4 a 9, 13 a 15, 36: `SessionQueue`, `CardMixer`, entrar al repaso y cambiar el límite.
- RF-10 a 12, 28, 31 a 33: pantallas y componentes.
- RF-16, 17, 19, 20, 22, 23, 26, 27, 35, 37, 39, 40: `ReviewSchedule`, `IntervalCalculator`, `SessionQueue` y responder.
- RF-29, 30: aviso, `progress` y `answerId`.
- RF-34: validación en la pantalla, el servidor (`InvalidNewLimitException`) y la base.
- RF-41: `ImportCardsUseCase` y `replaceDeck`.
- RF-42: columna `hidden`, las tres consultas y `SessionQueue.withoutCards`.
- RF-43: `replaceDeck`, que vuelve a mostrar la tarjeta sin tocar `card_progress`.
- RF-47: `CardFileLoader` e `importSampleIfDeckIsEmpty`.
- RF-49: `CardListValidator`, `CardFileReader` y la transacción.
