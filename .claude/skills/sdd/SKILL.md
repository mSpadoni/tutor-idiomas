---
name: sdd
description: "Reglas de Spec-Driven Development. Usala siempre que trabajes con docs/constitution.md o con archivos de specs/."
---
# Spec-Driven Development

## Comandos
Están en `.claude/commands/`, uno por fase. Los lanza el usuario: no empieces una fase por tu cuenta.
Si el usuario nombra uno, abrí su archivo y seguilo. `$ARGUMENTS` es lo que escribió después del nombre: solo lo usan `sdd-init`, `sdd-research`, `sdd-spec`, `sdd-implement` y `sdd-change`.

- **Una vez por proyecto:** `sdd-init`, que crea `AGENTS.md`, `MEMORY.md` y `docs/constitution.md`.
- **Antes de una spec nueva o importante:** `sdd-research`, que averigua cómo lo resuelven otros productos. En un cambio chico no hace falta.
- **Por cada spec:** `sdd-spec` → `sdd-clarify` → `sdd-plan` → `sdd-tasks` → `sdd-implement` (un grupo por agente) → `sdd-validate`.
- **En cualquier momento:** `sdd-change` para cambiar un requisito y `sdd-status` para saber dónde estás.

## Spec activa
Es la que está en `specs/` y todavía no figura como "implementada". Si hay más de una, preguntá cuál. Si no hay ninguna, avisá que falta `sdd-spec`. Una spec implementada vuelve a estar activa cuando se le hace un cambio.
Antes de cada tarea, volvé a leer la spec y `tasks.md`: pueden haber cambiado desde la última vez.

## Plantillas
Están en `.claude/skills/sdd/plantillas/`. Para crear un archivo, copiá su plantilla y completala: respetá los títulos y el orden, y no dejes textos de ejemplo.

- `AGENTS.md`: `plantilla-agents.md`
- `MEMORY.md`: `plantilla-memory.md`
- `docs/constitution.md`: `plantilla-constitution.md`
- `specs/NNN-nombre/investigacion.md`: `plantilla-investigacion.md`
- `specs/NNN-nombre/spec.md`: `plantilla-spec.md`
- `specs/NNN-nombre/plan.md`: `plantilla-plan.md`
- `specs/NNN-nombre/tasks.md`: `plantilla-tasks.md`
- `specs/NNN-nombre/explicacion.md`: `plantilla-explicacion.md`
- `specs/NNN-nombre/diagramas.html`: `plantilla-diagramas.html`

## Reglas
- Se aprueban la spec (al terminar `sdd-clarify`), el plan y las tareas. Sin esa aprobación explícita del usuario, no se pasa a la fase siguiente.
- Si la spec está en "borrador", no se implementa nada: pará y avisá.
- `investigacion.md` informa, no manda. A la spec pasan solo las ideas que el usuario tomó.
- Si algo no está en la spec, no se implementa. Si falta una decisión, pará y preguntá.
- La spec dice QUÉ y POR QUÉ. No nombra tecnologías, clases ni archivos: eso va en el plan.
- Cada RF se tiene que poder comprobar: nada de "rápido" o "lindo" sin un criterio concreto.
- Un cambio va primero en la spec, después en el plan y las tareas, y por último en el código.
- Si un documento contradice a `docs/constitution.md`, manda la constitución. Avisá el conflicto.
- Los comandos de tests y lint, la estructura y las convenciones están en `AGENTS.md`. No los supongas.
- `explicacion.md` cuenta la spec, el plan y las tareas en simple, para que el usuario apruebe sin leer todo. No manda: si contradice a los otros, valen los otros. Se actualiza cada vez que uno cambia, igual que `diagramas.html`.
- Al terminar cada fase, actualizá `MEMORY.md`.

## Cómo explicarle al usuario
Vale para todos los agentes y todas las fases. El usuario aprueba leyendo la explicación, no los archivos: si no la entiende, no puede decidir.

- **Tono:** coloquial, de vos, como se lo contarías a un compañero en una charla. Nada de tono de informe. Sin analogías.
- **Detalle:** contá qué se hizo, para qué sirve, cómo funciona paso a paso y por qué se eligió así. No hay máximo de palabras: que sea larga está bien si se entiende; repetir o rellenar, no.
- **Lo mismo que el archivo:** todo lo que se decide en la spec, el plan o las tareas tiene que estar en la explicación, dicho en simple. Cambia cómo se cuenta, no lo que dice. Se saltean solo los códigos y la lista de cobertura.
- **Ejemplo:** siempre uno concreto de la app, con datos reales: "tocás Bien en house y…".
- **Términos técnicos:** explicalos en la misma frase, la primera vez que aparecen. Compará con Node.js, Express, React o MongoDB cuando ayude.
- **Sin códigos sueltos:** no escribas "RF-9" o "T1.2" sin decir qué es.
- **Lo malo también:** riesgos, dudas, lo que falló y lo que quedó distinto de lo pedido.
- **Decisiones:** para cada una, qué cambia para el usuario con cada opción, cuál recomendás y por qué.

Así no: "Se implementó el endpoint de límites con validación (RF-10)".
Así sí: "Ahora podés cambiar cuántas palabras nuevas ves por día. Si ponés 15, el servidor revisa que sea un número de 1 a 999, lo guarda en la base y te suma 5 tarjetas hoy mismo. Si ponés 0, no cambia nada y te dice qué valores acepta."

## Tareas en paralelo
**Grupo:** conjunto de tareas relacionadas entre sí que conviene revisar juntas. Se hace en orden, lo toma un solo agente y se aprueba entero. Puede avanzar en paralelo con otro grupo mientras ninguno dependa del otro.

- **Numeración:** Tx.y. La x es el grupo; la y, el orden dentro de él.
- **Dependencias:** un grupo depende de otro si alguna de sus tareas lo nombra en "Depende de". Todos dependen del grupo 0.
- **Aprobación:** primero lo revisa el reviewer y después lo aprueba el usuario. Si pasa el reviewer, ya puede empezar otro grupo que no dependa de él. El que depende espera a que el usuario lo apruebe.
- **Commits:** ninguno hasta que el usuario apruebe el grupo. Después, uno por tarea; si dos tareas del grupo tocan el mismo archivo, va en el commit de la última que lo cambió.

Cada agente trabaja en su grupo, en su propia rama y en su propia copia del proyecto (`git worktree`), y no toca archivos de otro grupo. `MEMORY.md` se actualiza al juntar las ramas.
