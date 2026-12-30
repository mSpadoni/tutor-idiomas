# Spec 002 — Mazos, ajustes, deshacer y significados en el servidor

Estado: aprobada

## Contexto y objetivo
La spec 001 tiene un solo mazo de 250 palabras, con una frase por palabra. Esta suma lo que el usuario usa a diario en Anki: un mazo principal con submazos, los números de cada uno, los límites por día, deshacer, suspender, posponer y fechas que varían un poco. Además agrega una frase por cada significado. El audio va entero en la spec 003. Entrega solo la parte del servidor. Las pantallas se rediseñan una sola vez, en la spec 003, para no hacerlas dos veces.

Es una sola spec, por decisión del usuario. Si queda grande, se separa en grupos de tareas.

Los números de RF y de dudas que faltan son de partes que salieron o de dudas ya cerradas: no se reutilizan.

## Usuarios / actores
- Un único usuario, sin login.

## Historias de usuario
- HU-1: Como estudiante quiero estudiar el mazo principal o un submazo para elegir en qué me concentro.
- HU-2: Como estudiante quiero ver los números del mazo completo y de cada submazo para saber qué me toca hoy y cuánto avancé.
- HU-3: Como estudiante quiero cambiar cuántas nuevas y cuántos repasos veo por día para adaptar el estudio a mi tiempo.
- HU-4: Como estudiante quiero sumar nuevas cuando ya terminé las de hoy para seguir estudiando.
- HU-5: Como estudiante quiero deshacer lo último que hice, paso a paso, para corregir toques equivocados.
- HU-7: Como estudiante quiero ver una frase por cada significado de una palabra para entender sus usos comunes.
- HU-8: Como estudiante quiero que las fechas varíen un poco para que las nuevas de un mismo día no vuelvan siempre juntas.
- HU-9: Como estudiante quiero suspender una palabra que no quiero aprender, o posponer una hasta mañana, para sacarla del medio.

## Definiciones
Valen las de la spec 001, con estos cambios y agregados.

- **Submazo**: grupo de tarjetas. Cada tarjeta está en uno solo. Son siete, en este orden: 1) puestos 1 a 250; 2) 251 a 500; 3) 501 a 1000; 4) 1001 a 1500; 5) 1501 a 2000; 6) resto del vocabulario; 7) entrevistas y trabajo.
- **Mazo principal**: reúne las tarjetas de todos los submazos. No tiene tarjetas propias.
- **Mazo**: el principal o cualquier submazo.
- **Sesión**: todo lo que se estudia en un día, en cualquier mazo. Hay una sola por día. Empieza cuando el usuario elige un mazo para estudiar, aunque no responda nada. Elegir un mazo es elegir qué parte de la sesión se ve.
- **Hoy**: mientras hay una sesión en curso, el día en que empezó. Con ese día se cuentan las fechas, el atraso, los límites y lo hecho.
- **Mañana**: el día siguiente al de la sesión, desde las 6:00.
- **Nueva hecha hoy**: tarjeta que era nueva y recibió hoy su primera respuesta, sea cual sea el botón. Se cuenta por tarjeta, no por significado: una con tres significados gasta un solo lugar.
- **Repaso hecho hoy**: tarjeta que estaba pendiente y recibió hoy su primera respuesta, sea cual sea el botón.
- **Hecho hoy en un mazo**: las nuevas o los repasos hechos hoy con tarjetas que pertenecen a ese mazo, sin importar en cuál se respondieron. Cada tarjeta cuenta una sola vez por día.
- **Límite de nuevas**: máximo de nuevas por día. Es un solo número, pero cada mazo lo descuenta con sus propias nuevas hechas hoy.
- **Límite de repasos**: máximo de repasos por día, para todos los mazos en conjunto. Un repaso hecho en cualquier mazo gasta el límite de todos. Es independiente del de nuevas. Las repeticiones de una fallada no gastan ninguno de los dos.
- **Repasos disponibles**: el límite de repasos menos los hechos hoy en todos los mazos, y nunca menos que 0. Es el mismo número para todos.
- **Nuevas disponibles** de un submazo: el límite de nuevas menos las nuevas hechas hoy en él, y nunca menos que 0. Las del **principal**: el límite menos las hechas hoy en todos los submazos, y nunca menos que 0.
- **Fallada de un mazo**: tarjeta que falló mientras se estudiaba ese mazo y todavía no se acertó. Al cambiar el día pasa a ser fallada del principal (RF-71). No es una pendiente, aunque su fecha ya haya llegado.
- **Mazo terminado por hoy**: no le quedan nuevas, falladas ni repasos para dar hoy.
- **Acción**: responder, suspender, posponer o reactivar una tarjeta, o cambiar los límites.
- **Significado**: cada uso distinto de una palabra, con su traducción. Dos traducciones del mismo uso son un solo significado: "casa, hogar" es uno; "correcto" y "derecha" son dos.
- **Suspendida**: tarjeta que el usuario no quiere aprender. No se estudia hasta que la reactive.
- **Pospuesta**: tarjeta que el usuario sacó del estudio hasta mañana.
- **Variación**: días que se suman o se restan a la espera calculada. El resultado es la espera que se guarda y la que fija la fecha del próximo repaso.

