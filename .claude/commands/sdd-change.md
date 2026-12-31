---
description: "SDD · Nuevo requisito: primero la spec, luego el plan y las tareas (uso: /sdd-change requisito)"
disable-model-invocation: true
---
Nuevo requisito o cambio: $ARGUMENTS

NO toques código. Usá la skill sdd. Buscá a qué spec corresponde, aunque ya esté implementada. Si no queda claro, preguntame.

Paso 1: la spec
1. Poné la spec en "Estado: borrador".
2. Actualizá spec.md: nuevo RF (o cambio de uno existente) en EARS, sus casos límite y lo que queda fuera de alcance. No reutilices números de RF borrados.
3. Avisame si choca con la constitución, con MEMORY.md o con otra spec.
4. Actualizá explicacion.md.

Explicame el cambio en simple, mostrame el diff y PARATE. No sigas al paso 2 hasta que lo apruebe. Cuando lo apruebe, la spec pasa a "Estado: aprobada".

Paso 2: el plan y las tareas
1. Actualizá plan.md solo en lo que cambia.
2. Agregá las tareas nuevas en tasks.md, sin marcar y en un grupo con el número siguiente. No borres ni desmarques las terminadas: si hay que corregir algo ya hecho, es una tarea nueva.
3. Si el cambio anula una tarea pendiente, tachala y explicá por qué.
4. Actualizá explicacion.md y, si cambió el diseño, diagramas.html.

Explicame el cambio en simple, mostrame el diff y esperá mi aprobación. El siguiente paso es /sdd-implement.
