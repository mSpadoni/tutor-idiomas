# Spec 001 — Repaso de tarjetas

Estado: implementada

## Contexto y objetivo
El usuario estudia vocabulario en inglés con Anki y quiere hacerlo en su propia app, que después va a sumar lector y progreso. Esta versión tiene lo mínimo para estudiar de verdad: ver una palabra, darla vuelta, decir si la recordaba y dejar que la app decida cuándo vuelve, con las 250 palabras más frecuentes. Usa "Otra vez" y "Bien" en lugar de los cuatro botones de Anki, como ya lo tiene el usuario, y suma "Ya la sé". Deshacer, audio, tabla de estado y los demás mazos van en la spec 002.

## Usuarios / actores
- Un único usuario, sin login.

## Historias de usuario
- HU-1: Como estudiante quiero repasar las palabras que tocan hoy para recordarlas a largo plazo.
- HU-2: Como estudiante quiero que lo que fallé vuelva en la misma sesión para terminar habiendo acertado todo.
- HU-3: Como estudiante quiero marcar una palabra que ya sé para que vuelva con menos frecuencia.
- HU-4: Como estudiante quiero que las palabras que me cuestan o que dejo atrasar vuelvan más seguido.
- HU-5: Como estudiante quiero que el mazo se actualice cuando corrijo la lista de palabras, sin perder mi progreso, para no estudiar palabras mal escritas.

## Definiciones
- **Hoy**: el día en la zona horaria del usuario (Buenos Aires para el usuario de prueba). Empieza a las 6:00 y termina a las 5:59 siguientes. **Mañana** es el día que sigue a hoy.
- **Nivel**: nueva, vista 1 a vista 5, o aprendida. Cambia con cada respuesta (RF-37) y no depende de la espera ni de la facilidad.
- **Espera**: días entre un repaso y el próximo. Es propia de cada tarjeta, va de 1 a 120 y se redondea al entero más cercano (la mitad, hacia arriba).
- **Facilidad**: número por el que se multiplica la espera al acertar. Es propia de cada tarjeta, empieza en 2,50 y va de 1,30 a 3,00.
- **Pendiente**: tarjeta que no es nueva y cuyo próximo repaso es hoy o una fecha anterior.
- **Sesión**: las pendientes más las nuevas que corresponden al día en que empieza. Termina cuando la última respuesta de cada tarjeta es "Bien" o "Ya la sé", o en los casos de RF-14.
- **Repetición**: vuelta de una tarjeta fallada dentro de la misma sesión.
- **Contador**: tres números, como en Anki, con las tarjetas que faltan hoy: **nuevas** en azul, **falladas** que tienen que volver en la sesión en rojo y **para repasar** en verde. Cada tarjeta se cuenta en un solo número.
- **Fallo sin recuperar**: una tarjeta lo tiene desde que falla hasta que recibe un "Bien" en una sesión posterior. No vence.
- **Días de atraso**: días que pasaron desde la fecha del próximo repaso hasta hoy.
- **Lista del mazo**: las palabras y su contenido, escritos fuera de la app. La app la lee cada vez que arranca. La palabra identifica a la tarjeta: si cambia cómo está escrita, es otra tarjeta.
- **Oculta**: tarjeta que estuvo en el mazo y cuya palabra ya no está en la lista.

## Requisitos funcionales (criterios de aceptación en EARS)

### Contenido
- RF-1: EL SISTEMA incluye un mazo con una tarjeta por cada una de las 250 palabras más frecuentes (puestos 1 a 250), gramaticales incluidas y sin repetidas.
- RF-2: EL SISTEMA guarda en cada tarjeta la palabra, su pronunciación escrita (IPA), su significado en español, una única frase de ejemplo fija en inglés que usa la palabra y la traducción de esa frase. "In", "on" y "at" se enseñan con su significado de lugar, como estar dentro de una caja.
- RF-3: EL SISTEMA usa solo frases propias, escritas para esta app o tomadas del contenido propio del lector de frases. No se copian del mazo original ni de diccionarios.