**Qué cambia de la spec 001.**
- RF-1: ya no hay un solo mazo.
- RF-2: cada tarjeta pasa de una única frase a una por significado. "In", "on" y "at" dejan de enseñarse solo con su significado de lugar.
- RF-4: la sesión ya no trae todas las pendientes, sino las que entran en los repasos disponibles. Tampoco trae suspendidas ni pospuestas. El principal suma las falladas de días anteriores.
- RF-7, RF-8 y RF-34: el límite de nuevas vale para todos los mazos.
- RF-13, RF-15 y RF-19: se aplican al mazo que se estudia.
- RF-14: la sesión se mantiene o termina igual que en la 001, pero las falladas pasan al principal (RF-71 a RF-73).
- RF-16, RF-20, RF-22 y la definición de "Fallo sin recuperar": una fallada que pasa a otro día sigue siendo el mismo fallo hasta acertarla. Ese acierto es el de una repetición, y no recupera el fallo (RF-71).
- RF-17, RF-23 y RF-26: a la espera calculada se le aplica la variación, y se guarda la espera ya variada. "Ya la sé" también da al menos 1 día más que la espera anterior, hasta 120.
- Las series de esperas de sus casos límite (como 1, 3, 8, 20, 50 y 120) pasan a ser las esperas calculadas si la variación no moviera ninguna. Las reales cambian de una tarjeta a otra.
- RF-29: además de las respuestas, existen otros tipos de registro: el que anula una respuesta, el que reinicia una tarjeta y el que anula un reinicio. Los registros siguen sin modificarse ni borrarse.
- RF-49: se suman errores posibles en la lista.
- Fuera de alcance: deshacer, suspender, posponer, y una frase por significado dejan de estarlo. El audio sigue afuera.

Todo lo demás sigue igual.

## Requisitos funcionales (criterios de aceptación en EARS)

### Mazos
- RF-1: EL SISTEMA ofrece un mazo principal y, dentro, los submazos que tienen al menos una tarjeta, en su orden. Un submazo sin tarjetas no aparece hasta que las tenga.
- RF-2: EL SISTEMA ubica cada tarjeta de los puestos 1 a 2000 en el submazo de su puesto. Para las demás, la lista del mazo dice si van en el 6 o en el 7. SI falta ese dato o contradice al puesto, ENTONCES es un error de la lista y se aplica RF-49 de la spec 001.
- RF-3: CUANDO la app arranca por primera vez con esta versión, EL SISTEMA conserva el progreso, el historial, la sesión abierta y el límite de nuevas que había. Las esperas y las fechas ya programadas no cambian. La sesión abierta cuenta como una del principal, con sus falladas; si es de un día anterior, se aplica RF-71. Solo se puede deshacer lo hecho desde esta versión.
- RF-4: CUANDO el usuario elige estudiar un mazo, EL SISTEMA muestra solo tarjetas de ese mazo.

### Números de cada mazo
- RF-5: EL SISTEMA informa, para el principal y para cada submazo: las **nuevas** que daría hoy, las **falladas** de ese mazo, las que quedan **para repasar** hoy dentro de los repasos disponibles y las **aprendidas** en total. Las aprendidas son las que el usuario llama "aprobadas".
- RF-6: EL SISTEMA calcula las nuevas y los repasos de cada mazo como si se lo fuera a estudiar en ese momento. Por eso los del principal pueden ser menos que la suma de los submazos.
- RF-7: EL SISTEMA informa, para el principal y para cada submazo: el total de tarjetas; la cantidad y el porcentaje de nuevas, vistas (1 a 5) y aprendidas; y todas las pendientes de hoy, incluidas las que no entran en el límite de repasos. Los porcentajes llevan un decimal. Las suspendidas no cuentan en ninguno de estos números (RF-47).
- RF-8: EL SISTEMA informa, para cada mazo, los días que faltan para ver todas sus nuevas: las nuevas que le quedan, sin las suspendidas, divididas por el límite de nuevas y redondeado hacia arriba.

### Ajustes
- RF-9: EL SISTEMA permite ver y cambiar, desde cualquier mazo, el límite de nuevas y el de repasos. El cambio vale para todos los mazos, también si se hace desde un submazo.
- RF-10: EL SISTEMA acepta en los dos un número entero de 1 a 999. El de nuevas empieza en 20 y el de repasos, en 999. SI alguno no es válido, ENTONCES no cambia ninguno y dice qué valores acepta.
- RF-11: EL SISTEMA mantiene los valores elegidos los días siguientes, hasta que el usuario los cambie o deshaga el cambio (RF-31).
- RF-12: CUANDO cambia alguno de los dos, EL SISTEMA recalcula en el momento lo que queda por estudiar en todos los mazos, aunque alguno ya estuviera terminado. Cambiar el de nuevas agrega o saca solo nuevas; cambiar el de repasos, solo repasos. Al bajarlo salen las que todavía no se respondieron. No salen por este cambio las falladas.

### Qué tarjetas da cada mazo
- RF-15: CUANDO se estudia un mazo, EL SISTEMA da tantas pendientes de ese mazo como repasos disponibles haya, o las que tenga si son menos. Van de la fecha más antigua a la más reciente; con la misma fecha, por orden de submazo y de puesto.
- RF-13: CUANDO se estudia un submazo, EL SISTEMA da tantas nuevas como nuevas disponibles tenga ese submazo, o las que le queden si son menos. Las nuevas hechas en otros submazos no lo frenan, aunque el principal ya esté en 0.
- RF-14: CUANDO se estudia el principal, EL SISTEMA da tantas nuevas como nuevas disponibles tenga el principal, o las que queden si son menos. Las toma del primer submazo que tenga nuevas y, si no alcanzan, sigue con el próximo. Dentro de cada submazo van por puesto.
- RF-16: EL SISTEMA intercala las nuevas entre las pendientes según RF-6 de la spec 001, también en el principal.
- RF-17: MIENTRAS una pendiente no entra en el límite de repasos, EL SISTEMA la deja pendiente, sin cambiarla. Cuando se la responde, sus días de atraso cuentan igual que los de cualquier otra.
- RF-18: CUANDO un mazo se termina por hoy, EL SISTEMA informa cuántas de sus tarjetas se respondieron hoy, cada una una sola vez; cuántas pendientes quedaron fuera del límite de repasos; y cuándo es su próximo repaso. SI quedaron pendientes fuera del límite o hay pospuestas, ENTONCES el próximo repaso es mañana. SI queda alguna fallada en otro mazo, ENTONCES informa en cuál y no da la sesión por terminada.

