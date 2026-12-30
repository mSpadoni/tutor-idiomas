# MEMORY.md — Tutor de Idiomas
Memoria del proyecto entre sesiones. Máximo 50 líneas: resumí o borrá lo que ya no aporte. Sin claves ni datos personales.

## Estado actual
- Spec 001 (`specs/001-repaso-tarjetas/`): implementada, validada y unida a `main` (2026-12-29).
- Spec 002 (`specs/002-deshacer-audio-mazos/`, rama `spec-002-mazos-ajustes`): APROBADA por el usuario el 2026-12-30, solo del servidor. Ese día se simplificó al revisar el plan (salieron RF-63, 69 y 70). Un revisor miró la spec y el plan ese día: 10 hallazgos, ya corregidos en el plan. El usuario decidió que cambiar un límite también se deshace (RF-31) y que reactivar cuenta para el día en que se hace (RF-64). El plan está aprobado (2026-12-30). Las tareas también (15, en 7 grupos). Spec 003 (rediseño de las pantallas): borrador sin aprobar.

## Decisiones del usuario para la spec 002
- El límite de nuevas es permanente y uno solo para todos los mazos: si lo sube de 10 a 15, hoy estudia 5 más y mañana empieza con 15. Lo hecho en un submazo descuenta también del principal, que toma las nuevas por orden de submazo. Estudiar un submazo solo no lo frena el principal. Se cuenta por tarjeta, no por significado.
- Límites de nuevas y de repasos separados, SIN tope combinado (se descartó el "tope del día"): así siempre hay nuevas y repasos. El de repasos es uno para todos los mazos en conjunto. Van de 1 a 999; empiezan en 20 y 999.
- Lo respondido se comparte entre mazos, pero una fallada se repite solo en el mazo donde falló. Una sesión no termina NUNCA con falladas sin acertar.
- Ningún mazo bloquea a otro, tampoco al día siguiente (reemplaza la regla de terminar primero la sesión anterior). El principal es la sesión diaria: al día siguiente quedan solo las falladas (rojo) y los repasos (verde). Las nuevas NO se acumulan nunca: cada día da las del límite, como en Anki (lo decidió el 2026-12-30 y reemplaza al 8 + 10 = 18). Un submazo a medias se reinicia al cambiar el día, salvo que lo siga sin salir. Una fallada se puede suspender, pero no posponer. Lo dedujo el planner: toda fallada pasa en rojo al principal; los repasos que quedan siguen pendientes, pero no agrandan el límite del día siguiente. Tablas: oculta, suspendida y pospuesta son tres booleanos en la tarjeta; el orden y la tarjeta actual se calculan (lo decidió el usuario).
- Una tarjeta por palabra, con sus significados comunes (hasta 5) y una frase por cada uno. Los elige el agente, sin aprobación previa; el usuario los corrige mientras usa la app, en el archivo de tarjetas. Las 250 se revisan en esta spec.
- Suspender es "no quiero aprenderla": no cuenta en el total ni en los porcentajes, y al reactivarla vuelve como nueva y ocupa lugar en las nuevas; con la sesión empezada, entra mañana. El historial no se borra. Posponer: hasta mañana, entra otra y cuenta como atraso.
- Deshacer: cada toque deshace un paso más, hasta la primera acción del día y en cualquier mazo; también suspender, posponer y reactivar. "Aprobadas" son las aprendidas.
- Fechas como en Anki: sus rangos, sorteo que prefiere los días con menos tarjetas y, un poco, los cercanos. Se guarda la espera ya variada y se multiplica esa. En 120 queda fija.
- Audio: va entero en la 003, también la parte del servidor (lo decidió el usuario el 2026-12-30). Lo ya definido está en su borrador.
- Copia de seguridad: en la 002 va un comando para hacerla antes de actualizar y otro para recuperarla; se guardan las 2 más recientes. Automática o desde la app: más adelante, sin fecha. Hasta que exista el comando, ni la base ni `content/cards.json` tienen copia.
- Para el plan: el usuario pidió el patrón Strategy para la variación de fechas. Imitar la idea de Anki, NO copiar su código (lo pidió el usuario). El azar entra como parámetro, para que el cálculo siga siendo una función pura.

