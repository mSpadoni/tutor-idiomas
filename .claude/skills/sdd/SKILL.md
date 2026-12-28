---
name: sdd
description: "Reglas de Spec-Driven Development. Usala siempre que trabajes con docs/constitution.md o con archivos de specs/."
---
# Spec-Driven Development

## Comandos
Están en `.claude/commands/`, uno por fase. Los lanza el usuario: no empieces una fase por tu cuenta.
Si el usuario nombra uno, abrí su archivo y seguilo. `$ARGUMENTS` es lo que escribió después del nombre: solo lo usan `sdd-init`, `sdd-spec`, `sdd-implement` y `sdd-change`.

- **Una vez por proyecto:** `sdd-init`, que crea `AGENTS.md`, `MEMORY.md` y `docs/constitution.md`.
- **Por cada spec:** `sdd-spec` → `sdd-clarify` → `sdd-plan` → `sdd-tasks` → `sdd-implement` (una tarea por agente) → `sdd-validate`.
- **En cualquier momento:** `sdd-change` para cambiar un requisito y `sdd-status` para saber dónde estás.

## Spec activa
Es la que está en `specs/` y todavía no figura como "implementada". Si hay más de una, preguntá cuál. Si no hay ninguna, avisá que falta `sdd-spec`. Una spec implementada vuelve a estar activa cuando se le hace un cambio.
Antes de cada tarea, volvé a leer la spec y `tasks.md`: pueden haber cambiado desde la última vez.

## Plantillas
Están en `.claude/skills/sdd/plantillas/`. Para crear un archivo, copiá su plantilla y completala: respetá los títulos y el orden, y no dejes textos de ejemplo.

- `AGENTS.md`: `plantilla-agents.md`
- `MEMORY.md`: `plantilla-memory.md`
- `docs/constitution.md`: `plantilla-constitution.md`
- `specs/NNN-nombre/spec.md`: `plantilla-spec.md`
- `specs/NNN-nombre/plan.md`: `plantilla-plan.md`
- `specs/NNN-nombre/tasks.md`: `plantilla-tasks.md`
- `specs/NNN-nombre/explicacion.md`: `plantilla-explicacion.md`

## Reglas
- Se aprueban la spec (al terminar `sdd-clarify`), el plan y las tareas. Sin esa aprobación explícita del usuario, no se pasa a la fase siguiente.
- Si la spec está en "borrador", no se implementa nada: pará y avisá.
- Si algo no está en la spec, no se implementa. Si falta una decisión, pará y preguntá.
- La spec dice QUÉ y POR QUÉ. No nombra tecnologías, clases ni archivos: eso va en el plan.
- Cada RF se tiene que poder comprobar: nada de "rápido" o "lindo" sin un criterio concreto.
- Un cambio va primero en la spec, después en el plan y las tareas, y por último en el código.
- Si un documento contradice a `docs/constitution.md`, manda la constitución. Avisá el conflicto.
- Los comandos de tests y lint, la estructura y las convenciones están en `AGENTS.md`. No los supongas.
- `explicacion.md` cuenta la spec, el plan y las tareas en simple, para que el usuario apruebe sin leer todo. No manda: si contradice a los otros, valen los otros. Se actualiza cada vez que uno cambia.
- Al terminar cada fase, actualizá `MEMORY.md`.

## Tareas en paralelo
Las tareas se numeran Tx.y. Mismo x: en orden de y. Distinto x: a la vez, cuando el grupo 0 está terminado. Una tarea con "Depende de" espera a las que nombra.
Cada agente trabaja en un solo grupo, en su propia rama y en su propia copia del proyecto (`git worktree`), y no toca archivos de otro grupo. `MEMORY.md` se actualiza al juntar las ramas.