### Cambios en la lista del mazo
- RF-41: CUANDO la app arranca con una lista sin errores, EL SISTEMA deja en el mazo exactamente las palabras de la lista: agrega como nuevas las que nunca estuvieron y oculta las que ya no están. SI de una palabra cambia solo otro dato, como la frase o el significado, ENTONCES lo actualiza y la tarjeta conserva su progreso.
- RF-42: MIENTRAS una tarjeta está oculta, EL SISTEMA no la muestra ni la cuenta en el contador, en las pendientes, en las nuevas por ver ni en la fecha del próximo repaso, y la saca de la sesión abierta si le faltaba responderla o volver a mostrarla por un fallo. Conserva su progreso y todo su historial.
- RF-43: CUANDO la palabra de una tarjeta oculta vuelve a la lista, EL SISTEMA la muestra otra vez con el nivel, la espera, la facilidad, el fallo sin recuperar y la fecha del próximo repaso que tenía.
- RF-47: SI la lista falta cuando la app arranca, ENTONCES EL SISTEMA conserva el mazo como estaba. Solo si el mazo está vacío carga las 10 tarjetas de muestra.
- RF-49: SI la lista está, pero vacía o con errores, ENTONCES EL SISTEMA no arranca, dice en el mensaje de arranque qué hay que corregir y en qué tarjeta, si es de una, y no cambia nada del mazo ni del progreso. Tampoco carga las tarjetas de muestra. Es un error que la lista no se pueda leer, que a una tarjeta le falte su puesto o un dato de RF-2, o que se repita una palabra o un puesto. No lo es que tenga más o menos de 250 palabras.

### Sesión
- RF-4: CUANDO el usuario abre el repaso, EL SISTEMA arma la sesión con todas las pendientes y con nuevas hasta completar el límite diario.
- RF-5: EL SISTEMA presenta las nuevas de la más frecuente a la menos frecuente, y las pendientes de la fecha más antigua a la más reciente.
- RF-6: EL SISTEMA intercala las nuevas entre las pendientes de forma pareja: la cantidad de pendientes entre una nueva y la siguiente varía como máximo en 1.
- RF-7: EL SISTEMA ofrece un límite de 20 nuevas por día y permite cambiarlo por un número entero de 1 a 999.
- RF-8: CUANDO el usuario sube el límite de nuevas, EL SISTEMA agrega en el momento las nuevas que falten, aunque la sesión de hoy ya haya terminado. No agrega repasos.
- RF-9: MIENTRAS hay una sesión en curso, EL SISTEMA muestra el contador debajo de la tarjeta, marca el número del grupo al que pertenece la tarjeta actual y lo actualiza con cada respuesta.
- RF-10: CUANDO aparece una tarjeta, EL SISTEMA muestra solo la palabra, el contador y la acción para darla vuelta.
- RF-11: CUANDO el usuario da vuelta la tarjeta, EL SISTEMA muestra además la pronunciación, la frase, el significado, la traducción y los botones "Otra vez", "Bien" y "Ya la sé". Antes de eso no permite responder con esos botones.
- RF-12: CUANDO el usuario entra a la app, EL SISTEMA muestra el mazo con su nombre, su contador al lado y la acción para empezar o seguir el repaso.
- RF-13: CUANDO el usuario sale y vuelve a entrar el mismo día, EL SISTEMA sigue la sesión desde la tarjeta en la que estaba.
- RF-14: CUANDO cambia el día con una sesión abierta, EL SISTEMA la mantiene con las mismas tarjetas hasta que el usuario la complete o salga, y como máximo hasta el cambio de día siguiente. Después arma la sesión del día nuevo.
- RF-36: MIENTRAS una sesión se mantiene después del cambio de día, EL SISTEMA cuenta sus respuestas, su límite de nuevas y el atraso con el día en que empezó.
- RF-15: CUANDO termina la sesión porque se acertaron todas las tarjetas, EL SISTEMA indica cuántas se repasaron y cuándo es el próximo repaso.

