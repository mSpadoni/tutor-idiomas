# En simple — Spec 002: Mazos, ajustes, deshacer y significados en el servidor

## La spec
Hoy tenés un solo mazo con 250 palabras. Con esta spec sumás casi todo lo que usás de Anki: submazos, límites, deshacer, suspender, posponer, fechas que varían y una frase por cada significado.

Acá se hace **solo la parte del servidor**, el programa que guarda los datos y decide qué tarjeta toca (como tu API de Express). Los botones y las pantallas nuevas van en la spec 003. Mientras tanto, lo nuevo lo probás desde una página de prueba: una página del servidor, con cada función descrita en español, donde elegís una acción, la ejecutás y ves qué responde. Tus pantallas de hoy siguen andando, con el mazo completo.

La aprobaste el 2026-12-30. Al final quedan algunos detalles que se dedujeron de tus respuestas.

### Qué cambió con tus últimas respuestas
- Las nuevas que dejás sin hacer no se suman al otro día. Es lo último que me contestaste.
- Ya no hay que terminar la sesión de ayer para empezar la de hoy. Entrás al mazo que quieras, siempre.
- Al día siguiente te esperan solo las falladas, en rojo, y los repasos, en verde.
- Un submazo que dejaste a medias empieza de cero al otro día. Lo que ya respondiste ahí no se pierde.
- Una fallada nunca se olvida: al otro día te espera en rojo en el principal.

### Mazo principal y submazos
Vas a tener siete submazos: palabras 1 a 250, 251 a 500, 501 a 1000, 1001 a 1500, 1501 a 2000, el resto del vocabulario, y entrevistas y trabajo. El principal no tiene tarjetas propias: junta las de todos. Es tu sesión diaria, y los submazos los estudiás aparte, cuando quieras.

De cada uno ves cuántas nuevas te tocan hoy, cuántas fallaste y tienen que volver, cuántas te quedan para repasar y cuántas aprendiste, que son las que vos llamás aprobadas. También el total, los porcentajes y cuántos días te faltan para ver todas las nuevas. Si te quedan 230 y ves 20 por día, son 12 días.

Por ahora vas a ver un solo submazo, porque las 250 tarjetas escritas son todas del primero. Los otros aparecen cuando tengan tarjetas.

### Cuántas ves por día
Hay dos números, y ninguno le saca lugar al otro:

- **Límite de nuevas:** empieza en 20.
- **Límite de repasos:** empieza en 999, o sea que al principio no te frena.

Los dos aceptan de 1 a 999 y quedan guardados hasta que los cambies. Con 20 nuevas por día queda así:

| Repasos que tenés | Límite de repasos | Repasos que ves | Nuevas que ves | Total |
|---|---|---|---|---|
| 90 | 50 | 50 | 20 | 70 |
| 90 | 999 | 90 | 20 | 110 |
| 15 | 50 | 15 | 20 | 35 |
| 0, el primer día | 50 | 0 | 20 | 20 |

Con 50, los otros 40 quedan para después y se van atrasando: ves primero los más viejos. Anki también tiene un límite de repasos, pero ahí, si no tocás los ajustes, puede frenar a las nuevas. Acá no: siempre ves nuevas, mientras te queden.

**Las nuevas se cuentan por mazo**, y por tarjeta: "right" tiene dos significados y gasta un solo lugar. El principal toma las del primer submazo que tenga y, si no alcanzan, completa con el siguiente. Con 20 por día, si al submazo 1 le quedan 12, te da esas 12 y 8 del submazo 2. Después el submazo 1 queda en 0, y el 2 todavía te ofrece 12 más. Que hayas terminado el principal no te impide estudiarlas.

Lo que hacés en un submazo descuenta también del principal, pero no de los otros. Un ejemplo con 10 nuevas por día y submazos a los que les sobran:

| Qué hacés | Principal | Submazo 1 | Submazo 2 |
|---|---|---|---|
| Empieza el día | 10 | 10 | 10 |
| Estudiás las 10 del principal, que salen del submazo 1 | 0 | 0 | 10 |
| Subís el límite a 30 | 20 | 20 | 30 |
| Estudiás las 20 del principal | 0 | 0 | 30 |
| Al día siguiente | 30 | 30 | 30 |