### Falladas y paso de un mazo a otro
- RF-19: EL SISTEMA comparte entre todos los mazos lo respondido en el día: una tarjeta respondida en uno cuenta como respondida en los demás y no se vuelve a preguntar en ellos.
- RF-20: CUANDO una tarjeta falla, EL SISTEMA la repite solo en el mazo donde falló, hasta que se acierte. En los demás no aparece ni cuenta como fallada. Una vez acertada, no aparece ese día en ningún mazo. SI el usuario deja ese mazo sin acertarla, ENTONCES la tarjeta lo espera ahí, en rojo, hasta que empiece la sesión de otro día (RF-71).
- RF-21: EL SISTEMA vuelve a mostrar una fallada después de otras 5 respuestas dadas en ese mazo. Suspender, posponer y las respuestas anuladas no cuentan. SI en el mazo quedan menos tarjetas que las que faltan para llegar a 5, ENTONCES la muestra después de ellas.
- RF-61: EL SISTEMA no da por terminado un mazo ni la sesión mientras quede una fallada sin acertar. Una fallada deja de serlo solo si se acierta, se deshace el fallo, se suspende o sale de la lista del mazo. El cambio de día no la borra: la pasa al principal (RF-71). Hasta la spec 003, las pantallas actuales no lo reflejan en un caso (RF-30). Se puede empezar por cualquier mazo y pasar de uno a otro: ninguno bloquea a otro, con falladas o sin ellas, ni ese día ni los siguientes.
- RF-22: CUANDO el usuario vuelve a un mazo en la misma sesión, EL SISTEMA sigue desde la tarjeta en la que estaba. SI en el medio se respondió algo en otro mazo, se suspendió o se pospuso una tarjeta, o cambió un límite, ENTONCES puede seguir con otra; la que estaba sigue pendiente si no se respondió y entra en su límite.
- RF-23: SI el usuario elige un mazo, el mismo u otro, después de las 6:00 y con la sesión del día anterior todavía abierta, ENTONCES EL SISTEMA lo toma como haber salido y empieza la sesión del día nuevo en el mazo elegido, según RF-71 a RF-73. SI no elige ninguno y sigue estudiando, ENTONCES vale RF-14 de la spec 001: termina el mazo en el que estaba, también si es un submazo. Los números de RF-5 que se consultan desde las 6:00 ya son los de la sesión nueva; consultarlos no cierra la que está abierta, que sigue con su propio contador.

### De un día al siguiente
- RF-71: CUANDO empieza la sesión de otro día, EL SISTEMA pasa al principal, en rojo, todas las falladas sin acertar, sin importar en qué mazo fallaron ni cuántos días pasaron. En los submazos no aparecen ni se cuentan. Sigue siendo el mismo fallo: no gasta ningún límite, otro "Otra vez" no vuelve a bajar su nivel ni su facilidad, no cuenta atraso y "Ya la sé" sigue deshabilitada. Al acertarla queda con espera de 1 día, vuelve mañana y conserva su fallo sin recuperar hasta un "Bien" que no sea en una repetición.
- RF-72: CUANDO empieza la sesión de otro día, EL SISTEMA da en cada mazo, también en el principal, las nuevas del límite de ese día, sin sumar las que habían quedado. Los repasos sin responder siguen pendientes y entran hasta el límite de repasos de ese día, que no crece por los que quedaron. Lo respondido conserva su progreso y vuelve en su fecha, también en el principal.
- RF-73: CUANDO se estudia el principal con falladas de otro día, EL SISTEMA las muestra primero, desde la que falló antes. Si vuelven a fallar, se aplica RF-21. Después da los repasos y las nuevas del día, en el orden de RF-14 a RF-16.

### Deshacer
- RF-24: CUANDO el usuario deshace y la acción es una respuesta, EL SISTEMA la anula, sea cual sea el botón y el mazo. La tarjeta recupera el nivel, la espera, la facilidad, la fecha y el fallo sin recuperar que tenía, y vuelve a ser la actual en el mazo donde se la respondió. SI ese mazo no es el que el usuario está estudiando, ENTONCES lo deja donde está. Cuenta otra vez en su número. En todos los casos informa qué tarjeta y qué mazo son.
- RF-25: CUANDO se deshace una respuesta, EL SISTEMA conserva su registro en el historial y agrega otro que dice que fue anulada. La respuesta anulada no cuenta en ningún número ni límite. CUANDO se deshace una reactivación, también conserva el registro del reinicio y agrega otro que lo anula.
- RF-26: EL SISTEMA deshace una acción por cada pedido, de la más reciente a la más antigua: dos pedidos deshacen las dos últimas. Se puede llegar hasta la primera acción de la sesión, también después de salir y volver a entrar o de terminar el mazo. Se puede hasta que empiece la sesión siguiente y, como máximo, hasta el segundo cambio de día, igual que las respuestas en RF-14 de la spec 001. No hay una función para rehacer lo deshecho.
- RF-27: SI no queda ninguna acción para deshacer, ENTONCES EL SISTEMA lo informa y no cambia nada. SI la tarjeta de la acción quedó oculta, ENTONCES saltea esa acción, sigue con la anterior e informa que la salteó.
- RF-28: SI el mismo pedido de deshacer llega más de una vez, por ejemplo por un reintento de la conexión, ENTONCES EL SISTEMA lo aplica una sola vez. Dos toques del usuario son dos pedidos distintos.
- RF-31: CUANDO el usuario deshace y la acción es suspender o posponer, EL SISTEMA devuelve la tarjeta al estudio como estaba, la vuelve a poner como actual en el mazo donde se hizo y no anula ninguna respuesta. CUANDO la acción es reactivar, la deja otra vez suspendida, con el progreso que tenía antes del reinicio. CUANDO la acción es cambiar los límites, los dos vuelven a los valores que tenían y EL SISTEMA informa cuáles son. Ninguna tarjeta cambia por eso, y lo que queda por estudiar se recalcula según RF-12.

