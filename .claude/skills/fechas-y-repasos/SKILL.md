---
name: fechas-y-repasos
description: "Usala siempre que escribas, cambies o revises código con fechas, repasos, niveles de palabras o racha, tanto en el backend como en el frontend."
---
# Fechas y repasos

## Fechas
- "Hoy" es el día en la zona horaria del usuario y empieza a las 6:00: `LocalDateTime.now(clock.withZone(zonaDelUsuario)).minusHours(6).toLocalDate()`. Nunca `LocalDate.now()` solo.
- Las funciones del dominio reciben `today` como parámetro. No leen el reloj. Mientras hay una sesión en curso, `today` es el día en que empezó.
- El momento exacto de un repaso se guarda como `Instant`. El próximo repaso, como `LocalDate`.
- Para sumar días se usa `plusDays`, nunca horas ni milisegundos.
- En el frontend, nunca `toISOString()` para obtener el día: lo devuelve en UTC.

## Repasos
- Cada tarjeta guarda tres datos por separado: nivel, espera (de 1 a 120 días, ya variada) y facilidad (de 1,30 a 3,00). La facilidad se guarda como entero: 250 es 2,50. También guarda si tiene un fallo sin recuperar.
- La primera respuesta a una tarjeta nueva, sea "Bien" u "Otra vez", la pasa a vista 1, con espera de 1 día y facilidad 2,50. Vuelve mañana.
- "Bien" multiplica la espera guardada por la facilidad: al menos 1 día más que antes y 120 como máximo. No cambia la facilidad. Sube un nivel, hasta vista 5; una aprendida sigue aprendida.
- "Otra vez" vuelve la espera a 1 día, baja la facilidad 0,20 y baja un nivel, hasta vista 1; una aprendida pasa a vista 5. Todo eso, una sola vez por fallo: hasta que se acierta, volver a fallarla no cambia nada, ni ese día ni los siguientes.
- "Otra vez" muestra la tarjeta de nuevo después de otras 5 respuestas en ese mazo, sin esperar un tiempo. No cuentan suspender, posponer ni las respuestas anuladas. Si quedan menos de 5 tarjetas, va después de las que quedan.
- "Bien" en la repetición no cambia el nivel, la espera ni la facilidad: la tarjeta vuelve el día siguiente al de la sesión en que se acertó. No recupera el fallo.
- "Ya la sé" pasa la tarjeta a aprendida, pone la facilidad en 3,00 y multiplica la espera por 3: al menos 1 día más que antes y 120 como máximo. Una nueva cuenta como espera de 1 día. En las tarjetas, es la única forma de llegar a aprendida. Está deshabilitada desde que la tarjeta falla hasta que recibe un "Bien" que no sea en una repetición.
- La espera calculada se redondea una sola vez, después del atraso, al entero más cercano (la mitad, hacia arriba). Recién ahí se le aplica la variación.
- Ni un mazo ni la sesión terminan mientras quede una fallada sin acertar. Una fallada deja de serlo solo si se acierta, se deshace el fallo, se suspende o sale de la lista.
- Hay una sesión por día, para todos los mazos. Si está abierta a las 6:00, se mantiene hasta que el usuario termine el mazo en el que está o salga, y como máximo hasta el cambio de día siguiente. Elegir un mazo, aunque sea el mismo, cuenta como salir. Todas sus respuestas usan como `today` el día en que empezó.
- Cada respuesta se guarda como un registro nuevo, con su tipo y con el nivel, la espera y la facilidad antes y después. Anular una respuesta, reiniciar una tarjeta y anular un reinicio agregan otro registro (`CardCorrected`). Ninguno se modifica ni se borra.