**Los repasos se cuentan todos juntos.** Un repaso hecho en cualquier mazo gasta el límite de todos. Un ejemplo con el límite en 50, 60 repasos en el submazo 1 y 30 en el 2:

| Qué hacés | Principal | Submazo 1 | Submazo 2 |
|---|---|---|---|
| Empieza el día | 50 | 50 | 30 |
| Hacés 20 del submazo 1 | 30 | 30 | 30 |
| Hacés los 30 del submazo 2 | 0 | 0 | 0 |

Al submazo 1 le quedaron 40 repasos sin ver. No se pierden: siguen pendientes para mañana. Si querés verlos hoy, subís el límite de repasos.

### Falladas y paso de un mazo a otro
Podés empezar por cualquier mazo y pasar de uno a otro cuando quieras. Lo que respondés se comparte: si acertaste "house" en el principal, el submazo 1 no te la vuelve a preguntar hoy.

Las falladas no se comparten. Fallás "house" en el principal y vuelve ahí, 5 tarjetas después, hasta que la aciertes. Si en el medio te vas al submazo 1, no aparece, pero en el principal te sigue esperando en rojo. Cuando la acertás, no la ves más ese día en ningún mazo.

Mientras quede una en rojo, la app no te dice que terminaste. Si completás el submazo 1 y "house" sigue fallada en el principal, te avisa que te falta esa. Repetirla no gasta ningún límite.

Hasta la 003 hay una excepción, y es solo de la pantalla de hoy, que no conoce los submazos. Si fallás "house" en el submazo 1 desde la página de prueba y después terminás el principal en tu pantalla, te va a decir "Terminaste el repaso" o "Estás al día" igual. La fallada no se pierde: la página de prueba te dice dónde quedó y, si no la acertás, al otro día la ves en rojo en el principal.

### Qué pasa de un día al otro
Es la regla nueva. Un ejemplo con 10 nuevas por día:

1. El lunes entrás al principal, acertás "water", fallás "house" y cerrás la app con 8 nuevas sin responder.
2. El martes el principal te muestra 10 nuevas, como cualquier día; "house" en rojo; y "water" para repasar. Las 8 que dejaste no se suman, pero no se pierden: siguen siendo nuevas y te van a tocar en su orden. "House" sale primero.
3. El submazo 1 también está abierto, con sus 10 de siempre. Entrás al que quieras.
4. Acertás "house" en el principal y vuelve el miércoles. Que la hayas dejado de un día al otro no le baja el nivel otra vez.
5. Si el martes te vas con 5 nuevas sin hacer, el miércoles tenés 10 otra vez.

**Con un submazo es distinto.** Si el lunes hacés 4 de las 10 del submazo 1 y te vas, el martes ese submazo te da 10, no 16. Las 4 que hiciste conservan su progreso y vuelven para repasar, también en el principal.

**Si fallaste en un submazo**, la tarjeta pasa al principal del día siguiente, en rojo. En el submazo ya no la ves hasta que la aciertes. Así ninguna fallada se pierde, aunque ese submazo empiece de cero.

**No se cuenta dos veces.** Si el martes hacés 5 nuevas en el submazo 1, el principal baja de 10 a 5. Esas 5 ya están hechas y no te las vuelve a pedir.

**Las nuevas nunca se te amontonan.** Con 20 por día, pasás diez días sin entrar, volvés y tenés 20. Tampoco se suman las que aparecen por subir el límite: si lo subís a 30 y no las hacés, al otro día tenés 30. Los repasos sí te esperan todos, porque siguen pendientes, y los ves hasta donde llegue tu límite. Así, volver de unas vacaciones no te junta una montaña de nuevas.

**El límite de repasos es siempre el que pusiste.** Con 50, si el lunes dejaste 20 sin hacer, el martes ves 50 como máximo: primero los más atrasados. Con el límite en 999 no vas a notar nada, porque entran todos.

**Si estás estudiando justo a las 6:00**, cuando cambia el día, seguís y terminás ese mazo, sea el principal o un submazo. Si salís y volvés a entrar, ya es el día nuevo.

Lo malo: si dejás repasos sin hacer todos los días, los pendientes crecen. No se borran: se van solo estudiándolos. Es a propósito, porque son palabras que ya viste y, si no las repasás, te las olvidás.