### Respuestas y niveles
- RF-16: CUANDO el usuario responde por primera vez una tarjeta nueva, con "Bien" o con "Otra vez", EL SISTEMA la pasa a vista 1, le asigna una espera de 1 día y una facilidad de 2,50, y programa el próximo repaso para mañana. Los demás fallos de esa sesión no cambian esos valores.
- RF-17: CUANDO el usuario responde "Bien" a una tarjeta que no es nueva y que no falló en esta sesión, EL SISTEMA multiplica su espera por su facilidad y programa el próximo repaso con el resultado. La espera nueva es al menos 1 día mayor que la anterior, pero nunca pasa de 120. "Bien" no cambia la facilidad.
- RF-19: CUANDO el usuario responde "Otra vez", EL SISTEMA vuelve a mostrar la tarjeta después de otras 5. SI quedan menos de 5, ENTONCES la muestra después de las que queden, sin tiempo de espera.
- RF-20: CUANDO falla por primera vez en la sesión una tarjeta que no es nueva, EL SISTEMA vuelve su espera a 1 día, baja su facilidad en 0,20, nunca menos que 1,30, y programa el próximo repaso para mañana. Los demás fallos de esa sesión no cambian su facilidad ni su nivel.
- RF-22: CUANDO el usuario responde "Bien" en una repetición, EL SISTEMA da la tarjeta por terminada en esta sesión, sin cambiar su nivel, su espera ni su facilidad y con el próximo repaso para mañana.
- RF-37: CUANDO se aplica RF-17, EL SISTEMA sube el nivel de la tarjeta en uno, hasta vista 5; una aprendida sigue aprendida. CUANDO se aplica RF-20, lo baja en uno, hasta vista 1; una aprendida pasa a vista 5. Una tarjeta pasa a aprendida solo con "Ya la sé".

### Atraso
- RF-23: CUANDO el usuario responde "Bien" a una tarjeta del caso RF-17 con atraso, EL SISTEMA acorta la espera que resulta de RF-17, después de aplicar el máximo de 120: con 1 o 2 días no cambia, de 3 a 7 la reduce un 20 % y con 8 o más un 40 %. Se redondea una sola vez, al final. En estos dos casos la espera puede quedar igual o menor que la anterior, pero nunca menos que 1 día. La facilidad no cambia y el nivel sube igual, según RF-37.
- RF-39: MIENTRAS una tarjeta está atrasada y sin responder, EL SISTEMA la mantiene pendiente, sin cambiar su nivel, su espera ni su facilidad. El atraso de una tarjeta no afecta a las demás: las que no tocaban en los días perdidos siguen igual.
- RF-40: SI una tarjeta atrasada falla o se marca "Ya la sé", ENTONCES EL SISTEMA aplica solo RF-20 o RF-26, sin descontar además el atraso.

### Ya la sé
- RF-26: CUANDO el usuario elige "Ya la sé", EL SISTEMA pasa la tarjeta a aprendida, sube su facilidad a 3,00, multiplica su espera por 3, sin pasar de 120 días, la da por terminada en la sesión y programa el próximo repaso con el resultado. Una tarjeta nueva cuenta como si su espera fuera de 1 día. No hay una espera mínima.
- RF-35: MIENTRAS una tarjeta tiene un fallo sin recuperar, EL SISTEMA muestra "Ya la sé" deshabilitada.
- RF-27: SI la tarjeta marcada "Ya la sé" era nueva, ENTONCES EL SISTEMA la cuenta en el límite de nuevas de hoy.
- RF-28: EL SISTEMA muestra "Ya la sé" como un botón junto a "Otra vez" y "Bien", en ese orden: "Otra vez", "Bien", "Ya la sé".

### Historial
- RF-29: EL SISTEMA guarda cada respuesta como un registro nuevo, con la tarjeta, el tipo ("Otra vez", "Bien" o "Ya la sé"), el momento, y el nivel, la espera y la facilidad antes y después. Ningún registro se modifica ni se borra.
- RF-30: SI la misma respuesta llega más de una vez, ENTONCES EL SISTEMA la registra una sola vez.

### Errores
- RF-31: SI no se puede guardar una respuesta, ENTONCES EL SISTEMA lo avisa, no pasa a la tarjeta siguiente y permite reintentar.
- RF-32: SI el usuario cierra la app con una respuesta sin guardar, ENTONCES EL SISTEMA vuelve a mostrar esa tarjeta sin responder cuando entra de nuevo.
- RF-33: SI no se pueden cargar las tarjetas, ENTONCES EL SISTEMA lo avisa y permite reintentar.
- RF-34: SI el límite de nuevas ingresado no es un número entero de 1 a 999, ENTONCES EL SISTEMA lo rechaza, dice qué valores acepta y conserva el anterior.