### Significados y frases
- RF-32: EL SISTEMA guarda una sola tarjeta por palabra, con uno o más significados en orden. En las tarjetas que ya existen, el primero sigue siendo el que hoy tienen primero; los demás van en el orden del diccionario. La tarjeta tiene un solo nivel, una espera, una facilidad y una fecha, y se responde una vez por todos sus significados.
- RF-33: EL SISTEMA guarda en cada significado su traducción, una frase propia y fija en inglés que usa la palabra con ese significado, y la traducción de la frase. SI la palabra se pronuncia distinto en ese significado, ENTONCES guarda también esa pronunciación. Una aclaración como "como auxiliar no se traduce" vale como traducción.
- RF-34: EL SISTEMA incluye los significados comunes de cada palabra, de 1 a 5. Los elige el agente, sin una aprobación previa de la lista. Cada elección cumple estas condiciones:
  - Todos los significados figuran en el diccionario anotado en la tarjeta.
  - Están los que la tarjeta ya tenía.
  - Está el primer significado que da el diccionario para cada clase de palabra (sustantivo, verbo, adjetivo, etc.) de uso común, mientras no se pase de 5. Una clase es de uso común si ese primer significado lleva una marca de nivel A1, A2, B1 o B2 en el diccionario anotado. SI ese diccionario no da niveles para la palabra, ENTONCES vale la marca de otro diccionario reconocido, y se anota cuál. Sin marca en ninguno, no es de uso común.
  - SI se deja afuera una clase, ENTONCES queda anotado, en esa palabra, cuál es y por qué: no es de uso común o ya hay 5 significados.
  - No hay expresiones ni verbos compuestos, como "right away" o "get up".
  - "In", "on" y "at" tienen al menos un significado que no es de lugar.
- RF-35: SI una tarjeta no tiene ningún significado, tiene más de 5, repite uno o a alguno le falta un dato de RF-33, ENTONCES es un error de la lista y se aplica RF-49 de la spec 001. El mensaje dice en qué palabra y en qué significado. Repetir es que dos tengan la misma traducción.
- RF-36: CUANDO en la lista se agrega, se corrige o se saca un significado de una palabra, EL SISTEMA lo actualiza al arrancar y la tarjeta conserva su progreso, como en RF-41 de la spec 001. Es la forma de corregir los significados mientras se usa la app: se cambia la lista, no la pantalla.
- RF-37: CUANDO la app arranca por primera vez con esta versión, EL SISTEMA conserva el progreso de las 250 tarjetas ya escritas, que pasan al formato con significados. Las 10 de muestra también pasan a ese formato. Antes de cerrar esta spec se revisan las 250 y se completan los significados que les falten.

### Variación de las fechas
- RF-43: CUANDO "Bien" o "Ya la sé" dan una espera calculada de 3 días o más, EL SISTEMA elige la espera definitiva dentro de un rango alrededor de esa. Se aplica al final, después del máximo de 120, del descuento por atraso y del redondeo.
  - **Margen:** 1 día, más el 15 % de los días de la espera que están entre 2,5 y 7, el 10 % de los que están entre 7 y 20 y el 5 % de los que pasan de 20.
  - **Rango:** desde la espera menos el margen hasta la espera más el margen, con los dos extremos redondeados al entero más cercano.
  - **Mínimo:** el rango empieza, como poco, en la espera anterior más 1 día. No se aplica si el atraso acortó la espera.
  - **Máximo:** ningún extremo pasa de 120. SI la tarjeta ya tenía una espera de 119 o 120 y el atraso no la acorta, ENTONCES queda en 120, sin variación.
  - Con 1 o 2 días no hay variación.

| Espera calculada | Rango, si el mínimo no lo recorta |
|---|---|
| 1 o 2 | Sin variación |
| 3 | 2 a 4 |
| 5 | 4 a 6 |
| 8 | 6 a 10 |
| 10 | 8 a 12 |
| 20 | 17 a 23 |
| 30 | 27 a 33 |
| 40 | 36 a 44 |
| 50 | 46 a 54 |
| 72 | 66 a 78 |
| 96 | 89 a 103 |
| 120 | 112 a 120 |

- RF-60: EL SISTEMA sortea un día dentro del rango. Para la chance de cada día cuenta las tarjetas ya programadas para esa fecha en todos los mazos, sin la que se responde, las ocultas ni las suspendidas. Las chances cumplen siempre estas condiciones, y se comprueban sobre las chances, no sobre el resultado de un sorteo:
  - Todos los días del rango pueden salir.
  - Con la misma cantidad de tarjetas, un día más cercano a hoy tiene más chance que uno más lejano, pero no más del doble.
  - Si a un día se le suman tarjetas y los demás no cambian, su chance baja.
  - Un día que tiene al menos una tarjeta más que otro y, además, el doble o más, tiene siempre menos chance que ese otro, aunque esté más cerca de hoy.