### Deshacer
Cada toque vuelve un paso atrás. Respondés "house", "water" y "right", y deshacés dos veces: se anulan "right" y "water". Te queda "water" a la vista y después viene "right". "House" sigue respondida.

La tarjeta recupera el nivel, los días de espera y la fecha que tenía. Si era nueva, vuelve a ser nueva y no te gasta un lugar del día. También deshace suspender, posponer y reactivar. Podés volver hasta lo primero que hiciste en la sesión. Cuando empezás la siguiente, o si pasan dos cambios de día, lo anterior ya no se deshace.

Cambiar un límite también se deshace. Si respondés "water", subís el límite de 10 a 20 y deshacés, el límite vuelve a 10. Si deshacés otra vez, vuelve "water".

Si estás en el submazo 2 y lo último lo hiciste en el 1, se deshace eso igual. La app te avisa de qué mazo era y te deja donde estabas.

No hay un botón para rehacer: si te pasás, respondés de nuevo. En ese caso los días de espera se vuelven a sortear, y puede tocarte una fecha distinta.

En el historial, la respuesta equivocada no se borra: se agrega un registro que dice que la anulaste. Es una regla del proyecto, los repasos nunca se pierden.

### Una frase por cada significado
Hoy "right" dice "correcto; derecha", pero tiene una sola frase: "That is the right answer". El significado "derecha" no lo ves usado nunca. Con el cambio, cada significado tiene su frase. Sigue siendo una sola tarjeta por palabra, con hasta 5 significados.

Estos son los 5 ejemplos que me pediste. Son para que veas la idea; al escribirlos de verdad, compruebo cada uno en el diccionario:

| Palabra | Significado | Frase |
|---|---|---|
| right | correcto | That is the right answer. |
| | derecha | Turn right at the corner. |
| like | gustar | I like your new shoes. |
| | como | She sings like her mother. |
| live | vivir | Penguins live in cold places. |
| | en vivo | We watched a live concert. |
| time | tiempo | I don't have time to cook today. |
| | hora | What time is it? |
| | vez | I called you three times. |
| on | sobre, encima de | Your glasses are on the table. |
| | el (con un día) | I play tennis on Monday. |

La das vuelta, ves todos los significados y tocás un botón por todo. Lo malo: si te acordás de "correcto" pero no de "derecha", elegís vos si eso es "Bien" u "Otra vez". La app no lo puede saber.

Los elijo yo con una regla que se puede controlar: tienen que estar en el diccionario, se quedan los que la tarjeta ya tenía y se suma el primero de cada tipo de palabra, por ejemplo uno como verbo y otro como sustantivo, solo si ese tipo es de uso común. No van expresiones, como "right away".

¿Cómo sé si es de uso común? Hay diccionarios que marcan los significados con un nivel, de A1 (principiante) a C2 (casi nativo). Entra si está marcado de A1 a B2. Si el diccionario de la tarjeta no da niveles para esa palabra, miro otro que sí los dé y anoto cuál. "House", por ejemplo, también es un verbo, "alojar": si no está marcado en esos niveles, no te lo pongo. Cada vez que dejo un tipo afuera, queda anotado cuál y por qué, así lo podés revisar.

Si uno no te gusta, me lo decís o lo cambiás en el archivo de tarjetas, y se actualiza al reiniciar la app. **El progreso de esa palabra no se pierde.** Todavía no se puede editar desde la pantalla.

Las 250 se revisan una por una. Hay 76 que ya anotan más de un significado con una sola frase, pero no son las únicas que pueden cambiar: a "live", por ejemplo, le falta "en vivo" y no está en esas 76. Hasta la 003, tu pantalla sigue mostrando los significados en un renglón, con la primera frase y la primera pronunciación.

### Audio: después
Todo lo del audio va en la spec 003: elegir la voz, generar los sonidos, guardarlos y escucharlos en la pantalla. Así se hace junto y se prueba con audios de verdad. Acá queda solo la pronunciación escrita de cada significado, si cambia.

### Fechas que varían un poco, como en Anki
Hoy, si acertás 20 palabras el mismo día y todas tienen la misma espera, vuelven las 20 juntas. La espera es la cantidad de días hasta el próximo repaso. La solución es moverla un poco, como hace Anki:

1. Tocás "Bien" en "house", que tiene 1 día de espera. Se multiplica por 2,5 y da 3 días.
2. Se arma un rango alrededor de ese número: de 2 a 4 días.
3. Se sortea un día del rango. Los que tienen menos tarjetas tienen más chance, y los más cercanos a hoy, una pequeña ventaja. Cada tarjeta que se suma a un día le baja la chance a ese día para la siguiente.
4. Se guarda el número que salió, y la próxima vez se multiplica ese. Si salió 4, la próxima parte de 10 días. Si salió 2, parte de 5.

| Espera calculada | Puede salir |
|---|---|
| 1 o 2 días | No se mueve |
| 3 | 2 a 4 |
| 8 | 6 a 10 |
| 20 | 17 a 23 |
| 50 | 46 a 54 |
| 120, el máximo | 112 a 120 |

Esto cambia algo que ya conocías: **tus esperas ya no van a ser siempre 1, 3, 8, 20, 50 y 120**. Dos palabras acertadas las mismas veces pueden tener esperas distintas. Lo que se mantiene es que, si acertás a tiempo, la próxima espera es siempre por lo menos un día más larga, hasta llegar a 120. Si venís con 3 días de atraso o más, se puede acortar, como ahora.

La primera vez que llegás al máximo sale entre 112 y 120. Si salió 114, la siguiente sale entre 115 y 120. Cuando llega a 120 se queda ahí mientras aciertes a tiempo.

Dos cosas que esto **no** resuelve. Si aprendés 20 nuevas el lunes, el martes vuelven las 20, porque con 1 día no hay nada para mover: se separan desde el segundo repaso, entre el jueves, el viernes y el sábado. Y como es un sorteo, no se reparten justo: un día puede tener algunas más que otro.

Copiamos la idea de Anki, no su código. También anoté para el plan el patrón Strategy que pediste: pone cada forma de elegir la fecha en su propia clase, para cambiar una por otra sin tocar el resto.

### Suspender y posponer
Las dos sacan la tarjeta que estás viendo, sin contarla como respuesta, y entra otra en su lugar si hay.

- **Posponer:** hoy no la ves más, y mañana a las 6:00 vuelve sola, con su progreso. Si era un repaso, ese día cuenta como atraso. Si está en rojo no se puede: la app te dice que primero la aciertes.
- **Suspender:** no la querés aprender. No la ves más y no cuenta en el total ni en los porcentajes. Se puede también si está en rojo. Vas a tener una lista de suspendidas, para reactivarlas.

Al reactivarla se reinicia todo. Suspendés "house" en vista 4 y al mes la reactivás: vuelve como nueva y ocupa un lugar en las nuevas del día. Si ya empezaste a estudiar, entra mañana. Si la reactivás antes de empezar, puede salir ese mismo día. "Empezar" es entrar a un mazo a estudiar, aunque no respondas nada.

Dos efectos para que no te sorprendan. Uno: con 250 palabras y 50 aprendidas tenés un 20 %; si suspendés 10 nuevas, pasás a 20,8 % sin haber aprendido nada. El otro: si suspendés por error, lo podés deshacer hasta que empieces la sesión siguiente y, como máximo, hasta el segundo cambio de día. Si suspendés "house" el lunes y el martes no entrás a ningún mazo, tenés tiempo hasta el miércoles a las 6:00. Después solo queda reactivarla, y ahí pierde su nivel.

### Un día completo
Tenés 10 nuevas por día y 5 repasos, y ayer dejaste 3 nuevas y "water" fallada en el principal. Entrás al principal: ves 10 nuevas, 5 para repasar y 1 en rojo. "Water" sale primero, la volvés a fallar y te vas al submazo 1, donde no aparece. Tocás "Ya la sé" en "house" sin querer y deshacés. Posponés "government", que era nueva, y entra otra. Terminás el submazo 1 y la app te avisa que te falta "water" en el principal. Volvés, la acertás, hacés lo que queda y ahora sí terminaste.

Hasta la 003, todo eso, salvo repasar y cambiar las nuevas, lo hacés desde la página de prueba. Tu pantalla de hoy ya muestra las falladas y los repasos que quedaron de ayer, pero no te dice que vienen de ayer.

