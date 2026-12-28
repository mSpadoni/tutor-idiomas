---
description: "SDD · Entrevista y genera la spec (uso: /sdd-spec idea inicial)"
disable-model-invocation: true
---
NO escribas código en ningún momento. Vamos a redactar la especificación de una funcionalidad nueva. Usá la skill sdd.
Leé docs/constitution.md, AGENTS.md y MEMORY.md. Si falta alguno, pará y pedime que use /sdd-init.

Idea inicial: $ARGUMENTS

1. Haceme preguntas de UNA en UNA para eliminar ambigüedades (casos límite, comportamiento con errores, qué queda fuera de esta versión). Máximo 10 preguntas. No preguntes lo que ya está decidido.
2. Con mis respuestas, generá specs/NNN-nombre/spec.md siguiendo la plantilla de la skill sdd, con los requisitos en EARS y "Estado: borrador". NNN es el número que sigue en specs/.
3. Solo el QUÉ y el POR QUÉ: nada de stack, arquitectura ni nombres de archivos. Eso irá en el plan.
4. Lo que no sepas, marcalo como [NECESITA ACLARACIÓN]. No lo inventes.
5. Escribí la parte "La spec" de explicacion.md, en la misma carpeta, con su plantilla.

Al terminar, mostrame esa explicación completa, y decime dónde quedó la spec y qué dudas siguen abiertas. El siguiente paso es /sdd-clarify.