- RF-44: EL SISTEMA guarda la espera ya variada, programa el próximo repaso con ella y la usa para calcular la siguiente. Los días de atraso se cuentan desde esa fecha.
- RF-45: EL SISTEMA hace el sorteo una sola vez por respuesta. No cambia la espera ni la fecha al recargar, al reiniciar ni si el mismo pedido llega repetido.

### Suspender y posponer
- RF-46: CUANDO el usuario suspende o pospone la tarjeta que está estudiando, dada vuelta o no, EL SISTEMA la saca de la sesión en todos los mazos y muestra la próxima. No cuenta como respuesta. SI esa tarjeta ya no es la actual, ENTONCES no la cambia y devuelve la que corresponde.
- RF-62: SI el usuario quiere posponer una fallada que todavía no acertó, ENTONCES EL SISTEMA no la pospone y explica que primero tiene que acertarla. Suspenderla sí se puede.
- RF-47: MIENTRAS una tarjeta está suspendida, EL SISTEMA no la muestra ni la cuenta en ningún número del mazo: ni en el total, ni en los porcentajes, ni en las aprendidas, ni en lo que toca hoy, ni en la fecha del próximo repaso. Informa aparte cuántas suspendidas tiene cada mazo.
- RF-48: EL SISTEMA muestra la lista de tarjetas suspendidas, con su palabra y su submazo, y permite reactivar cada una. SI la tarjeta ya no está suspendida, ENTONCES reactivarla no cambia nada.
- RF-49: CUANDO el usuario reactiva una tarjeta, EL SISTEMA reinicia todo su progreso: vuelve a ser nueva, sin fecha ni fallo sin recuperar, y al responderla empieza con la espera y la facilidad de cualquier nueva. Conserva todos sus registros del historial y agrega uno que dice que se reinició. Ocupa un lugar en el límite de nuevas, en el orden de su puesto. SI ya empezó la sesión del día, ENTONCES entra recién mañana: hoy no aparece en ningún mazo ni cuenta en las nuevas de hoy, aunque se suba el límite, pero sí en el total y en su nivel.
- RF-64: SI el usuario reactiva una tarjeta sin que haya empezado la sesión del día, ENTONCES EL SISTEMA cuenta la acción para ese día, aunque la sesión anterior haya quedado sin terminar. La tarjeta puede aparecer en la sesión de ese día, y durante esa sesión se la puede deshacer. No aparece en la sesión anterior si se la sigue estudiando.
- RF-50: CUANDO el usuario pospone una tarjeta, EL SISTEMA no la muestra ni la cuenta para hoy en ningún mazo, y mañana la devuelve sola, sin cambiar su nivel, su espera, su facilidad, su fecha ni su fallo sin recuperar. SI era una pendiente, ENTONCES ese día cuenta como atraso. La sigue contando en el total y en su nivel.
- RF-51: CUANDO se suspende o se pospone una tarjeta sin responder, EL SISTEMA no la cuenta como hecha: su lugar lo ocupa la siguiente que corresponda, si hay. SI ya se había respondido hoy, ENTONCES esa respuesta sigue contando en su límite.

### Entrega sin pantallas nuevas
- RF-29: EL SISTEMA ofrece una página de prueba del servidor, con los nombres y las descripciones de cada función en español, desde la que se puede ejecutar cada función de esta spec y ver su resultado.
- RF-30: MIENTRAS no exista la spec 003, EL SISTEMA mantiene las pantallas actuales con todo lo que hacen hoy. Estudian el mazo principal y su campo de nuevas por día cambia el límite de RF-9. Su contador incluye las falladas y los repasos de otros días, sin decir que vienen de antes. Una fallada dejada en un submazo desde la página de prueba aparece en ellas recién en la sesión de otro día. De cada tarjeta muestran todos los significados en un renglón, como ahora, y la pronunciación y la frase del primero. Con el contador en 0 dicen "Estás al día" y la fecha del próximo repaso, también si quedaron pendientes fuera del límite: en ese caso, la fecha es mañana. SI al principal no le queda nada, pero hay una fallada sin acertar en un submazo, ENTONCES igual dicen "Terminaste el repaso" o "Estás al día", aunque la sesión no terminó (RF-61). Es un límite temporal, que se corrige en la spec 003; la página de prueba sí informa en qué mazo queda (RF-18). No muestran submazos, límite de repasos, pendientes fuera del límite, deshacer, las otras frases, audio, suspender ni posponer.

## Requisitos no funcionales
- Con 4929 tarjetas cargadas, los números de todos los mazos se obtienen en menos de 1 segundo en la computadora del usuario.
- Los nombres de los mazos y los mensajes van en español.
- Siguen vigentes, de la spec 001, los dos puntos aceptados por no tener login.

## Casos límite
En los ejemplos, a cada submazo le sobran nuevas, el límite de repasos es 999 y no hay pendientes, salvo que se diga otra cosa. Los de "right" con dos significados usan una versión de prueba de esa tarjeta: la real puede tener más (RF-34).

**Límite de nuevas y mazos**
- Límite de nuevas en 10, sin estudiar: principal 10, submazo 1 10, submazo 2 10. Hace las 10 del submazo 1: principal 0, submazo 1 0, submazo 2 10.
- Después sube el límite a 30: principal 20, submazo 1 20, submazo 2 30. Si estudia el principal, las 20 salen del submazo 1. Si a ese le quedaran 8, saldrían 8 de él y 12 del submazo 2.
- Hace 10 en el submazo 1 y 10 en el 2, con el límite en 10, y lo sube a 30: principal 10, submazo 1 20, submazo 2 20.
- Hace en el principal 10 nuevas que son del submazo 1, con el límite en 10: el submazo 1 también queda en 0.
- Límite en 20 y al submazo 1 le quedan 12 nuevas: el principal da esas 12 y 8 del submazo 2. Después, el submazo 1 queda en 0 y el submazo 2 todavía ofrece 12, que se pueden estudiar hoy.
- Responde "right", que es nueva y en la versión de prueba tiene dos significados: cuenta como una sola nueva.
- Hace 10 con el límite en 10 y lo sube a 15: hoy el principal da 5 más. Mañana empieza con 15.
- Hizo 10 en el submazo 1 y baja el límite a 5: principal 0, submazo 1 0, submazo 2 5.

