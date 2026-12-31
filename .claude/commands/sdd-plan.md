---
description: "SDD · Genera el plan técnico de una spec aprobada"
disable-model-invocation: true
---
Leé docs/constitution.md, AGENTS.md y la spec activa. Usá la skill sdd y las de diseño que correspondan: `arquitectura-modulos` y `diseno-de-codigo` (clases), `123-java-design-patterns` (patrones), `diseno-de-base` y `postgresql-table-design` (tablas), `orm-jpa` (clases que se guardan), `seguridad` y `fechas-y-repasos`. NO escribas código.
Si la spec no está aprobada o tiene dudas abiertas, pará y avisame.

Generá plan.md, en la carpeta de la spec, siguiendo la plantilla de la skill sdd, con:
- Qué archivos se crean o modifican y qué responsabilidad tiene cada uno.
- La lógica principal, separada de la tecnología, con su algoritmo en pseudocódigo.
- Las clases principales y cómo se relacionan. Si se usa un patrón, qué problema resuelve.
- Las tablas: para qué está cada una, sus claves, sus relaciones, sus reglas e índices, y si cumple la tercera forma normal.
- Cómo se conecta con lo que ya existe.
- Decisiones técnicas justificadas, con su alternativa descartada.
- Estrategia de tests.

Todo debe respetar la constitución y cubrir todos los RF. Marcá qué RF cubre cada parte.
Si una sección de la plantilla no aplica a este proyecto, sacala. Si falta una, agregala.

Después escribí la parte "El plan" de explicacion.md, con su plantilla. Tiene que contar todo lo que decide plan.md: recorré sus secciones una por una y comprobá que no falte ninguna.
Creá también diagramas.html, con su plantilla.

Mostrame esa explicación completa, no el plan, y decime dónde quedaron plan.md y diagramas.html, que abro en el navegador. Esperá mi aprobación.
