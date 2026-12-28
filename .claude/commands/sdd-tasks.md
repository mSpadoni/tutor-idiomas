---
description: "SDD · Divide el plan en tareas pequeñas, verificables y numeradas para trabajar en paralelo"
disable-model-invocation: true
---
A partir de la spec activa y de su plan, generá tasks.md en la misma carpeta, siguiendo la plantilla de la skill sdd. NO escribas código.
Si el plan no está aprobado, pará y avisame.

- Tareas pequeñas (máx. 20-30 min cada una), con checkboxes.
- Cada una con los RF que cubre, los archivos que toca y una línea "Hecho cuando:" verificable.
- Intentá que no sean más de 10: si salen más, proponé dividir la spec.
- Comprobá que no quede ningún RF sin tarea.

Numeralas como Tx.y:
- Mismo x: dependen una de otra y se hacen en el orden de y, que empieza en 0.
- Distinto x: se pueden hacer al mismo tiempo, con un agente en cada grupo.
- El grupo 0 es la base común: se termina antes de empezar los demás. Si no hace falta, no lo pongas.
- Si una tarea necesita algo de otro grupo, agregale "Depende de: Tx.y".
- Dos grupos en paralelo no pueden tocar los mismos archivos. Si los tocan, van en el mismo grupo.
- No separes en grupos por separar: si todo depende de todo, usá uno solo.

Después escribí la parte "Las tareas" de explicacion.md, con su plantilla.

Mostrame esa explicación completa, no las tareas, y decime dónde quedó tasks.md y cuántos agentes pueden trabajar a la vez. Esperá mi aprobación.
