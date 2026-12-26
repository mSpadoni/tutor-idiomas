# AGENTS.md — Tutor de Idiomas
App para aprender inglés con tarjetas, lector de frases y progreso. Código simple, apto para explicar en una entrevista.
Stack: Java, Spring Boot, Spring Modulith, PostgreSQL, Flyway, Keycloak y React. Antes de tocar código, leé `MEMORY.md`, `docs/constitution.md` y la spec activa.
```
tutor-idiomas/
├── docs/                          constitution.md, decisiones.md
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
    │   ├── phonetics/             MVC · después
    │   ├── llm/, speech/          hexagonal · después
    │   └── shared/                formato común de errores
    └── test/java/com/mateo/tutor/<módulo>/   tests de cada módulo
```
## Comandos (desde la spec 001)
- Infraestructura: `docker compose -f infra/docker-compose.yml up -d` · Tests: `mvn -f backend test`
## Convenciones
- Código en inglés; interfaz, comentarios, commits y documentación en español. Los comentarios explican el porqué.
- Cada función o método tiene un nombre que describe lo que hace: `calculateNextReviewDate`, no `process`.
- Patrones de diseño comunes, solo si resuelven un problema. Cada endpoint se documenta en Swagger.
- Cada módulo tiene su carpeta `errors/` con sus errores y su manejador (400, 404, 409). Los controllers no tienen reglas ni try/catch.
- Interfaz pensada primero para celular, con componentes reutilizables y contraste WCAG AA.
## Reglas de dominio
- Estados de una palabra: nueva (azul), vista de 1 a 5 (resaltada) y aprendida (sin resaltar). A mayor nivel, menos repasos; la aprendida también se repasa.
- El lector muestra cada palabra con el color de su nivel y permite cambiarlo al tocarla. Las tarjetas muestran el mismo nivel: se guarda solo en `cards`.
- El primer fallo no baja el nivel. Un segundo fallo en la misma sesión o en la del día siguiente lo baja en 1.
- Cada repaso se guarda como un registro nuevo. Los cálculos de fechas reciben "hoy" en la zona horaria del usuario.
## Límites
- ✔ Siempre: tests para cada regla, una rama corta con pull request por cambio y `MEMORY.md` actualizado al terminar.
- ⚠ Preguntá antes: dependencias o módulos nuevos, cambios en eventos o APIs públicas, y todo lo que la spec no defina.
- ✘ Nunca: subir claves o `.env`, escribir directo en `main`, editar una migración aplicada ni leer tablas de otro módulo.
## Verificación (antes de cada pull request)
- `mvn -f backend verify` (tests, Checkstyle y límites entre módulos) y `npm --prefix frontend run lint` sin errores, y el flujo probado en celular (375 px) y escritorio.
