# Spec 001 — Repaso de tarjetas

Estado: aprobada

## Contexto y objetivo
El usuario estudia vocabulario en inglés con Anki y quiere hacerlo en su propia app, que después va a sumar lector y progreso. Esta versión tiene lo mínimo para estudiar de verdad: ver una palabra, darla vuelta, decir si la recordaba y dejar que la app decida cuándo vuelve, con las 250 palabras más frecuentes. Usa "Otra vez" y "Bien" en lugar de los cuatro botones de Anki, como ya lo tiene el usuario, y suma "Ya la sé". Deshacer, audio, tabla de estado y los demás mazos van en la spec 002.

## Usuarios / actores
- Un único usuario, sin login.

## Historias de usuario
- HU-1: Como estudiante quiero repasar las palabras que tocan hoy para recordarlas a largo plazo.
- HU-2: Como estudiante quiero que lo que fallé vuelva en la misma sesión para terminar habiendo acertado todo.
- HU-3: Como estudiante quiero marcar una palabra que ya sé para no repasarla desde cero.
- HU-4: Como estudiante quiero que las palabras que dejo atrasar bajen de nivel para volver a verlas más seguido.

## Definiciones
- **Hoy**: el día en la zona horaria del usuario (Buenos Aires para el usuario de prueba). Empieza a las 6:00 y termina a las 5:59 siguientes. **Mañana** es el día que sigue a hoy.
- **Nivel**: nueva, vista 1 a vista 5, o aprendida.
- **Espera**: días hasta el próximo repaso. Vista 1, 1; vista 2, 3; vista 3, 8; vista 4, 20; vista 5, 30; aprendida, 45 al llegar y 60 después, que es el máximo.
- **Pendiente**: tarjeta que no es nueva y cuyo próximo repaso es hoy o una fecha anterior.
- **Sesión**: las pendientes más las nuevas que corresponden al día en que empieza. Termina cuando la última respuesta de cada tarjeta es "Bien" o "Ya la sé", o en los casos de RF-14.
- **Repetición**: vuelta de una tarjeta fallada dentro de la misma sesión.
- **Contador**: tres números, como en Anki, con las tarjetas que faltan hoy: **nuevas** en azul, **falladas** que tienen que volver en la sesión en rojo y **para repasar** en verde. Cada tarjeta se cuenta en un solo número.
- **Fallo sin recuperar**: una tarjeta lo tiene desde que falla hasta que recibe un "Bien" en una sesión posterior. No vence.
- **Días de atraso**: días que pasaron desde la fecha del próximo repaso sin repasar la tarjeta. En las aprendidas, los 2 primeros no cuentan.
- **Tolerancia**: días de atraso que hacen falta para la próxima baja de nivel. Es 1 para la primera baja, 2 para la segunda, 4 para la tercera, 6 para la cuarta y 5 desde la quinta.

## Requisitos funcionales (criterios de aceptación en EARS)

### Contenido
- RF-1: EL SISTEMA incluye un mazo con una tarjeta por cada una de las 250 palabras más frecuentes (puestos 1 a 250), gramaticales incluidas y sin repetidas.
- RF-2: EL SISTEMA guarda en cada tarjeta la palabra, su pronunciación escrita (IPA), su significado en español, una única frase de ejemplo fija en inglés que usa la palabra y la traducción de esa frase. "In", "on" y "at" se enseñan con su significado de lugar, como estar dentro de una caja.
- RF-3: EL SISTEMA usa solo frases propias, escritas para esta app o tomadas del contenido propio del lector de frases. No se copian del mazo original ni de diccionarios.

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
- RF-16: CUANDO el usuario responde por primera vez una tarjeta nueva, con "Bien" o con "Otra vez", EL SISTEMA la pasa a vista 1 y programa el próximo repaso para mañana.
- RF-17: CUANDO el usuario responde "Bien" a una tarjeta de vista 1 a vista 5 que no falló en esta sesión, EL SISTEMA sube su nivel en uno (vista 5 pasa a aprendida) y programa el próximo repaso con la espera del nivel nuevo.
- RF-18: CUANDO el usuario responde "Bien" a una aprendida que no falló en esta sesión, EL SISTEMA la mantiene aprendida y programa el próximo repaso a 60 días, o a 45 si tenía un fallo sin recuperar.
- RF-19: CUANDO el usuario responde "Otra vez", EL SISTEMA vuelve a mostrar la tarjeta después de otras 5. SI quedan menos de 5, ENTONCES la muestra después de las que queden, sin tiempo de espera.
- RF-20: CUANDO falla una tarjeta que no es nueva y no tiene un fallo sin recuperar, EL SISTEMA mantiene su nivel, también si es aprendida, y programa el próximo repaso para mañana.
- RF-21: CUANDO falla una tarjeta con un fallo sin recuperar, EL SISTEMA baja su nivel en uno (aprendida pasa a vista 5), nunca menos que vista 1, y programa el próximo repaso para mañana.
- RF-22: CUANDO el usuario responde "Bien" en una repetición, EL SISTEMA da la tarjeta por terminada en esta sesión, sin subir su nivel y con el próximo repaso para mañana.