### Lo que puede salir mal
- **La copia de tu progreso no es automática.** La hacés con un comando, antes de actualizar, y otro la recupera. Guarda la base y tus 250 tarjetas, y deja las 2 copias más recientes. Queda en tu PC: si se rompe el disco, se pierde también, así que conviene pasar una a otro lado.
- **Un límite de repasos bajo acumula atraso.** Si te tocan 90 por día y ves 50, la fila crece. Hasta la 003, además, tu pantalla va a decir "Estás al día" aunque hayan quedado repasos afuera. Con el límite en 999 eso no pasa.
- **Es una spec grande.** Se va a dividir en grupos de tareas, y casi todo se va a ver en tu pantalla recién con la 003.
- **Los significados son mucho contenido.** Hay que revisar 250 tarjetas y escribir las frases que falten. Como no aprobás la lista antes, alguno puede no convencerte y lo vas a corregir sobre la marcha.

### Lo que no entra
- Que la copia de seguridad se haga sola o desde la app: más adelante, sin fecha.
- Todo el audio y los atajos de teclado: después, con la 003.
- Las tarjetas que faltan: no se escriben hasta que apruebes el formato.
- La detección de tarjetas difíciles: decidiste no hacerla.
- Límites distintos por submazo, crear o borrar mazos, buscar o editar tarjetas desde la app, calendario, racha y login.

### Detalles que deduje de tus respuestas
No me los dijiste con estas palabras. Si alguno no es lo que querías, decímelo y lo cambio:

- **La fallada de un submazo pasa al principal.** Dijiste que el submazo se reinicia y también que nunca se termina con falladas. Para cumplir las dos cosas, al otro día la acertás en el principal.
- **Al volver a un mazo seguís en la misma carta.** Si en el medio estudiaste otro mazo o cambiaste un límite, puede aparecer otra.
- **Un tipo de palabra es de uso común si está marcado de A1 a B2.** Con un corte más bajo verías menos significados por palabra; con uno más alto, aparecerían usos raros.

**Para decidir:** nada. La aprobaste el 2026-12-30 y ese mismo día la simplificaste: salieron los repasos acumulados, cambiar un límite se puede deshacer, y reactivar cuenta siempre para el día en que lo hacés.

## El plan
**La idea.** Hoy la base guarda una cola de tarjetas ya armada. Con el principal y siete submazos serían ocho colas que hay que mantener iguales. En su lugar se guardan los datos sueltos, y lo que muestra cada mazo se calcula en cada pedido.

**Las nueve tablas**, todas con clave primaria y en tercera forma normal:

- **Mazo** (`deck`): los 8, con nombre, orden y puestos. Ninguna carta apunta al principal, porque reúne las de los otros siete.
- **Carta** (`word_card`): palabra, puesto, pronunciación, diccionario y su mazo. Tiene tres datos de sí o no: oculta, suspendida y postergada.
- **Significado** (`card_meaning`): una fila por cada uno, con su traducción y su frase. Apunta a su carta.
- **Progreso** (`card_progress`): nivel, espera, facilidad y próxima fecha. Si una carta no tiene fila, es nueva.
- **Ajustes** (`study_settings`): los dos límites.
- **Sesión** (`review_session`): una fila por día.
- **Carta del día** (`day_card`): cómo respondiste hoy una carta y en qué mazo quedó en rojo.
- **Paso para deshacer** (`undo_step`): lo que hiciste, con la carta como estaba antes. Se vacía al empezar otro día.
- **Historial** (`review_record`): cada respuesta, anulación y reinicio. No se borra nunca.

La única repetición a propósito es el mazo de una carta, que hasta el puesto 2000 se podría deducir del puesto.

**Cómo se calcula lo que da un mazo:**

- Azules: límite de nuevas menos las nuevas de ese mazo que hiciste hoy.
- Rojas: las que fallaron en ese mazo.
- Verdes: límite de repasos menos los hechos hoy en todos los mazos, con las más atrasadas primero.
- La mezcla: con 10 azules y 30 verdes, va una azul cada 3 verdes. Se reparte siempre lo que falta, así que no se guarda, y si subís un límite las azules no salen todas juntas.

**Qué pasa cuando respondés.** El servidor se fija que el pedido no sea repetido y que la carta sea la actual. Guarda el paso con los datos de antes, aplica las reglas, guarda el progreso y le avisa al historial. Todo se guarda junto o no se guarda nada.