**Límite de repasos**, con el de nuevas en 20 y el de repasos en 50
- 90 pendientes en un mazo: 50 para repasar y 20 nuevas, 70 en total. Las 40 que no entran quedan pendientes. Con el límite de repasos en 999: 90 y 20, 110 en total.
- 15 pendientes: 15 para repasar y 20 nuevas. Los lugares que sobran en un límite no pasan al otro.
- Primer día, sin pendientes: 0 para repasar y 20 nuevas.
- 60 pendientes en el submazo 1 y 30 en el 2: para repasar, principal 50, submazo 1 50, submazo 2 30. Responde 20 del submazo 1: quedan 30 disponibles, y los tres mazos muestran 30. Responde las 30 del submazo 2: los tres quedan en 0, y las 40 del submazo 1 quedan fuera del límite. Las nuevas siguen en 20 en los tres.
- Terminó 50 repasos y 20 nuevas, y sube las nuevas a 30: aparecen 10 nuevas y ningún repaso.
- Terminó 50 repasos, le quedan 40 pendientes y sube el límite de repasos a 100: aparecen las 40 y ninguna nueva más.
- Hizo 50 repasos y baja el límite a 30: 0 para repasar en todos los mazos. Lo hecho no cambia.
- Falla 5 repasos y los repite: siguen contando como 5, no como 10. Si ya gastó los 50, esas 5 igual vuelven hasta acertarlas.
- Marca "Ya la sé" en una pendiente: cuenta como un repaso hecho. En una nueva: cuenta como una nueva hecha.
- Terminó los 50 y quedaron 40 fuera del límite: el mazo está terminado por hoy y su próximo repaso es mañana. La pantalla actual dice "Estás al día" y muestra esa fecha.

**Falladas y paso de un mazo a otro**
- Falla "house" en el principal y entra al submazo 1: "house" no aparece ahí ni suma en rojo. Vuelve al principal: sigue esperándolo, en rojo. La acierta: no aparece más ese día en ningún mazo.
- Falla "house" en el principal y termina el submazo 1: el submazo queda terminado, el principal sigue con 1 en rojo, y el sistema informa que la sesión no terminó.
- Falla "house" en el submazo 1 y entra al principal: tampoco aparece ahí. Si termina el principal en la pantalla actual, esta dice "Terminaste el repaso"; el sistema informa que queda una fallada en el submazo 1, y eso se ve en la página de prueba.
- La única tarjeta que queda en el mazo es una fallada: aparece enseguida, hasta acertarla.
- Una fallada sale de la lista del mazo y después vuelve: es un repaso común, como en RF-43 de la spec 001.
- La app está abierta en dos lugares, en mazos distintos, y se responde la misma tarjeta en ambos: cuenta la primera respuesta.
- Una tarjeta cambia de submazo porque se corrigió su puesto: conserva su progreso, y lo hecho hoy con ella cuenta en el submazo nuevo. Si era una fallada del submazo viejo, vuelve en el nuevo.
- Todas las tarjetas de un submazo quedan ocultas: el submazo deja de aparecer. Si quedan todas suspendidas, sigue apareciendo, con total 0 y porcentajes en 0.
- A un mazo no le quedan nuevas: informa 0 nuevas y 0 días.

**De un día al siguiente**, con el límite de nuevas en 10. "El lunes del ejemplo" es este: empieza el principal, acierta "water", falla "house" (las dos eran nuevas del submazo 1) y sale con 8 nuevas sin responder.
- El martes, después del lunes del ejemplo: el principal muestra 10 nuevas, 1 en rojo, "house", y 1 para repasar, "water". Las 8 que quedaron del lunes no se suman. "House" sale primero. El submazo 1 muestra 10 nuevas, 0 en rojo y 1 para repasar. Se puede entrar a cualquiera.
- El martes acierta "house": vuelve el miércoles, con su nivel y su facilidad sin cambios. Si antes la falla dos veces más, no bajan otra vez.
- El martes acierta "house", responde "water" y 5 nuevas, y sale con 5 sin hacer. El miércoles el principal da 10 nuevas.
- El martes no entra al principal y hace 5 nuevas en el submazo 1: el principal muestra 5 (10 − 5). El miércoles da 10. "House" sigue en rojo en el principal.
- Lo mismo, pero hace las 10 del submazo 1: el principal muestra 0 nuevas. El miércoles da 10.
- El martes hace las 10 del principal, todas del submazo 1: el submazo 1 queda en 0 y el submazo 2, en 10.
- El martes hace solo 8 en el principal, todas del submazo 1: el principal y el submazo 1 muestran 2.
- Vuelve el viernes: el principal da 10 nuevas, "house" en rojo y "water" con 3 días de atraso. "House" no cuenta atraso.
- Con el límite en 20, deja 8 nuevas sin hacer y pasa diez días sin entrar: al volver, el principal da 20.
- Con el límite en 10, todos los días entra al principal y no hace ninguna: siempre da 10.
- El martes sube el límite a 15: el principal muestra 15. Lo baja a 5: muestra 5. No importa si lo cambia antes o después de elegir un mazo.
- El lunes hizo 10 nuevas en el principal, subió el límite a 30 y salió sin hacer las 20 que aparecieron: el martes da 30.
- Límite de repasos en 50 y 90 pendientes: el lunes responde 30 en el principal y sale. Quedan 60, y el martes tocan 25 más, 85 en total: el principal da 50, y 35 quedan fuera del límite. Siguen pendientes.
- El lunes hace 4 nuevas en el submazo 1, sin entrar al principal, y sale: el martes el submazo 1 da 10, no 16, y el principal da 10. Las 4 vuelven para repasar en los dos.
- El lunes falla "time" en el submazo 1 y sale: el martes "time" está en rojo en el principal. En el submazo 1 no aparece ni se cuenta. Si lo termina, el sistema informa que queda una fallada en el principal. Cuando la acierta ahí, vuelve el miércoles, también en el submazo 1.
- El martes suspende "house": sale del rojo, y siguen las 10 nuevas. Si quiere posponerla, no se puede.
- El martes pospone una de las 10: entra otra en su lugar, y la pospuesta vuelve el miércoles.
- El martes, antes de elegir un mazo, deshace una vez: se anula lo último del lunes, el fallo de "house", que vuelve a ser nueva y sale del rojo. Al empezar el principal hay 10 nuevas, y "water" sigue para repasar. Si deshace dos veces, "water" también vuelve a ser nueva: hay 10 nuevas y nada para repasar ni en rojo. Si ya empezó la sesión del martes, lo del lunes no se puede deshacer.
- El martes acierta "house" y deshace: vuelve a estar en rojo en el principal.
- El lunes a las 23:00 entra al submazo 1, hace 4 nuevas y sigue a las 6:10 sin salir: es la sesión del lunes, y puede terminar las 6 que faltan. Si a las 6:10 sale y vuelve a entrar, es la del martes, con 10 nuevas.
- En una sesión de ayer que sigue abierta sin salir, falla "house" a las 6:05. Si la acierta sin salir, vuelve en la sesión de hoy, como en la spec 001. Si sale sin acertarla, hoy está en rojo en el principal, y al acertarla vuelve mañana.