## Requisitos no funcionales
- Interfaz en español; las palabras y frases en inglés se identifican como tales para los lectores de pantalla.
- Se usa en celular (375 px) y escritorio. Los tres botones quedan abajo, siempre en el mismo lugar, separados entre sí, y miden 44 × 44 px o más.
- Cumple WCAG 2.2 AA y todo el repaso se puede hacer con el teclado. Cada número del contador se identifica también con texto, no solo por el color.
- La lista de palabras y el contenido de las tarjetas no se publican en el repositorio, que es público.
- Excepción temporal aceptada: la constitución pide probar el acceso a datos de otro usuario. Acá hay uno solo, así que esa prueba se agrega con el login.
- Riesgo aceptado: sin login, quien pueda abrir la app puede ver y cambiar el progreso.

## Casos límite
- No hay pendientes ni nuevas para hoy: se muestra que está al día y cuándo es el próximo repaso.
- La única tarjeta que queda se falla: vuelve a aparecer enseguida, hasta acertarla.
- Falla a las 23:55 y acierta a las 00:05: es el mismo día y la misma sesión, y vuelve a partir de las 6:00.
- Una sesión empieza a las 5:50 y sigue a las 6:10: es la misma, y todas sus respuestas cuentan para el día anterior. Una tarjeta que falla a las 6:05 vuelve en la sesión del día que empezó a las 6:00.
- El usuario sale a las 5:55 sin terminar y vuelve a las 6:10: empieza la sesión del día nuevo.
- Falla en vista 4, con una espera de 20 días y una facilidad de 2,50, y acierta en la repetición: queda en vista 3, con facilidad 2,30, y vuelve mañana. Si mañana acierta, pasa a vista 4 y vuelve a los 2 días; si falla, baja a vista 2, con facilidad 2,10, y vuelve al día siguiente.
- Lo mismo, pero vuelve con 4 días de atraso y acierta: pasa a vista 4, la facilidad sigue en 2,30 y vuelve a los 2 días.
- Falla tres veces la misma tarjeta en una sesión: el nivel y la facilidad bajan una sola vez, y vuelve mañana.
- Falla varias veces una tarjeta nueva: queda en vista 1, con facilidad 2,50, y vuelve mañana.
- Una aprendida con facilidad 3,00 falla: pasa a vista 5, con facilidad 2,80, y vuelve mañana. Si mañana acierta, sigue en vista 5 y vuelve a los 3 días. Vuelve a ser aprendida solo si el usuario elige "Ya la sé".
- Una aprendida con una espera de 120 días se acierta con atraso: sigue aprendida, con la misma facilidad, y vuelve a los 96 días si fueron de 3 a 7, o a los 72 si fueron 8 o más.
- Acierta con una espera de 20 días y una facilidad de 2,50: a tiempo o con 1 o 2 días de atraso, vuelve a los 50 días; con 3 a 7, a los 40; con 8 o más, a los 30.
- Acierta siempre a tiempo desde que es nueva: las esperas son 1, 3, 8, 20, 50 y 120 días. Llega a vista 5 con la de 50 y se queda en ese nivel.
- Tiene una facilidad de 2,30, por un fallo, y acierta siempre a tiempo: las esperas son 1, 2, 5, 12, 28, 64 y 120 días, y la facilidad sigue en 2,30.
- Acierta con una espera de 120 días: vuelve a los 120.
- Acierta con una espera de 1 día y una facilidad de 1,30: vuelve a los 2 días.
- Elige "Ya la sé" en una nueva: pasa a aprendida y vuelve a los 3 días. Si después acierta siempre a tiempo, las esperas son 9, 27, 81 y 120 días.
- Elige "Ya la sé" con una espera de 50 días: vuelve a los 120.
- Vuelve después de varias semanas sin estudiar: cada tarjeta descuenta su atraso una sola vez, al responderla.
- No estudia durante 4 días: las tarjetas que tocaban el primero tienen 4 días de atraso y su espera se acorta al acertarlas; las que tocaban el tercero tienen 2 y no cambian; las que tocan más adelante siguen en su fecha.
- Se baja el límite a un número menor que las nuevas ya vistas hoy: no aparecen más nuevas hasta mañana.
- La app está abierta en dos lugares y se responde la misma tarjeta en ambos: cuenta la primera respuesta, y el segundo lugar se actualiza.
- Se terminaron las nuevas: la sesión tiene solo pendientes.
- Se corrige "hause" por "house" en la lista y se reinicia la app: "hause" queda oculta con su progreso y "house" aparece como nueva, sin nada del progreso de "hause".
- Se saca una palabra sin querer y se vuelve a poner: sigue donde estaba. Si su fecha ya pasó, está pendiente y se le aplica el atraso como a cualquier otra. Si nunca se había respondido, sigue siendo nueva.
- La app arranca primero con las 10 tarjetas de muestra y después con la lista de 250: el mazo queda con las 250. Las de muestra que están en la lista conservan su progreso y las demás se ocultan.
- Se corrige solo la frase de una palabra en vista 3: sigue en vista 3, con la frase nueva.
- La lista está vacía, o a "house" le falta la traducción: la app no arranca y el mensaje dice qué corregir. Al corregirla y arrancar de nuevo, el mazo se actualiza y el progreso está intacto.
- La lista tiene varios cambios bien hechos y una sola tarjeta con un error: no se aplica ninguno hasta corregirla.
- La lista está vacía y el mazo también: la app no arranca. Las 10 de muestra son solo para cuando la lista falta.
- La pantalla estaba abierta y la app no arrancó por un error en la lista: al cargar el mazo se ve el error de RF-33. El detalle de qué corregir está solo en el mensaje de arranque.
- Sale una palabra que faltaba responder en la sesión abierta: deja la sesión y el contador baja. Si era la que estaba a la vista, la sesión sigue con la próxima. Si era la única que faltaba, la sesión termina.
- Sale una palabra que ya se respondió hoy: esa respuesta sigue contando en el historial, en el límite de nuevas de hoy y en la cantidad de repasadas.
- Entra una palabra cuando ya hay una sesión armada: puede aparecer desde la sesión siguiente, según el orden y el límite de siempre, o antes si se sube el límite (RF-8).
- La pantalla de repaso quedó abierta con una palabra que salió del mazo y se la responde: la respuesta no se registra y la pantalla se actualiza.