### Atraso
- RF-23: CUANDO los días de atraso de una tarjeta, fallada o no, llegan a su tolerancia, EL SISTEMA baja su nivel en uno, la mantiene pendiente, pasa a la tolerancia siguiente y cuenta los días para la próxima baja desde ese momento. Si no tenía bajas anteriores, una tarjeta en vista 5 baja 1, 3, 7 y 13 días después de la fecha, y una aprendida, 3, 5, 9, 15 y 20 días después.
- RF-24: CUANDO una tarjeta llega a vista 1, EL SISTEMA vuelve a empezar por la primera tolerancia. Una tarjeta en vista 1 no baja más.
- RF-25: CUANDO el usuario vuelve después de varios días, EL SISTEMA aplica las bajas por atraso antes de mostrar la tarjeta y antes de aplicar su respuesta.

### Ya la sé
- RF-26: CUANDO el usuario elige "Ya la sé", EL SISTEMA pasa la tarjeta a aprendida, la da por terminada en la sesión y programa el próximo repaso a 45 días, o a 60 si ya era aprendida.
- RF-35: MIENTRAS una tarjeta tiene un fallo sin recuperar, EL SISTEMA muestra "Ya la sé" deshabilitada.
- RF-27: SI la tarjeta marcada "Ya la sé" era nueva, ENTONCES EL SISTEMA la cuenta en el límite de nuevas de hoy.
- RF-28: EL SISTEMA muestra "Ya la sé" como un botón junto a "Otra vez" y "Bien", en ese orden: "Otra vez", "Bien", "Ya la sé".

### Historial
- RF-29: EL SISTEMA guarda cada respuesta y cada baja por atraso como un registro nuevo, con la tarjeta, el tipo ("Otra vez", "Bien", "Ya la sé" o "atraso"), el momento y el nivel antes y después. Ningún registro se modifica ni se borra.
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
- Falla en vista 3 y acierta en la repetición: sigue en vista 3. Si mañana acierta, pasa a vista 4; si falla, baja a vista 2.
- Lo mismo, pero vuelve con 4 días de atraso: la encuentra en vista 1, por las bajas de los días 1 y 3.
- Falla tres veces en vista 4 en la misma sesión: queda en vista 2 y vuelve mañana.
- Falla varias veces una tarjeta nueva: queda en vista 1 y vuelve mañana.
- Una aprendida falla una vez y acierta en la repetición: sigue aprendida y vuelve mañana. Si mañana acierta, vuelve a los 45 días; si falla, baja a vista 5 y vuelve al día siguiente.
- Una aprendida se repasa con 1 o 2 días de atraso: no baja. Con 3, baja a vista 5; con 20, llega a vista 1.
- Una tarjeta atrasada llega a vista 1 y falla: sigue en vista 1 y vuelve mañana.
- Se baja el límite a un número menor que las nuevas ya vistas hoy: no aparecen más nuevas hasta mañana.
- La app está abierta en dos lugares y se responde la misma tarjeta en ambos: cuenta la primera respuesta, y el segundo lugar se actualiza.
- Se terminaron las nuevas: la sesión tiene solo pendientes.

## Fuera de alcance
- Deshacer, audio, tabla de estado, los demás mazos y el límite de repasos: spec 002. Con 250 tarjetas nunca se llega a 999 repasos.
- Login y varios usuarios. El progreso de Anki se trae en ese momento, solo a la cuenta del dueño del proyecto.
- Calendario de repasos y racha. El historial se guarda desde ahora (RF-29).
- Funciones de IA e informar errores de una tarjeta desde la app: por ahora, el usuario los avisa al agente.
- Mostrar el nivel de la palabra con su color: va en el lector de frases.
- Crear, editar, borrar, buscar, suspender o posponer tarjetas.
- Una frase por cada significado común de la palabra, imágenes, tarjetas del español al inglés y uso sin conexión.

## Criterios de finalización
- Todos los RF tienen su test en verde.
- Las 250 tarjetas tienen todos los campos de RF-2 completos, y ninguna frase coincide con la del mazo original.
- El significado y la pronunciación se comprobaron en diccionarios reconocidos, y quedó anotado cuál se usó. La revisión de las frases por el usuario no bloquea la entrega.
- Demo en 375 px y en escritorio: repasar, fallar dos veces, usar "Ya la sé", salir y volver, y terminar la sesión.

## Dudas abiertas
- Ninguna.
