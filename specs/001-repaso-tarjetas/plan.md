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
    │       └── V3__progress.sql            tabla del historial
    └── java/com/mateo/tutor/shared/
        ├── StudyDay          dice qué día es, contando desde las 6:00
        ├── ClockConfig       el reloj, que en los tests se puede fijar
        └── ApiErrorHandler   formato común de los errores
```
- La base tiene dos usuarios: uno crea las tablas y el otro, el de la app, solo lee y escribe datos.
- La app se abre solo desde esta PC (`127.0.0.1`), porque todavía no hay login.

### `cards`: las tarjetas y sus reglas (hexagonal)
```
cards/
├── CardReviewed          aviso "se repasó esta tarjeta". RF-29
├── ReviewType            AGAIN, GOOD, KNOWN u OVERDUE (atraso)
├── domain/               LAS REGLAS: Java puro, sin Spring ni base
│   ├── Card              nivel, próxima fecha, fallo y bajas por atraso
│   ├── Level             nueva, vista 1 a 5, aprendida
│   ├── ReviewSchedule    qué hace cada botón. RF-16 a 18, 20 a 22, 26, 35
│   ├── OverduePolicy     cuánto baja por atraso. RF-23 a 25
│   └── SessionQueue      orden, repeticiones y contador. RF-5, 6, 9, 19
├── application/          LOS PASOS de cada acción
│   ├── GetDeckUseCase          datos de la pantalla inicial. RF-12
│   ├── OpenSessionUseCase      empieza o retoma. RF-4, 13, 14, 25, 36
│   ├── AnswerCardUseCase       procesa una respuesta. RF-15, 27, 30, 36
│   ├── ChangeNewLimitUseCase   cambia las nuevas por día. RF-7, 8
│   ├── ImportCardsUseCase      carga las tarjetas. RF-1, 2
│   └── port/                   lo que necesita de afuera (interfaces)
├── adapter/              LA CONEXIÓN con el exterior
│   ├── in/web/           recibe los pedidos de React; documentado en Swagger
│   ├── in/file/          lee el archivo de tarjetas al iniciar
│   └── out/persistence/  lee y escribe en la base
└── errors/               400, 404 y 409 con su mensaje. RF-34
```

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
└── ErrorNotice       aviso y "Reintentar". RF-31, 33
services/
└── reviewApi         los fetch al servidor y sus tipos
```

## Datos
- **`word_card`:** puesto, palabra, IPA, significado, frase, traducción y diccionario consultado.
- **`card_progress`:** nivel, próxima fecha, fallo sin recuperar, bajas por atraso, fecha de la última baja y día en que se vio por primera vez. Si una tarjeta no tiene fila, es nueva.
- **`review_session`:** el día en que empezó, si terminó, su versión y la última respuesta recibida.
- **`session_card`:** el orden de las tarjetas, cuáles fallaste y cuáles terminaste.
- **`study_settings`:** nuevas por día, de 1 a 999.
- **`review_record`:** el historial. La app puede agregar filas, pero no cambiarlas ni borrarlas.

El contenido y el progreso van en tablas separadas, así corregir una frase nunca toca tu avance.

## Lógica principal

### Las reglas, en pseudocódigo
```
esperas: vista1=1, vista2=3, vista3=8, vista4=20, vista5=30, aprendida=45, máximo=60

responder(tarjeta, tipo, hoy, esRepetición)
  YA_LA_SÉ:  si hay fallo sin recuperar -> error
             próxima = hoy + (ya era aprendida ? 60 : 45); nivel = aprendida
  NUEVA:     nivel = vista1; próxima = hoy+1; falló = (tipo es OTRA_VEZ)
  BIEN:      si esRepetición -> no cambia nada (ya vuelve mañana)
             si es aprendida -> próxima = hoy + (falló ? 45 : 60)
             si no           -> nivel+1; próxima = hoy + espera(nivel)
             falló = no
  OTRA_VEZ:  si ya había fallado -> nivel-1, mínimo vista1
             falló = sí; próxima = hoy+1
  siempre:   se borra la fecha de la última baja
             si nivel == vista1 -> bajasPorAtraso = 0

aplicarAtraso(tarjeta, hoy)
  base = fecha de la última baja, o próxima (+2 si es aprendida)
  mientras nivel > vista1:
    fecha = base + [1, 2, 4, 6, 5][min(bajasPorAtraso, 4)]
    si fecha > hoy -> cortar
    nivel-1; bajasPorAtraso+1; base = fecha; avisar con OVERDUE
  si nivel == vista1 -> bajasPorAtraso = 0

armarCola(pendientes, nuevas)
  la nueva i va después de i * pendientes / nuevas (división entera)

fallar(cola): sacar la primera e insertarla en min(5, tamaño)
```

