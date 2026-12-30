---
description: "SDD · Implementa UN grupo o una sola tarea, tests primero (uso: /sdd-implement grupo 1 o T1.0)"
disable-model-invocation: true
---
Grupo o tarea: $ARGUMENTS

Implementá SOLO ese grupo o esa tarea de la spec activa o, si no indiqué nada, el primer grupo pendiente que ya se pueda hacer. Seguí su plan, docs/constitution.md, AGENTS.md y la skill sdd.

Pará y avisame si:
- La spec o las tareas no están aprobadas.
- Falta que yo apruebe el grupo 0 u otro grupo del que dependa.
- Pedí una sola tarea y falta terminar una anterior de su grupo.

Si es un grupo, hacé sus tareas en orden, y con cada una seguí todos los pasos:

1. Escribí primero los tests y comprobá que fallan.
2. Escribí el código hasta que pasen. Tocá solo los archivos de la tarea: si necesitás otro, preguntame, porque puede estar usándolo otro agente.
3. Ejecutá la verificación de AGENTS.md y mostrame el resultado.
4. Marcá la tarea como hecha en tasks.md, sin tocar las demás, e indicá qué RF cubre.
5. Decime qué habría que anotar en MEMORY.md. Escribilo vos solo si no hay otros agentes trabajando.
6. Explicame en detalle qué hiciste, cómo funciona y por qué, como pide "Cómo explicarle al usuario", de la skill sdd.

Al terminar el grupo, o la tarea si pedí una sola, PARATE. No empieces otro grupo ni hagas commit hasta que yo lo apruebe; después, un commit por tarea. Si la spec o el plan no alcanzan, preguntame: no improvises.