**Suspender, postergar y reactivar.** Suspender y postergar marcan la carta. Al empezar otro día, las postergadas se desmarcan. Reactivar borra el progreso: la carta vuelve como nueva, y si ya empezaste el día, queda postergada hasta mañana.

**Cambio de día.** Se arma cuando entrás a un mazo: las rojas pasan al principal, las verdes siguen y las azules arrancan con tu límite.

**Deshacer.** Toma el último paso, que puede ser algo que hiciste con una carta o un cambio de límites, devuelve los datos de antes y borra ese paso. No hace la cuenta al revés, porque la fecha se sorteó.

**Fechas que varían.** Se sortea un día cercano, y salen más los que tienen menos cartas. Usa el patrón Strategy.

**Página de prueba.** Todo se prueba desde Swagger. El código de tus pantallas no se toca.

**Decisiones importantes:**

- **Se leen todas las cartas en cada pedido,** solo con sus números. Un test exige menos de 1 segundo con 4929.
- **Hay un aviso nuevo al historial,** para anulaciones y reinicios.
- **No se agregan librerías.**

**Riesgos:**

- **Tu progreso:** cambian tablas que ya tienen repasos. Hay un comando que guarda una copia de la base y de tus tarjetas, y otro que la recupera. El cambio se prueba primero sobre esa copia.
- **Se reescribe el corazón del repaso.** Los tests de la 001 que no cambian tienen que seguir pasando.
- **Revisar las 250 palabras en el diccionario lleva tiempo.** Puede ir en paralelo.
- **Probar a mano el cambio de día lleva dos días.** Los tests lo comprueban antes.

**Conviene que leas vos:** en `plan.md`, "Qué da cada mazo" y "En qué orden van".

## Las tareas
Son 15, en 7 grupos. Cada grupo lo hace un agente: escribe primero los tests, ve que fallen y después el código. Lo mira el reviewer, lo aprobás vos y recién ahí se hace un commit por tarea. Hasta T6.1 no se toca tu base real.

### Grupo 0: la base común
**T0.0, copia de seguridad.** Hoy tu progreso está solo en la base y tus 250 cartas en un archivo que no se sube a Git. Se hacen dos comandos. El primero guarda las dos cosas en `backups/`, con la fecha, comprueba que la copia se pueda leer y deja las 2 más recientes. El segundo recupera una copia y te pide confirmación. Se prueba recuperándola en otra base y contando que cada tabla tenga las mismas filas. *Al terminar:* corrés el comando y tenés tu primera copia.

**T0.1, piezas compartidas.** Se hacen antes para que dos agentes no escriban lo mismo. Son la clase del mazo, que dice qué puestos van en cada submazo ("house", puesto 150, va al 1), y el aviso `CardCorrected`, con el que las cartas le cuentan al historial que algo se anuló o se reinició. También se corrigen las reglas escritas que leen los agentes, porque todavía tienen las de la spec 001. *Al terminar:* se ve en los tests.

### Grupo 1: las cartas
**T1.0, submazos.** Una migración, que es un archivo SQL que cambia la base una sola vez, crea la tabla de mazos con sus 8 filas y le pone a cada carta el suyo. Si en la lista una carta de puesto mayor que 2000 no dice su mazo, la app no arranca y te dice cuál es. *Al terminar:* los tests muestran que las cartas quedan en su submazo y con su progreso.

**T1.1, significados.** Crea la tabla de significados y cambia el formato del archivo de cartas: "right" pasa de "correcto; derecha" en un renglón a dos significados, cada uno con su frase. La app rechaza una carta sin significados, con más de 5 o con dos iguales. Tus 250 se pasan al formato nuevo en un archivo aparte, `cards-002.json`. *Al terminar:* tus pantallas muestran lo mismo que hoy.

### Grupo 2: las reglas
Son funciones que reciben datos y devuelven un resultado, sin base. Se ven en los tests.

**T2.0, fechas que varían.** Si a "house" le tocan 8 días, sortea entre 6 y 10, y salen más los días con menos cartas. Acá va Strategy: una interfaz, la clase que sortea y otra para los tests, que no mueve nada. Se prueba con el azar fijo, así el resultado es siempre el mismo. La app todavía no la usa: se conecta en T3.0.