### Qué pasa en cada acción
- **Entrar al repaso:** si hay sesión de hoy, sigue en la misma tarjeta. Si no, cierra la anterior, aplica los atrasos y arma la cola.
- **Responder:** aplica la regla, mueve la cola, guarda todo junto y avisa a `progress`.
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

## Contenido de las tarjetas
```
content/cards.json  ──al iniciar──►  in/file  ──►  tabla word_card  ──►  la app
```
- El archivo solo **carga** las tarjetas: la app siempre las lee de la base. RF-1, 2
- Queda fuera de Git. Si no está, se cargan las 10 de muestra, para los tests y para quien clone el repo.
- Cada tarjeta tiene `rank`, `word`, `ipa`, `meaning`, `exampleEn`, `exampleEs` y `source`. Para corregir una frase, se cambia el archivo y se reinicia la app.
- Las 250 frases son propias, y `source` dice en qué diccionario se comprobó la palabra. RF-3

## Conexión con lo que ya existe
Es el primer código del proyecto. `progress` conoce a `cards` solo por el aviso. El lector usará después el nivel guardado en `cards`.

## Decisiones técnicas
- **Sesión en la base**, en lugar de en `localStorage`, porque se retoma desde cualquier dispositivo y las reglas no dependen de lo que diga el navegador.
- **Atraso calculado al entrar**, en lugar de una tarea a las 6:00, porque funciona aunque la PC esté apagada.
- **Historial por aviso (evento)**, en lugar de que `cards` escriba en `progress`, porque respeta los límites entre módulos. Si falla, el aviso queda guardado y se reintenta.
- **Tarjetas desde un archivo**, en lugar de una migración, porque las migraciones se suben a GitHub y la lista no se publica.
- **TypeScript**, en lugar de JavaScript, porque avisa mientras se escribe si la pantalla usa mal un dato.
- **Sin columna de usuario todavía**, en lugar de agregarla vacía: llega con el login.
- **Zona horaria en la configuración**, en lugar de crear ya el módulo `users`.
- **El nivel viaja como número en el aviso** (0 nueva, 1 a 5 vista, 6 aprendida), en lugar de usar `Level`, porque `domain/` es interno de `cards`.

## Estrategia de tests
- **Reglas, sin Spring ni base:** los casos de la skill `fechas-y-repasos` y los casos límite de la spec, con la fecha fija. RF-5, 6, 9, 16 a 26, 35
- **Pasos, con repositorios en memoria:** retomar, cruzar las 6:00, cambiar el límite y respuesta repetida. RF-4, 7, 8, 13 a 15, 27, 30, 36
- **API y base, con una PostgreSQL real:** cada endpoint con su caso correcto y sus errores, el aviso que llega a `progress` y el historial que no se puede modificar. RF-12, 29, 34
- **Límites entre módulos:** el test de Spring Modulith.
- **Pantallas:** botones, contador, errores y reintento. RF-9 a 12, 15, 28, 31 a 33, 35
- **Contenido, solo en esta PC:** 250 palabras, campos completos y ninguna frase igual a las del Anki. RF-1 a 3
- **A mano:** flujo completo en 375 px y escritorio, con teclado, contraste y Lighthouse.
- El acceso a datos de otro usuario no se prueba todavía: es la excepción aceptada en la spec.

## Cobertura
- RF-1 a 3: importación, archivo de contenido y su test.
- RF-4 a 9, 13 a 15, 36: `SessionQueue`, entrar al repaso y cambiar el límite.
- RF-10 a 12, 28, 31 a 33: pantallas y componentes.
- RF-16 a 27, 35: `ReviewSchedule`, `OverduePolicy` y responder.
- RF-29, 30: aviso, `progress` y `answerId`.
- RF-34: validación en la pantalla, la API y la base.