**Deshacer**
- Responde "house", "water" y "right", y deshace dos veces: se anulan "right" y después "water". Vuelve a estar "water" a la vista, y después "right". "House" queda respondida.
- Deshace dos veces, responde "Bien" en "water" y deshace otra vez: se anula esa última respuesta. Si sigue, se anula "house".
- Llegó a la primera acción de la sesión y deshace otra vez: el sistema informa que no queda nada.
- Deshace un "Ya la sé" sobre una nueva: vuelve a ser nueva y libera su lugar en el límite de nuevas.
- Deshace el primer fallo de una tarjeta y responde "Bien": se calcula como si nunca hubiera fallado.
- Deshace un acierto en una repetición: la tarjeta vuelve a estar fallada en ese mazo, y la facilidad no baja otra vez.
- Hizo 10 nuevas en el principal, baja el límite a 5 y deshace: el límite vuelve a 10 y las 10 siguen hechas. Deshace otra vez: esa tarjeta vuelve a ser nueva y es la actual, y el principal muestra 1.
- Deshace estando en el submazo 2, pero la última respuesta fue en el 1: se anula esa, el sistema informa que es del submazo 1 y el usuario sigue en el 2.
- Deshace un "Bien" y vuelve a responder "Bien": el sorteo se hace de nuevo, y la espera y la fecha pueden ser otras.
- Responde "house", suspende "water" y deshace: vuelve "water" como tarjeta actual, y la respuesta de "house" queda como estaba.
- Suspende una fallada y deshace: vuelve en rojo al mazo donde falló.
- Empezó ayer a las 23:00, sigue a las 6:30 sin salir y deshace: se anula lo último de esa sesión. Desde las 6:00 del día siguiente ya no se puede.
- Responde "water", sube el límite de nuevas de 10 a 20 y deshace: el límite vuelve a 10. Deshace otra vez: se anula "water", que vuelve a ser la actual.
- Guarda los límites sin cambiar ningún valor: no cuenta como acción, y deshacer va a la anterior.
- Ayer se fue sin terminar y hoy reactiva "house" antes de elegir un mazo. Entra al principal y deshace: "house" vuelve a estar suspendida, con su progreso de antes.

**Significados**
- "Right", en la versión de prueba, pasa de una frase a dos significados, "correcto" y "derecha": sigue siendo una tarjeta, en el mismo nivel y con la misma fecha.
- "Do" tiene como segundo significado "como auxiliar no se traduce": es válido y lleva su frase.
- Una aprendida suma un significado que el usuario nunca vio: sigue aprendida, y lo ve recién en su próximo repaso.
- Recuerda un significado y otro no: elige un solo botón para toda la tarjeta. La app no decide por él.
- "Live" se pronuncia distinto como "vivir" y como "en vivo": cada significado tiene su pronunciación escrita. "Right", en la versión de prueba, suena igual en sus dos significados: vale la de la tarjeta.
- Dos significados tienen la misma traducción por error: la app no arranca y dice en qué palabra.

**Variación**
- Aprende 20 nuevas el lunes: las 20 vuelven el martes, porque la espera de 1 día no varía. Si las acierta todas, cada una cae el jueves, el viernes o el sábado. No hay un reparto exacto: cada una que se ubica le baja la chance a ese día para la siguiente.
- Lo mismo, pero el jueves ya tenía 10 y los otros días ninguna: a la primera tarjeta le puede tocar cualquiera de los tres, y el jueves es el que menos chance tiene.
- Acierta "house" con espera de 1 y facilidad 2,50: la calculada es 3 y sale entre 2 y 4. Si sale 4, la próxima calculada es 10 y sale entre 8 y 12. Si sale 2, la próxima calculada es 5 y sale entre 4 y 6.
- Acierta con espera de 2 y facilidad 1,30: la calculada es 3 y sale 3 o 4, porque tiene que ser al menos 1 día más que la anterior.
- Con espera de 20, facilidad 2,50 y 4 días de atraso: el descuento da 40 y sale entre 36 y 44. Con 8 días de atraso da 30, y sale entre 27 y 33.
- Con espera de 50 y facilidad 2,50, llega al máximo: sale entre 112 y 120. Si sale 114, la próxima sale entre 115 y 120. Cuando ya está en 120, sigue en 120.
- Con espera de 120 y atraso, sale entre 89 y 103 si fueron de 3 a 7 días, y entre 66 y 78 si fueron 8 o más.
- "Ya la sé" en una nueva: la calculada es 3 y sale entre 2 y 4.

