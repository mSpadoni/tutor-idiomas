# MEMORY.md — Tutor de Idiomas
Memoria del proyecto entre sesiones. Máximo 50 líneas: resumí o borrá lo que ya no aporte. Sin claves ni datos personales.

## Estado actual
- Spec 001 (`specs/001-repaso-tarjetas/`): implementada y validada (2026-12-29). Está en la rama `spec-001-esperas-anki`; falta subirla y abrir el pull request a `main`.
- Spec 002: es un borrador viejo. Hay que reescribirlo con los pedidos de abajo antes de aprobarlo. Spec 003 (rediseño de las pantallas): borrador sin aprobar.

## Pedidos del usuario para la spec 002 (SIN APROBAR)
- Ver nuevas, falladas, para repasar y aprendidas, del mazo completo y de cada submazo.
- Mazo principal con submazos, como en Anki. Cambiar el límite de nuevas del principal pone ese mismo número en todos los submazos. Al estudiar el principal salen esas N en total, empezando por el primer submazo; al estudiar un submazo solo, las N salen de ese.
- Sumar nuevas solo por hoy (por ejemplo, 5 más) y poder estudiarlas desde un submazo.
- Ajustes a la derecha de cada mazo, como en Anki, para las nuevas y los repasos por día. Contradice el borrador de la 002 (RF-2, RF-4 y "Fuera de alcance").

## Decisiones (y por qué)
- Monolito modular, sin microservicios: trabaja una sola persona. Si más adelante se separa algo, el primer candidato es `speech`.
- Java y Spring Boot: el proyecto también sirve para aprenderlos y mostrarlos.
- `cards` es hexagonal porque tiene muchas reglas; `llm` y `speech`, porque dependen de servicios externos que cambian, fallan o se pagan. `users` y `reader` van en capas, y `progress` y `phonetics` en MVC, porque tienen pocas reglas.
- Esperas como en Anki (SM-2): cada tarjeta guarda su espera y su facilidad, que empieza en 2,50. "Bien" multiplica la espera por la facilidad, sin cambiarla: 1, 3, 8, 20, 50 y 120 días. El máximo es 120 y no 100 años, para no pasar casi un año sin ver una palabra. Reemplaza la tabla fija por nivel.
- Las tarjetas tienen tres botones juntos, al darlas vuelta: "Otra vez", "Bien" y "Ya la sé". Los dos primeros son como el usuario ya usa Anki; el tercero lo pidió para no repasar lo que ya sabe. "Bien" sube un nivel.
- "Otra vez" muestra la tarjeta 5 tarjetas después (antes: 10 minutos) y también al día siguiente. La espera vuelve a 1 día, la facilidad baja 0,20 (mínimo 1,30) y el nivel baja uno, una sola vez por sesión. Acertar en la repetición no cambia nada. La sesión termina cuando se acertaron todas. Toda tarjeta nueva pasa a vista 1 y vuelve mañana, aunque se falle. Con un fallo sin recuperar, "Ya la sé" se deshabilita.
- Contenido de las tarjetas: las 4929 palabras del Anki del usuario, con una frase propia y fija cada una (250 hechas en la spec 001; el resto va en la 002). Siete mazos; las gramaticales van en el de su puesto. Ni la lista ni el contenido van al repo público, porque la lista viene en parte de un mazo con derechos de autor.
- El audio de las tarjetas arranca solo y se puede apagar: excepción pedida por el usuario a la skill de UX.
- El progreso de Anki se trae cuando existan los usuarios, y solo a la cuenta del dueño del proyecto.
- El nivel va aparte de la espera: "Bien" sube uno, hasta vista 5. Una palabra pasa a aprendida solo si el usuario toca "Ya la sé", que pone la facilidad en 3 y multiplica la espera por 3, sin mínimo. Una aprendida que falla pasa a vista 5.
- Límites por día, independientes: nuevas, 20 al empezar (de 1 a 999); repasos, 999 fijo. En Anki, llegar al de repasos también frena las nuevas; acá no.
- Atraso: al acertar tarde, la próxima espera se acorta un 20 % (3 a 7 días) o un 40 % (8 o más); hasta 2 días no cambia. No toca la facilidad, para que unas vacaciones no dejen una marca permanente. El usuario quiere que las atrasadas vuelvan antes, al revés que en Anki. Ya no hay bajas de nivel ni registros de atraso.
- El día empieza a las 6:00 de la zona del usuario (lo pidió el usuario). Una sesión abierta a esa hora se mantiene y cuenta para el día en que empezó, para no cortarla a la mitad.
- Contador como el de Anki, debajo de la tarjeta y al lado de cada mazo: nuevas en azul, falladas en rojo y para repasar en verde. El color del nivel se ve solo en el lector.
- `progress` entra en el MVP y guarda cada repaso desde el principio: ese historial no se puede reconstruir después.
- Sin test de nivel propio: el usuario carga su nivel o su puntaje de EF SET, y a los 90 días la app le propone repetirlo.
- Fonética queda para después del MVP. Se reutiliza lo hecho en la app "Frases en inglés".
- LangChain4j en lugar de Spring AI, para no depender de Spring en la parte de IA.
- Contenido inicial: lecturas y mini historias propias de "Frases en inglés", y tarjetas nuevas con el formato del mazo de Anki (palabra adelante; atrás, significado y frase de ejemplo). No se copian frases ni audios de Essential English Words: tienen derechos de autor y el repo es público.
- La clave de IA de cada usuario se guarda cifrada con AES-GCM, que protege la confidencialidad y detecta si alguien la modificó. La clave maestra va en una variable de entorno, nunca en la base ni en el repo.
- Se trabaja por grupos de tareas relacionadas: el reviewer los revisa y el usuario los aprueba enteros, con un commit por tarea después. Así se revisa junto lo que va junto, y otro grupo puede avanzar en paralelo si no depende de él.
- Errores base en `shared/errors/` (400, 404 y 409) y un solo manejador, `ApiErrorHandler`: con uno por módulo, todos repetirían el mismo código. Cada módulo define solo los suyos, que heredan de esas bases.
- Lista del mazo (2026-12-28): al arrancar, la palabra que ya no está en el archivo se esconde y conserva su progreso (T8.0). El aviso que se desvanece y la línea "Último cambio del mazo" van en la spec 003, para no hacer pantallas que se van a rediseñar. Lo ya definido está en `specs/003-rediseno-pantallas/borrador.md`, sin aprobar.
- Idea del usuario para una spec futura (sin aprobar): editar las tarjetas desde la app, con la base como dueña del contenido y el archivo solo para la primera carga. Borrar una tarjeta seguiría siendo esconderla.
- Cada clase hace una sola cosa: lo pidió el usuario, para poder leerlas y cambiarlas fácil. Por eso `IntervalCalculator`, `CardMixer` y `CardListValidator` están separadas.

## Aprendizajes y errores a evitar
- `docker compose -f infra/docker-compose.yml down -v` borra la base con todo el progreso del usuario. Para apagarla sin perder nada: `down`, sin `-v`.

## Preguntas abiertas
- (vacío por ahora)

## Próximos pasos
- Pull request de la 001 a `main`; después reescribir la spec 002 y, al final, la 003.
- La skill `react-buenas-practicas` se usa en la spec 003, al hacer el frontend. Está solo en el worktree `.claude/worktrees/react-buenas-practicas`, sin commit: hay que sumarla antes.
- Mirar con `/agentops 001` cuántos rechazos tienen el motivo "spec poco clara": la 001 es el punto de partida para comparar las próximas.
