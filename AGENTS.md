# AGENTS.md — Tutor de Idiomas
App para aprender inglés con tarjetas, lector de frases y progreso. Código simple, apto para explicar en una entrevista.
Stack: Java, Spring Boot, Spring Modulith, PostgreSQL, Flyway, Keycloak y React. Antes de tocar código, leé `docs/constitution.md` y la spec activa. Para specs, planes y tareas, seguí `.claude/skills/sdd/SKILL.md`, aunque tu herramienta no la cargue sola. Si el usuario nombra un comando `sdd-*`, seguí `.claude/commands/<nombre>.md`. Si una skill contradice este archivo, manda este archivo.
```
├── .claude/commands/              comandos sdd-*, uno por fase
├── .claude/skills/                sdd/, arquitectura-modulos/ y las de terceros
├── docs/                          constitution.md y explicaciones/ (una por tecnología)
├── specs/NNN-nombre/              spec.md, plan.md, tasks.md
├── infra/                         docker-compose.yml, keycloak/
├── frontend/src/                  components/, pages/, services/
└── backend/src/
    ├── main/resources/db/migration/   cambios de la base (Flyway)
    ├── main/java/com/mateo/tutor/
    │   ├── users/                 capas · MVP
    │   ├── cards/                 hexagonal (domain/, application/, adapter/) · MVP
    │   ├── reader/                capas · MVP
    │   ├── progress/              MVC + CQRS · MVP
    │   ├── phonetics/ (MVC), llm/, speech/ (hexagonal) · después
    │   └── shared/                formato común de errores
    └── test/java/com/mateo/tutor/<módulo>/   tests de cada módulo
```
## Comandos (desde la spec 001)
- Infraestructura: `docker compose -f infra/docker-compose.yml up -d` · Tests: `mvn -f backend test`
## Convenciones
- Código en inglés, con nombres que describen lo que hace cada función o método: `calculateNextReviewDate`, no `process`. Interfaz, comentarios, commits y documentación en español.
- Cada clase, método y test lleva arriba un comentario corto y simple que dice qué hace (en un test, qué comprueba y qué tiene que pasar). Dentro del código, los comentarios explican el porqué. Las anotaciones y los conceptos nuevos se explican en una línea la primera vez que aparecen en cada archivo.
- Patrones de diseño comunes, solo si resuelven un problema. Cada endpoint se documenta en Swagger. Interfaz pensada primero para celular, con componentes reutilizables y contraste WCAG AA.
- Cada módulo tiene su carpeta `errors/` con sus errores y su manejador (400, 404, 409). Los controllers no tienen reglas ni try/catch.
## Modo tutor
- El usuario está aprendiendo este stack. Explicá en español, con detalle y sin analogías. Ya conoce Node.js, Express, React, MongoDB y Keycloak: compará con eso cuando ayude.
- Antes de cada tarea: qué vas a hacer, con qué tecnología, por qué así y qué alternativa había. Al terminar: qué hace cada archivo, cada anotación o concepto nuevo y el recorrido de los datos.
- Guardá lo explicado en `docs/explicaciones/<tecnologia>.md`, un archivo por tecnología, con el formato de `_plantilla.md`. Si ya existe, completalo sin repetir. Las preguntas de entrevista van ahí, no en el chat.
- Si el usuario pide "sin modo tutor", no expliques en el chat, pero guardá igual la explicación en su archivo.
## Reglas de dominio
- Estados de una palabra: nueva (azul), vista de 1 a 5 (resaltada) y aprendida (sin resaltar). A mayor nivel, menos repasos; la aprendida también se repasa.
- El lector muestra cada palabra con el color de su nivel y permite cambiarlo al tocarla. Las tarjetas usan el mismo nivel, pero no lo muestran: se guarda solo en `cards`.
- El primer fallo no baja el nivel. Desde el segundo, cada uno lo baja en 1, hasta vista 1, aunque hayan pasado varios días, hasta que haya un "Bien" en una sesión posterior.
- Una tarjeta que no se repasa a tiempo también baja sola, de a un nivel. Las aprendidas tienen 2 días de margen. Los números están en la skill `fechas-y-repasos`.
- Cada repaso y cada baja por atraso se guarda como un registro nuevo. Las fechas se calculan con el "hoy" de la zona horaria del usuario, que empieza a las 6:00.
## Memoria
- Al empezar, leé `MEMORY.md`. Al terminar, actualizalo: estado, decisiones con su porqué y errores a evitar. Máximo 50 líneas, sin claves ni datos personales.
- Si algo de `MEMORY.md` pasa a ser una regla permanente, proponé moverlo a este archivo en lugar de dejarlo allá.
## Límites
- ✔ Siempre: tests para cada regla y una rama corta con pull request por cada cambio.
- ⚠ Preguntá antes: dependencias o módulos nuevos, cambios en eventos o APIs públicas, y todo lo que la spec no defina.
- ✘ Nunca: subir claves o `.env`, escribir directo en `main`, editar una migración aplicada ni leer tablas de otro módulo.
## Verificación (antes de cada pull request)
- `mvn -f backend verify` (tests, Checkstyle y límites entre módulos) y `npm --prefix frontend run lint` sin errores, y el flujo probado en celular (375 px) y escritorio.
