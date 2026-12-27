# AGENTS.md — [Nombre del proyecto]
[Una o dos frases: qué es, para quién y cuál es su objetivo.]

## Stack y estructura
- [Tecnologías y versiones clave.]
- [Qué hay en cada carpeta importante.]

## Comandos
- [Cómo ejecutar, probar, hacer lint y compilar: comandos exactos.]

## Convenciones
- [Estilo de código, nombres e idioma del código, los comentarios y los textos.]
- [Patrones que hay que seguir.]

## Reglas de dominio
- [Lo que es fácil hacer mal y la IA no puede deducir leyendo el código.]

## Forma de trabajar
- Antes de tocar código, leé `docs/constitution.md` y la spec activa.
- Para specs, planes y tareas, seguí `.agents/skills/sdd/SKILL.md`. Si el usuario nombra un comando `sdd-*`, seguí `.agents/commands/<nombre>.md`.
- Hacé solo lo que se pide, con cambios chicos. Al terminar, resumí qué cambió, por qué y qué conviene revisar.

## Memoria
- Al empezar, leé `MEMORY.md`. Al terminar una tarea, actualizalo: estado actual, decisiones con su porqué y errores a evitar.
- Mantenelo en 50 líneas como máximo: resumí o eliminá lo que ya no aporte. Nunca guardes claves ni datos personales.
- Si algo se convierte en una regla permanente, proponé moverlo a este archivo en lugar de dejarlo en la memoria.

## Límites
- ✔ Siempre: tests para cada regla y una rama con pull request por cada cambio. [Otras.]
- ⚠ Preguntá antes: dependencias nuevas, cambios en el formato de los datos y todo lo que la spec no defina. [Otras.]
- ✘ Nunca: subir claves o archivos `.env`, ni escribir directo en la rama principal. [Otras.]

## Verificación
- [Cómo comprobar que un cambio funciona antes de darlo por terminado.]