## Fuera de alcance
- Deshacer, audio, tabla de estado, los demás mazos y el límite de repasos: spec 002. Con 250 tarjetas nunca se llega a 999 repasos.
- Login y varios usuarios. El progreso de Anki se trae en ese momento, solo a la cuenta del dueño del proyecto.
- Calendario de repasos y racha. El historial se guarda desde ahora (RF-29).
- Funciones de IA e informar errores de una tarjeta desde la app: por ahora, el usuario los avisa al agente.
- Mostrar el nivel de la palabra con su color: va en el lector de frases.
- Crear, editar, borrar, buscar, suspender o posponer tarjetas desde la app. La lista del mazo se corrige fuera de ella.
- Pasar el progreso de una palabra mal escrita a la corregida, y actualizar el mazo sin reiniciar la app.
- Avisar en la pantalla qué palabras entraron o salieron del mazo: spec 003, con el rediseño de las pantallas. Eran RF-44, 45, 46, 48 y 50; esos números no se reutilizan.
- Notificaciones: se ven cuando haya usuarios.
- Una frase por cada significado común de la palabra, imágenes, tarjetas del español al inglés y uso sin conexión.

## Criterios de finalización
- Todos los RF tienen su test en verde.
- Las 250 tarjetas tienen todos los campos de RF-2 completos, y ninguna frase coincide con la del mazo original.
- El significado y la pronunciación se comprobaron en diccionarios reconocidos, y quedó anotado cuál se usó. La revisión de las frases por el usuario no bloquea la entrega.
- Demo en 375 px y en escritorio: repasar, fallar dos veces, usar "Ya la sé", salir y volver, y terminar la sesión.
- Demo del cambio de lista: corregir una palabra, reiniciar la app y comprobar que la vieja no aparece, que la nueva entra como nueva y que el mazo tiene exactamente las palabras de la lista.
- Demo de la lista con errores: borrar un dato de una tarjeta, ver que la app no arranca y dice cuál es, corregirlo y comprobar que el progreso sigue igual.

## Dudas abiertas
- Ninguna.