**Suspender y posponer**
- Suspende una nueva, con el límite en 10: hoy ve igual 10 nuevas, porque entra la siguiente.
- El mazo tiene 250 tarjetas, 50 aprendidas (20,0 %), y suspende 10 nuevas: el total pasa a 240 y las aprendidas, a 20,8 %.
- Suspende "house" en vista 4 y la reactiva: vuelve como nueva. En el historial siguen sus repasos y hay un registro del reinicio.
- Empezó a estudiar y reactiva "house": hoy no aparece, ni siquiera al subir el límite. Mañana es una de las nuevas del día.
- Reactiva "house" a la mañana, antes de elegir un mazo: puede aparecer ese mismo día, si por su puesto entra en el límite.
- Falla una tarjeta, la suspende cuando vuelve a aparecer y la reactiva el mismo día: esa respuesta sigue contando en su límite, y la tarjeta vuelve mañana como nueva. No puede contar dos veces el mismo día.
- Suspende una fallada: sale de la sesión. Si la reactiva, vuelve mañana como nueva, no en rojo.
- Reactiva "house" sin querer y deshace: vuelve a estar suspendida, con su progreso de antes. El historial guarda el reinicio y su anulación.
- Reactiva la misma tarjeta en dos pestañas: se reinicia una sola vez.
- Quiere posponer una fallada sin acertar: el sistema no lo hace y le dice que primero la acierte.
- Suspende o pospone la última tarjeta que quedaba: el mazo se termina por hoy. Si pospuso alguna, el próximo repaso es mañana.
- Pospone todos los días la misma tarjeta: el atraso se suma y, desde 3 días, acorta la espera al acertarla.
- Pospone a las 6:10 en una sesión que empezó ayer y sigue abierta sin salir: la tarjeta vuelve en la sesión de hoy.
- Una suspendida sale de la lista del mazo y después vuelve: sigue suspendida.
- Suspende la misma tarjeta en dos pestañas: se suspende una sola vez.

## Fuera de alcance
- Pantallas nuevas y botones de todo lo que suma esta spec, incluido el de ajustes a la derecha de cada mazo: spec 003.
- Todo lo del audio: entregarlo desde el servidor, elegir la voz, generarlo y mostrarlo en la pantalla. Spec 003.
- Copia de seguridad automática, y hacerla o recuperarla desde la app: más adelante, sin fecha. En esta entrega se hace con un comando, antes de actualizar.
- Atajos de teclado (espacio, 1 y 2): spec 003.
- Detección de tarjetas difíciles: el usuario decidió no hacerla.
- Escribir las 4679 tarjetas que faltan. No se empieza hasta que el formato de varios significados esté definido y aprobado.
- Un tope que sume nuevas y repasos, límites distintos para cada submazo y límites que valgan solo por hoy.
- Crear, renombrar, mover o borrar mazos, y submazos dentro de otros submazos.
- Una tarjeta aparte, o un nivel aparte, por cada significado.
- Suspender o posponer varias tarjetas juntas o un mazo entero, y posponer por más de un día.
- Reactivar una tarjeta conservando su progreso.
- Rehacer lo que se deshizo, y deshacer acciones más viejas que las que permite RF-26.
- Cambiar las fechas que ya están programadas.
- Buscar, editar o marcar tarjetas desde la app, calendario y racha.
- Login y varios usuarios.

## Criterios de finalización
- Todos los RF tienen su test en verde, y los de la spec 001 que no cambian siguen en verde.
- Los ejemplos con números de "Casos límite" tienen cada uno su test.
- Demo desde la página de prueba, con tarjetas de muestra en dos submazos: estudiar el submazo 1, ver que descuenta del principal, subir el límite de nuevas, estudiar el principal, fallar, cambiar de mazo, volver, acertar y deshacer dos veces.
- Demo desde la página de prueba: bajar el límite de repasos con pendientes cargadas en dos submazos, ver que las nuevas no cambian y que un repaso hecho en un submazo descuenta de los dos.
- Demo con el cambio de día: dejar nuevas sin responder en el principal y una fallada en un submazo, volver al día siguiente, ver que el submazo se abre y empieza de cero, y que el principal muestra primero la fallada y los repasos que quedaron, con las nuevas del límite y ninguna más, también en la pantalla actual.
- Demo desde la página de prueba: suspender, reactivar y posponer.
- Demo de las pantallas actuales, en 375 px y en escritorio: repasar y cambiar el límite de nuevas sin errores.
- Las 250 tarjetas se revisaron una por una, cumplen RF-32 a RF-35 y cada significado se comprobó en el diccionario anotado. Las correcciones del usuario no bloquean la entrega.
- Hay un comando que guarda una copia de la base y de la lista del mazo, y otro que la recupera. Se usa antes de actualizar la base real, y se comprobó que la copia se puede recuperar. Al actualizar no se pierde ningún dato. Es una herramienta de la entrega, no una función de la app.

## Dudas abiertas
- Ninguna.
