---
description: "SDD, una vez por proyecto. Crea AGENTS.md con preguntas, después MEMORY.md y después la constitución, con una aprobación en cada paso."
disable-model-invocation: true
---
Idea y reglas iniciales del usuario: $ARGUMENTS

Creá `AGENTS.md`, `MEMORY.md` y `docs/constitution.md`, en ese orden. No escribas código.
Lo que el usuario escribió arriba ya está decidido: usalo y no lo vuelvas a preguntar. Si no escribió nada, empezá preguntando qué quiere construir.
Si algún archivo ya existe, no lo rehagas: mostrá qué falta, qué quedó viejo y qué sobra, y seguí con el siguiente.

## Paso 1: AGENTS.md
1. Mirá qué hay en el proyecto. Puede estar vacío: en ese caso, todo sale de las preguntas.
2. Preguntá de a una, 15 preguntas como máximo, hasta tener claro:
   - Qué es la app, para quién y qué problema resuelve.
   - Qué funcionalidades tiene la primera versión y qué queda afuera.
   - Qué tecnologías se usan y cómo se organiza el código.
   - Qué reglas propias tiene el tema, sobre todo las fáciles de equivocar.
   - Cómo se prueba y qué no se puede hacer nunca.
3. Si el usuario no decidió algo, como la tecnología, proponé 2 o 3 opciones con sus ventajas y desventajas, recomendá una y dejá que elija.
4. No preguntes lo que ya se ve en el proyecto. Si alcanza con menos preguntas, pará antes.
5. Completá `.claude/skills/sdd/plantillas/plantilla-agents.md`:
   - Las partes entre [ ] se completan con las respuestas.
   - Lo que ya está escrito se deja como está. Se le pueden sumar reglas, no sacar.
   - El resultado tiene entre 30 y 40 líneas.
6. En "Comandos", poné solo los que ya funcionan. Si todavía no hay código, escribí "Se completa al crear el proyecto".
7. Lo que quede sin decidir no se inventa: anotalo para el paso 2.

Mostrá el archivo completo y PARÁ. Si el usuario pide cambios, corregilo y volvé a mostrarlo. No sigas al paso 2 hasta que lo apruebe de forma explícita.

## Paso 2: MEMORY.md
Empezá solo cuando `AGENTS.md` esté aprobado y guardado. No esperes otro pedido: seguí directo.

1. Completá `.claude/skills/sdd/plantillas/plantilla-memory.md`:
   - **Estado actual:** qué hay hecho hoy.
   - **Decisiones:** las que se tomaron en el paso 1, cada una con su porqué y lo que se descartó.
   - **Preguntas abiertas:** lo que quedó sin decidir.
2. No repitas lo que ya dice `AGENTS.md`.

Mostrá el archivo completo y PARÁ. No sigas al paso 3 hasta que lo apruebe de forma explícita.

## Paso 3: docs/constitution.md
Empezá solo cuando `MEMORY.md` esté aprobado y guardado. No esperes otro pedido: seguí directo.

1. Completá `.claude/skills/sdd/plantillas/plantilla-constitution.md` con 6 o 7 principios, en 15 líneas como máximo. Usá lo que se decidió en el paso 1.
2. Poné solo lo que no se negocia y casi no va a cambiar. Los comandos, las carpetas y las convenciones van en `AGENTS.md`.
3. Cada principio se tiene que poder comprobar: "nada entra con tests en rojo" sirve; "código de calidad", no.
4. Si falta definir algo para un principio, preguntalo.

Mostrá el archivo completo y guardalo cuando el usuario lo apruebe. Después actualizá el estado en `MEMORY.md` e indicá que el siguiente paso es `sdd-spec`.
