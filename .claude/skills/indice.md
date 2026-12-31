# Índice de skills

Dice qué skill usar, cuándo y quién. Es el único lugar donde se decide: los agentes leen este archivo, no una lista propia.

Cada skill está en `.claude/skills/<nombre>/SKILL.md`. Si tu herramienta no la carga sola, leé ese archivo.

## Cómo usarlo
1. Mirá qué toca tu trabajo y buscá esas filas.
2. Leé las que tengan una marca en tu columna, antes de empezar. Solo esas.
3. Al terminar, decí cuáles leíste.

`sdd` no está en la tabla porque la usan todos, siempre. El coordinator no usa ninguna otra: reparte el trabajo.

## Qué usar

| Si el trabajo tiene... | Skill | Planner | Implementer | Reviewer |
|---|---|---|---|---|
| Clases del backend: en qué carpeta van | `arquitectura-modulos` | plan | sí | sí |
| Clases del backend: si hacen falta y cómo repartirlas. Refactor | `diseno-de-codigo` | plan | sí | sí |
| Un patrón, o reglas que varían | `123-java-design-patterns` | plan | sí | sí |
| Pedidos a la API (REST) | `123-java-design-patterns`, solo `references/123-rest-api-patterns.md` | plan | sí | sí |
| Tablas, columnas o migraciones | `diseno-de-base` | plan | sí | sí |
| Tipos de datos o índices de PostgreSQL | `postgresql-table-design` | plan | sí | sí |
| Clases que se guardan en la base | `orm-jpa` | plan | sí | sí |
| Login, datos de usuarios, entradas o claves | `seguridad` | spec y plan | sí | sí |
| Código de seguridad en Spring | `304-frameworks-spring-boot-security` | no | sí | no |
| Fechas, repasos, niveles o racha | `fechas-y-repasos` | spec y plan | sí | sí |
| Código Java | `java-best-practices` | no | sí | no |
| Configuración o código de Spring Boot | `spring-boot-skill` | no | sí | no |
| Algo que el usuario va a ver | `ux-accesibilidad` | spec y plan | sí | sí |
| El aspecto de una pantalla nueva | `frontend-design` | no | sí | no |
| Código de React | `react-buenas-practicas` | plan | sí | sí |
| Un error o un test que falla | `systematic-debugging` | no | sí | no |

"spec" y "plan" son la fase en la que el planner la lee.

## Si dos se contradicen
1. `docs/constitution.md`.
2. `AGENTS.md`.
3. Las propias: `arquitectura-modulos`, `diseno-de-codigo`, `diseno-de-base`, `orm-jpa`, `seguridad`, `fechas-y-repasos`, `ux-accesibilidad`, `react-buenas-practicas` y `sdd`.
4. Las de terceros: el resto.

Avisá la contradicción. Una skill no autoriza a sumar una librería: eso se pregunta.

## Al sumar o sacar una skill
Actualizá esta tabla. Si no está acá, los agentes no saben que tienen que usarla.
