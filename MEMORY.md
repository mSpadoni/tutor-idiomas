# MEMORY.md — Tutor de Idiomas
Memoria del proyecto entre sesiones. Máximo 50 líneas: resumí o borrá lo que ya no aporte. Sin claves ni datos personales.

## Estado actual
- Etapa de diseño: todavía no hay código. Rama de trabajo: `feature_base`.
- Listo: `AGENTS.md`, `docs/constitution.md`, comandos, skills, agentes, AgentOps y MCP. Falta: spec 001.

## Decisiones (y por qué)
- Monolito modular, sin microservicios: trabaja una sola persona. Si más adelante se separa algo, el primer candidato es `speech`.
- Java y Spring Boot: el proyecto también sirve para aprenderlos y mostrarlos.
- `cards` es hexagonal porque tiene muchas reglas; `llm` y `speech`, porque dependen de servicios externos que cambian, fallan o se pagan.
- `users` y `reader` van en capas, y `progress` y `phonetics` en MVC, porque tienen pocas reglas.
- El nivel de cada palabra se guarda solo en `cards`, para que el lector y las tarjetas nunca muestren niveles distintos.
- Repaso por niveles, basado en Anki (cada acierto multiplica la espera por 2,5) pero más simple: vista 1, 1 día; vista 2, 3; vista 3, 8; vista 4, 20; vista 5, 50; aprendida, 125 y después 150, que es el máximo.
- Las tarjetas tienen solo dos botones, "Otra vez" y "Bien": es como el usuario ya usa Anki. "Bien" sube un nivel.
- "Otra vez" muestra la tarjeta a los 10 minutos y también al día siguiente. Si falla de nuevo en alguna de esas dos, baja un nivel. Acertar a los 10 minutos no sube el nivel: solo muestra que la recuerda del rato anterior.
- Una palabra pasa a aprendida de dos formas: la marca el usuario, o lo hacen las tarjetas al acertar en vista 5.
- Tarjetas nuevas por día: 20 al empezar, y el usuario puede cambiarlo.
- `progress` entra en el MVP y guarda cada repaso desde el principio: ese historial no se puede reconstruir después.
- Sin test de nivel propio: el usuario carga su nivel o su puntaje de EF SET, y a los 90 días la app le propone repetirlo.
- Fonética queda para después del MVP. Se reutiliza lo hecho en la app "Frases en inglés".
- LangChain4j en lugar de Spring AI, para no depender de Spring en la parte de IA.
- Contenido inicial: lecturas y mini historias propias de "Frases en inglés", y tarjetas nuevas con el formato del mazo de Anki (palabra adelante; atrás, significado y frase de ejemplo). No se copian frases ni audios de Essential English Words: tienen derechos de autor y el repo es público.
- La clave de IA de cada usuario se guarda cifrada con AES-GCM, que protege la confidencialidad y detecta si alguien la modificó. La clave maestra va en una variable de entorno, nunca en la base ni en el repo.
- Tests en `src/test`, separados por módulo: es lo que esperan Maven y los editores.

## Aprendizajes y errores a evitar
- (vacío por ahora)

## Preguntas abiertas
- (vacío por ahora)

## Próximos pasos
- AgentOps (2026-12-27): `sdd-clarify` ahora separa las dudas que bloquean de las que pueden esperar, porque la revisión de prueba (spec 000) las devolvió mezcladas. Al cerrar la spec 001, mirar con `/agentops 001` cuántos rechazos tienen el motivo "spec poco clara". No hay un valor anterior: la 001 es el punto de partida.