## Variación
- Se aplica a "Bien" y "Ya la sé" cuando la espera calculada es de 3 días o más, después del máximo, del atraso y del redondeo. Con 1 o 2 días no hay variación.
- **Margen:** 1 día, más el 15 % de los días que están entre 2,5 y 7, el 10 % de los que están entre 7 y 20 y el 5 % de los que pasan de 20.
- **Rango:** la espera menos el margen y más el margen, con los dos extremos redondeados al entero más cercano. Empieza, como poco, en la espera anterior más 1 día, salvo que el atraso la haya acortado. Ningún extremo pasa de 120.
- Si la espera ya era de 119 o 120 y el atraso no la acorta, queda en 120, sin variación.
- El día se sortea dentro del rango. Pueden salir todos. Con la misma cantidad de tarjetas, uno más cercano tiene más chance, pero no más del doble. Si a un día se le suman tarjetas, su chance baja. Uno con al menos una tarjeta más que otro y, además, el doble o más, tiene siempre menos chance que ese otro.
- Para el sorteo se cuentan las tarjetas de todos los mazos programadas para cada fecha, sin la que se responde, las ocultas ni las suspendidas.
- Se guarda la espera ya variada: con ella se programa el próximo repaso y se calcula la siguiente.
- Se sortea una sola vez por respuesta. Recargar, reiniciar o repetir el pedido no cambia la fecha. Si se deshace y se responde otra vez, el sorteo es nuevo.
- El azar llega como parámetro, igual que `today`: así el cálculo sigue siendo una función pura.

## Atraso
- Los días de atraso van desde la fecha del próximo repaso hasta `today`. Cada tarjeta cuenta los suyos: las que no tocaban en los días perdidos siguen igual.
- Mientras no se responde, una tarjeta atrasada queda pendiente y no cambia, también si no entró en el límite de repasos o se pospuso: esos días cuentan como atraso.
- Al responder "Bien", acorta la espera nueva, después de aplicar el máximo de 120: hasta 2 días, nada; de 3 a 7, un 20 %; 8 o más, un 40 %. En los dos últimos casos puede quedar igual o menor que la anterior, pero nunca menos que 1 día. No cambia la facilidad, y el nivel sube igual.
- Con "Otra vez" o "Ya la sé", el atraso no descuenta nada. Una fallada sin acertar no cuenta atraso.

## Límites y mazos
- El límite de nuevas y el de repasos son independientes, van de 1 a 999 y valen para todos los mazos. Empiezan en 20 y 999.
- Cada mazo descuenta del límite de nuevas las nuevas que se hicieron hoy con tarjetas suyas. El de repasos es uno para todos los mazos en conjunto. Una tarjeta cuenta una vez por día y las repeticiones no gastan ninguno.
- Los repasos van de la fecha más antigua a la más reciente. Los que no entran en el límite siguen pendientes, sin cambios.
- Una fallada se repite solo en el mazo donde falló, aunque el límite ya esté gastado. Una vez acertada, no aparece ese día en ningún mazo.
- Un mazo terminado vuelve mañana si quedaron repasos fuera del límite o hay pospuestas. Si no, en la fecha más cercana de sus tarjetas; si esa ya pasó, mañana.

## De un día al siguiente
- El día nuevo empieza cuando el usuario elige un mazo, no a las 6:00. Los números que se consultan desde las 6:00 ya son los del día nuevo.
- Las falladas sin acertar pasan todas al principal, en rojo, y salen primero, desde la que falló antes. Es el mismo fallo: no gastan límite, no bajan otra vez y "Ya la sé" sigue deshabilitada.
- Las nuevas no se acumulan: cada día da las del límite. Los repasos sin responder siguen pendientes y no agrandan el límite de ese día.
- Ningún mazo bloquea a otro.

## Suspender, posponer y deshacer
- Suspendida: no aparece ni cuenta en ningún número, fecha ni sorteo. Si ya se había respondido hoy, esa respuesta sigue gastando su límite. Al reactivarla vuelve como nueva, sin progreso. Si la sesión del día ya empezó, entra mañana.
- Reactivar antes de empezar la sesión del día cuenta para ese día, aunque la anterior haya quedado sin terminar: la tarjeta puede aparecer en la sesión de ese día, y durante esa sesión se puede deshacer. No aparece en la anterior si se la sigue estudiando.
- Pospuesta: vuelve mañana sin ningún cambio. Una fallada sin acertar no se puede posponer.
- Deshacer una respuesta devuelve el nivel, la espera, la facilidad, la fecha y el fallo sin recuperar que tenía la tarjeta. Se puede hasta que empiece la sesión siguiente y, como máximo, hasta el segundo cambio de día.

