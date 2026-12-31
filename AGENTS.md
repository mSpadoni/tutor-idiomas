# AGENTS.md — Tutor de Idiomas
App para aprender inglés con tarjetas, lector de frases y progreso. Código simple, apto para explicar en una entrevista.
Stack: Java, Spring Boot, Spring Modulith, PostgreSQL, Flyway, Keycloak y React. Antes de tocar código, leé `docs/constitution.md` y la spec activa. Para specs, planes y tareas, seguí `.claude/skills/sdd/SKILL.md`, aunque tu herramienta no la cargue sola. Si el usuario nombra un comando `sdd-*`, seguí `.claude/commands/<nombre>.md`. Qué skill usar y cuándo está en `.claude/skills/indice.md`. Si una skill contradice este archivo, manda este archivo.
```
├── .claude/commands/              comandos sdd-*, uno por fase
├── .claude/skills/                indice.md (cuál usar y cuándo), las propias y las de terceros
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
    │   └── shared/                errores base (errors/) y su manejador
    └── test/java/com/mateo/tutor/<módulo>/   tests de cada módulo
```
## Comandos (desde la spec 001)
- Infraestructura: `docker compose -f infra/docker-compose.yml up -d` · Tests: `mvn -f backend test` y `npm --prefix frontend test`
- Servidor: `mvn -f backend spring-boot:run` · Pantalla: `npm --prefix frontend run dev`
## Convenciones
- Código en inglés, con nombres que describen lo que hace cada función o método: `calculateNextReviewDate`, no `process`. Interfaz, comentarios, commits y documentación en español.
- Cada clase, método y test lleva arriba un comentario corto y simple que dice qué hace (en un test, qué comprueba y qué tiene que pasar). Dentro del código, los comentarios explican el porqué. Las anotaciones y los conceptos nuevos se explican en una línea la primera vez que aparecen en cada archivo.
- Patrones de diseño comunes, solo si resuelven un problema. Cada endpoint se documenta en Swagger. Interfaz pensada primero para celular, con componentes reutilizables y contraste WCAG AA.
- Cada módulo tiene su carpeta `errors/` con sus errores, que heredan de las bases de `shared/errors/` (400, 404, 409). Los atiende un solo manejador, `ApiErrorHandler`. Los controllers no tienen reglas ni try/catch.
## Modo tutor
- El usuario está aprendiendo este stack. Explicá en español, con detalle y sin analogías. Ya conoce Node.js, Express, React, MongoDB y Keycloak: compará con eso cuando ayude.
- Antes de cada tarea: qué vas a hacer, con qué tecnología, por qué así y qué alternativa había. Al terminar: qué hace cada archivo, cada anotación o concepto nuevo y el recorrido de los datos.
- Guardá lo explicado en `docs/explicaciones/<tecnologia>.md`, un archivo por tecnología, con el formato de `_plantilla.md`. Si ya existe, completalo sin repetir. Las preguntas de entrevista van ahí, no en el chat.
- Si el usuario pide "sin modo tutor", no expliques en el chat, pero guardá igual la explicación en su archivo.
## Reglas de dominio
- Estados de una palabra: nueva (azul), vista de 1 a 5 (resaltada) y aprendida (sin resaltar). La aprendida también se repasa; en las tarjetas, se llega a ella solo con "Ya la sé".
- El lector muestra cada palabra con el color de su nivel y permite cambiarlo al tocarla. Las tarjetas usan el mismo nivel, pero no lo muestran: se guarda solo en `cards`.
- Cada tarjeta guarda su espera (días hasta el próximo repaso) y su facilidad (por cuánto se multiplica la espera al acertar), como en Anki. El nivel va aparte: "Bien" sube uno, hasta vista 5, y un fallo baja uno y vuelve la espera a 1 día.
- El atraso no baja el nivel ni la facilidad: acorta la próxima espera al acertar, y solo en las tarjetas que tocaban en los días perdidos. Los números están en la skill `fechas-y-repasos`.
- Cada repaso se guarda como un registro nuevo. Las fechas se calculan con el "hoy" de la zona horaria del usuario, que empieza a las 6:00.
## Memoria
- Al empezar, leé `MEMORY.md`. Al terminar, actualizalo: estado, decisiones con su porqué y errores a evitar. Máximo 50 líneas, sin claves ni datos personales.
- Si algo de `MEMORY.md` pasa a ser una regla permanente, proponé moverlo a este archivo en lugar de dejarlo allá.
## Límites
- ✔ Siempre: tests para cada regla y una rama corta con pull request por cada cambio.
- ⚠ Preguntá antes: dependencias o módulos nuevos, cambios en eventos o APIs públicas, y todo lo que la spec no defina.
- ✘ Nunca: subir claves o `.env`, escribir directo en `main`, editar una migración aplicada ni leer tablas de otro módulo.
## Verificación (antes de cada pull request)
- `mvn -f backend verify` (tests, Checkstyle y límites entre módulos) y `npm --prefix frontend run lint` sin errores, y el flujo probado en celular (375 px) y escritorio.