**T2.1, qué da cada mazo y en qué orden.** Es la regla central: cuántas azules, rojas y verdes da cada uno, cómo se mezclan y cuándo vuelve una roja. Con límite 10, si hacés 4 azules en el submazo 1, el principal baja a 6 y el submazo 2 sigue en 10. Cada ejemplo de la spec es un test.

**T2.2, números y cambio de día.** Calcula el total, los porcentajes, cuántos días te faltan para ver todas las nuevas y cuándo es el próximo repaso. También arma el día siguiente: rojas al principal, verdes pendientes y azules con tu límite.

### Grupo 3: el servidor
Une las reglas con la base. Cada tarea se puede probar en Swagger, con datos de prueba.

**T3.0, entrar a un mazo y responder.** Deja de usar la fila de cartas guardada y pasa al cálculo. Crea las tablas de la carta del día y de los pasos para deshacer, y convierte la sesión que tengas a medias: si hoy ya hiciste tus 20 nuevas, siguen contando. Es la más delicada, porque reemplaza lo que hoy funciona. No se puede partir: por la mitad, la app no andaría. *Al terminar:* estudiás el submazo 1 desde Swagger y ves que descuenta del principal.

**T3.1, números y límites.** Un pedido devuelve los números de todos los mazos y otro cambia los dos límites. Con un valor no válido, como 0, no cambia ninguno. Se mide que responda en menos de 1 segundo con 4929 cartas. *Al terminar:* subís de 10 a 15 y aparecen 5 azules más.

**T3.2, suspender, postergar y reactivar.** Suspender saca la carta hasta que la reactives; postergar, hasta mañana. Una roja se puede suspender, pero no postergar. Al reactivar vuelve como nueva, y si ya empezaste el día, aparece mañana. *Al terminar:* suspendés "water", la ves en la lista de suspendidas y la reactivás.

**T3.3, deshacer.** Va última en el grupo porque deshace todo lo anterior: respuestas, suspensiones, postergaciones, reactivaciones y cambios de límite. La prueba más importante hace una serie larga de acciones, las deshace todas y comprueba que quede exactamente como al principio. *Al terminar:* respondés "house" y "water", deshacés dos veces y vuelven las dos.

### Los que van por su cuenta
**T4.0, historial.** El módulo `progress` escucha el aviso de T0.1 y agrega una fila. Si respondés "Bien" y deshacés, quedan dos: la respuesta y su anulación. La base no deja cambiar ni borrar ninguna.

**T5.0, las 250 palabras.** Se busca cada una en el diccionario, se completan los significados comunes que falten, con una frase propia para cada uno, y se anota lo que se dejó afuera y por qué. Va en 5 tandas de 50. Es la más larga. Si después no te convence alguno, lo corregís en el archivo.

### Grupo 6: el cierre
**T6.0, unir y probar todo.** Se recupera una copia de tu base en otra de prueba y ahí se actualiza todo. Se controla que no se pierda nada, se completan las descripciones de Swagger en español y se prueban tus pantallas en celular y en escritorio.

**T6.1, actualizar tu app.** Empieza cuando digas que sí. Se hace una copia en el momento, se actualiza tu base y se cambia el archivo de cartas. Después se compara que haya la misma cantidad de progresos y de registros, y que las fechas no hayan cambiado. Si algo sale mal, se vuelve a la copia.

**A la vez:** van dos grupos como máximo. Primero el 0. Después el 1 y el 2 juntos, porque no tocan los mismos archivos. El 3 espera a los dos, porque usa las tablas de uno y las reglas del otro. El 5, que son las 250 palabras, necesita solo el formato nuevo del 1. El 4 puede entrar en cualquier momento después del 0. El 6 espera a todos.

**La más difícil:** T3.0. Si algo se atrasa, va a ser esa. La más larga es T5.0.

**Lo que tenés que hacer vos:** guardar en Git lo pendiente antes de empezar, porque cada agente trabaja en una copia del proyecto y sin eso no vería la spec. Correr la copia de seguridad en T0.0, aprobar cada grupo, probar la app en T6.0 y T6.1, y hacer la prueba del cambio de día: un día dejás una roja y nuevas sin hacer, y al otro mirás cómo empieza.