## Casos que hay que probar
"Calculada" es la espera antes de la variación. Las series de calculadas suponen que la variación no mueve ninguna: se prueban con una variación que no cambia nada.
- [ ] Un repaso a las 23:50 y otro a las 00:10 del usuario caen en el mismo día; uno a las 5:59 y otro a las 6:01, en sesiones distintas, en días distintos.
- [ ] Una sesión que empieza a las 5:50 y sigue a las 6:10 cuenta entera para el día anterior. Si sale y vuelve a las 6:10, empieza la del día nuevo.
- [ ] El servidor está en UTC y el usuario en Buenos Aires.
- [ ] Siempre "Bien" a tiempo: calculadas de 1, 3, 8, 20, 50 y 120 días. Llega a vista 5 con la de 50 y no pasa de ese nivel. Con espera de 120, vuelve a los 120.
- [ ] Fallar en vista 4, con espera de 20 y facilidad 2,50, y acertar en la repetición: vista 3, facilidad 2,30 y vuelve mañana. Si mañana acierta, vista 4 y 2 días; si falla, vista 2 y facilidad 2,10.
- [ ] Con facilidad 2,30 y siempre "Bien": calculadas de 1, 2, 5, 12, 28, 64 y 120, sin que cambie la facilidad.
- [ ] Espera de 20 y facilidad 2,50: con 0 a 2 días de atraso, calculada de 50 y sale de 46 a 54; con 3 a 7, 40 y de 36 a 44; con 8 o más, 30 y de 27 a 33.
- [ ] Aprendida con espera de 120: a tiempo, 120 días sin variación; con 3 a 7 de atraso, calculada de 96 y sale de 89 a 103; con 8 o más, 72 y de 66 a 78. Sigue aprendida.
- [ ] Cuatro días sin estudiar: solo se acorta la espera de las tarjetas con 3 días de atraso o más; las que tocan más adelante siguen en su fecha.
- [ ] Una aprendida con facilidad 3,00 falla: vista 5, facilidad 2,80 y vuelve mañana. Si mañana acierta, sigue en vista 5, con calculada de 3 días.
- [ ] "Ya la sé" en una nueva: aprendida, calculada de 3 días (sale de 2 a 4), y después 9, 27, 81 y 120. Con espera de 50: calculada de 120.
- [ ] Fallar tres veces en la misma sesión, o hoy y otra vez mañana sin haberla acertado: el nivel y la facilidad bajan una sola vez.
- [ ] Fallar varias veces una tarjeta nueva: vista 1, facilidad 2,50 y vuelve mañana.
- [ ] La facilidad no baja de 1,30. Con espera de 1 y facilidad 1,30, "Bien" da 2 días.
- [ ] Fallar cuando quedan menos de 5 tarjetas, o cuando es la única.
- [ ] El usuario vuelve después de varias semanas sin estudiar.
- [ ] Rango de cada calculada: 3, de 2 a 4; 5, de 4 a 6; 8, de 6 a 10; 10, de 8 a 12; 20, de 17 a 23; 30, de 27 a 33; 40, de 36 a 44; 50, de 46 a 54; 72, de 66 a 78; 96, de 89 a 103; 120, de 112 a 120.
- [ ] Espera de 2 y facilidad 1,30: calculada de 3 y sale 3 o 4, por el mínimo. Espera de 114 y facilidad 2,50: sale de 115 a 120.
- [ ] Si sale 4 en lugar de 3, la siguiente se calcula con 4: con facilidad 2,50, 10 días.
- [ ] Con el mismo azar, el resultado es el mismo. El mismo pedido repetido no cambia la fecha.
- [ ] Falla el lunes en un submazo y sale: el martes está en rojo en el principal. La acierta y vuelve el miércoles, sin otra baja y sin atraso.
- [ ] Deja nuevas sin hacer varios días: cada día da solo las del límite.

Al terminar, indicá qué casos comprobaste y con qué test.