## Decisiones (y por qué)
- Investigación antes de la spec (2026-12-30): la hace el planner con `sdd-research`, solo en funcionalidades nuevas o importantes. Por ahora no es un agente aparte: primero se prueba si sirve. Máximo 3 ideas, para no agrandar cada spec.
- La 002 no se divide en dos specs: si queda grande, se separa en grupos de tareas. No se hace la detección de tarjetas difíciles. Los atajos de teclado (espacio, 1 y 2) y el botón de ajustes de cada mazo van en la 003.
- Las 4679 tarjetas que faltan no se escriben hasta aprobar el formato de varias frases, para no hacerlas dos veces.
- Monolito modular, sin microservicios: trabaja una sola persona. Si más adelante se separa algo, el primer candidato es `speech`. Java y Spring Boot: el proyecto también sirve para aprenderlos y mostrarlos.
- `cards` es hexagonal porque tiene muchas reglas; `llm` y `speech`, porque dependen de servicios externos que cambian, fallan o se pagan. `users` y `reader` van en capas, y `progress` y `phonetics` en MVC, porque tienen pocas reglas.
- Esperas como en Anki (SM-2): "Bien" multiplica la espera por la facilidad (2,50 al empezar): 1, 3, 8, 20, 50 y 120 días (con la 002, solo si la variación no las mueve). El máximo es 120, para no pasar casi un año sin ver una palabra. Tres botones: "Otra vez", "Bien" y "Ya la sé". Las reglas completas están en la skill `fechas-y-repasos`.
- Contenido: las 4929 palabras del Anki del usuario, en siete mazos, con frases propias (250 hechas). Las gramaticales van en el de su puesto. Ni la lista ni el contenido van al repo público, porque la lista viene en parte de un mazo con derechos de autor. No se copian frases ni audios de Essential English Words. Las lecturas salen de "Frases en inglés", del usuario.
- El audio de las tarjetas arranca solo y se puede apagar: excepción pedida por el usuario a la skill de UX.
- El progreso de Anki se trae cuando existan los usuarios, y solo a la cuenta del dueño del proyecto.
- Atraso: acorta la próxima espera, pero no toca la facilidad, para que unas vacaciones no dejen una marca permanente. El usuario quiere que las atrasadas vuelvan antes, al revés que en Anki.
- El día empieza a las 6:00 de la zona del usuario (lo pidió él). Una sesión abierta a esa hora se mantiene y cuenta para el día en que empezó, mientras no salga.
- Contador como el de Anki, al lado de cada mazo: nuevas en azul, falladas en rojo y para repasar en verde. El color del nivel se ve solo en el lector.
- `progress` guarda cada repaso desde el principio: ese historial no se puede reconstruir después.
- Sin test de nivel propio: el usuario carga su nivel o su puntaje de EF SET, y a los 90 días la app le propone repetirlo. Fonética queda para después del MVP y reutiliza lo hecho en "Frases en inglés".
- LangChain4j en lugar de Spring AI, para no depender de Spring en la parte de IA. La clave de IA de cada usuario se cifra con AES-GCM, que además detecta si alguien la modificó; la clave maestra va en una variable de entorno, nunca en la base ni en el repo.
- Se trabaja por grupos de tareas: el reviewer los revisa y el usuario los aprueba enteros, con un commit por tarea después. Otro grupo puede avanzar en paralelo si no depende de él.
- Errores base en `shared/errors/` y un solo manejador, `ApiErrorHandler`: con uno por módulo, todos repetirían el mismo código. Cada clase hace una sola cosa: lo pidió el usuario.
- Lista del mazo: al arrancar, la palabra que ya no está en el archivo se esconde y conserva su progreso. El aviso de cambios va en la 003. Idea sin aprobar: editar las tarjetas desde la app, con la base como dueña del contenido.

## Aprendizajes y errores a evitar
- `docker compose -f infra/docker-compose.yml down -v` borra la base con todo el progreso del usuario. Para apagarla sin perder nada: `down`, sin `-v`.
- Las dudas se le muestran al usuario todas juntas, en lista numerada, y después de que termine el reviewer: lo pidió el 2026-12-30.

## Próximos pasos
- Que el usuario haga commit de lo pendiente. Después, el grupo 0 de la 002, que empieza por la copia de seguridad: hasta T6.1 no se toca la base real. En T0.1, actualizar la skill `fechas-y-repasos` (variación, espera guardada, límite de repasos, falladas por mazo y lo que pasa al día siguiente, que hoy contradice), y al final la 003, con sus propias dudas en el borrador.
- La skill `react-buenas-practicas` se usa en la 003. Está solo en el worktree `.claude/worktrees/react-buenas-practicas`, sin commit: hay que sumarla antes. Mirar con `/agentops 001` cuántos rechazos tienen el motivo "spec poco clara", para comparar.
