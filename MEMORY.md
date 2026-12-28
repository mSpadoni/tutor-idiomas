# MEMORY.md — Tutor de Idiomas
Memoria del proyecto entre sesiones. Máximo 50 líneas: resumí o borrá lo que ya no aporte. Sin claves ni datos personales.

## Estado actual
- Etapa de diseño: todavía no hay código. Rama de trabajo: `feature_base`.
- Listo: `AGENTS.md`, `docs/constitution.md`, comandos, skills, agentes, AgentOps y MCP.
- Spec 001 (`specs/001-repaso-tarjetas/`): es la activa y está aprobada. Su `plan.md` también está aprobado. `tasks.md` (10 tareas) está aprobado. Sigue `/sdd-implement T0.0`, de a una tarea por vez. JDK 25 y Maven 3.10.3 ya están instalados. La spec 002 (deshacer, audio, tabla de estado y los demás mazos) espera a que se implemente la 001: se dividió porque era demasiado para una sola.

## Decisiones (y por qué)
- Monolito modular, sin microservicios: trabaja una sola persona. Si más adelante se separa algo, el primer candidato es `speech`.
- Java y Spring Boot: el proyecto también sirve para aprenderlos y mostrarlos.
- `cards` es hexagonal porque tiene muchas reglas; `llm` y `speech`, porque dependen de servicios externos que cambian, fallan o se pagan.
- `users` y `reader` van en capas, y `progress` y `phonetics` en MVC, porque tienen pocas reglas.
- El nivel de cada palabra se guarda solo en `cards`, para que el lector y las tarjetas nunca muestren niveles distintos.
- Repaso por niveles, basado en Anki (cada acierto multiplica la espera por 2,5) pero más simple: vista 1, 1 día; vista 2, 3; vista 3, 8; vista 4, 20; vista 5, 30; aprendida, 45 y después 60. El usuario pidió un máximo de 2 meses (antes: 50, 125 y 150).
- Las tarjetas tienen tres botones juntos, al darlas vuelta: "Otra vez", "Bien" y "Ya la sé". Los dos primeros son como el usuario ya usa Anki; el tercero lo pidió para no repasar lo que ya sabe. "Bien" sube un nivel.
- "Otra vez" muestra la tarjeta 5 tarjetas después (antes: 10 minutos) y también al día siguiente. El primer fallo no baja el nivel; desde el segundo, cada uno baja uno, hasta vista 1, aunque hayan pasado varios días. Acertar en la repetición no sube el nivel. La sesión termina cuando se acertaron todas. Toda tarjeta nueva pasa a vista 1 y vuelve mañana, aunque se falle. Todo lo que se falla vuelve mañana, también una aprendida: si ahí acierta, pasa a 45 días. Con un fallo sin recuperar "Ya la sé" se deshabilita.
- Contenido de las tarjetas: las 4929 palabras del Anki del usuario, con una frase propia y fija cada una (250 en la spec 001 y el resto en la 002). Siete mazos; las gramaticales van en el de su puesto. Ni la lista ni el contenido van al repo público, porque la lista viene en parte de un mazo con derechos de autor.
- El audio de las tarjetas arranca solo y se puede apagar: excepción pedida por el usuario a la skill de UX.
- El progreso de Anki se trae cuando existan los usuarios, y solo a la cuenta del dueño del proyecto.
- Una palabra pasa a aprendida de dos formas: la marca el usuario, o lo hacen las tarjetas al acertar en vista 5.
- Límites por día, independientes: nuevas, 20 al empezar (de 1 a 999); repasos, 999 fijo. En Anki, llegar al de repasos también frena las nuevas; acá no.
- Atraso: una tarjeta que no se repasa baja sola. Vista 5, a los 1, 3, 7 y 13 días; aprendida, a los 3, 5, 9, 15 y 20, porque los 2 primeros días no cuentan. El usuario pidió que llegara a vista 1 a los 20 días y no a los 33. Queda en el historial con el tipo "atraso".
- El día empieza a las 6:00 de la zona del usuario (lo pidió el usuario). Una sesión abierta a esa hora se mantiene y cuenta para el día en que empezó, para no cortarla a la mitad.
- Contador como el de Anki, debajo de la tarjeta y al lado de cada mazo: nuevas en azul, falladas en rojo y para repasar en verde. El color del nivel se ve solo en el lector.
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
