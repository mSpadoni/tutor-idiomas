---
description: "SDD · Revisa la spec como un QA (primero detecta, después corrige)"
disable-model-invocation: true
---
Revisá la spec activa como si fueras un QA muy profesional. Usá la skill sdd. NO escribas código.

Listá:
1. Ambigüedades restantes (requisitos que no se pueden verificar).
2. Contradicciones entre requisitos.
3. Casos límite no cubiertos.
4. Conflictos con docs/constitution.md, con MEMORY.md o con otras specs.

No propongas soluciones todavía: solo detectá. Formato: una lista numerada, en dos partes:
- **Bloquean:** sin esa respuesta, dos personas podrían programar cosas distintas o no se podría escribir el test. Decí a qué RF afecta cada una.
- **Pueden esperar:** el resto, en una línea cada una.
No repitas como hueco algo que ya está definido en AGENTS.md o en MEMORY.md.

Después esperá mis respuestas, corregí la spec y su parte de explicacion.md. Mostrame la explicación completa y una lista de lo que cambió en la spec. Pasa a "Estado: aprobada" solo si te lo digo y no quedan dudas abiertas.
