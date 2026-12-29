---
name: fechas-y-repasos
description: "Usala siempre que escribas, cambies o revises código con fechas, repasos, niveles de palabras o racha, tanto en el backend como en el frontend."
---
# Fechas y repasos

## Fechas
- "Hoy" es el día en la zona horaria del usuario y empieza a las 6:00: `LocalDateTime.now(clock.withZone(zonaDelUsuario)).minusHours(6).toLocalDate()`. Nunca `LocalDate.now()` solo.
- Las funciones del dominio reciben `today` como parámetro. No leen el reloj.
- El momento exacto de un repaso se guarda como `Instant`. El próximo repaso, como `LocalDate`.
- Para sumar días se usa `plusDays`, nunca horas ni milisegundos.
- En el frontend, nunca `toISOString()` para obtener el día: lo devuelve en UTC.

## Repasos
- Cada tarjeta guarda tres datos por separado: nivel, espera (de 1 a 120 días) y facilidad (de 1,30 a 3,00). La facilidad se guarda como entero: 250 es 2,50.
- La primera respuesta a una tarjeta nueva, sea "Bien" u "Otra vez", la pasa a vista 1, con espera de 1 día y facilidad 2,50. Vuelve mañana.
- "Bien" multiplica la espera por la facilidad: al menos 1 día más que antes y 120 como máximo. No cambia la facilidad. Sube un nivel, hasta vista 5; una aprendida sigue aprendida.
- "Otra vez" vuelve la espera a 1 día, baja la facilidad 0,20 y baja un nivel, hasta vista 1; una aprendida pasa a vista 5. Todo eso, una sola vez por sesión.
- "Otra vez" muestra la tarjeta de nuevo después de otras 5, sin esperar un tiempo. Si quedan menos de 5, va después de las que quedan.
- "Bien" en la repetición no cambia el nivel, la espera ni la facilidad: la tarjeta vuelve mañana.
- "Ya la sé" pasa la tarjeta a aprendida, pone la facilidad en 3,00 y multiplica la espera por 3, hasta 120 y sin mínimo. Una nueva cuenta como espera de 1 día. En las tarjetas, es la única forma de llegar a aprendida. Está deshabilitada desde que la tarjeta falla hasta que recibe un "Bien" en una sesión posterior.
- La espera se redondea una sola vez, al final, al entero más cercano (la mitad, hacia arriba).
- La sesión termina cuando la última respuesta de cada tarjeta es "Bien" o "Ya la sé".
- Una sesión abierta a las 6:00 se mantiene hasta que el usuario la complete o salga, y como máximo hasta el cambio de día siguiente. Todas sus respuestas usan como `today` el día en que empezó.
- Cada respuesta se guarda como un registro nuevo, con su tipo y con el nivel, la espera y la facilidad antes y después. No se modifica ni se borra.

## Atraso
- Los días de atraso van desde la fecha del próximo repaso hasta `today`. Cada tarjeta cuenta los suyos: las que no tocaban en los días perdidos siguen igual.
- Mientras no se responde, una tarjeta atrasada queda pendiente y no cambia.
- Al responder "Bien", acorta la espera nueva, después de aplicar el máximo de 120: hasta 2 días, nada; de 3 a 7, un 20 %; 8 o más, un 40 %. En los dos últimos casos puede quedar igual o menor que la anterior, pero nunca menos que 1 día. No cambia la facilidad, y el nivel sube igual.
- Con "Otra vez" o "Ya la sé", el atraso no descuenta nada.

## Casos que hay que probar
- [ ] Un repaso a las 23:50 y otro a las 00:10 del usuario caen en el mismo día; uno a las 5:59 y otro a las 6:01, en sesiones distintas, en días distintos.
- [ ] Una sesión que empieza a las 5:50 y sigue a las 6:10 cuenta entera para el día anterior. Si sale y vuelve a las 6:10, empieza la del día nuevo.
- [ ] El servidor está en UTC y el usuario en Buenos Aires.
- [ ] Siempre "Bien" a tiempo: esperas de 1, 3, 8, 20, 50 y 120 días. Llega a vista 5 con la de 50 y no pasa de ese nivel. Con espera de 120, vuelve a los 120.
- [ ] Fallar en vista 4, con espera de 20 y facilidad 2,50, y acertar en la repetición: vista 3, facilidad 2,30 y vuelve mañana. Si mañana acierta, vista 4 y 2 días; si falla, vista 2 y facilidad 2,10.
- [ ] Con facilidad 2,30 y siempre "Bien": esperas de 1, 2, 5, 12, 28, 64 y 120, sin que cambie la facilidad.
- [ ] Espera de 20 y facilidad 2,50: con 0 a 2 días de atraso, 50 días; con 3 a 7, 40; con 8 o más, 30.
- [ ] Aprendida con espera de 120: a tiempo, 120 días; con 3 a 7 de atraso, 96; con 8 o más, 72. Sigue aprendida.
- [ ] Cuatro días sin estudiar: solo se acorta la espera de las tarjetas con 3 días de atraso o más; las que tocan más adelante siguen en su fecha.
- [ ] Una aprendida con facilidad 3,00 falla: vista 5, facilidad 2,80 y vuelve mañana. Si mañana acierta, sigue en vista 5 y vuelve a los 3 días.
- [ ] "Ya la sé" en una nueva: aprendida, 3 días, y después 9, 27, 81 y 120. Con espera de 50: 120.
- [ ] Fallar tres veces en la misma sesión: el nivel y la facilidad bajan una sola vez.
- [ ] Fallar varias veces una tarjeta nueva: vista 1, facilidad 2,50 y vuelve mañana.
- [ ] La facilidad no baja de 1,30. Con espera de 1 y facilidad 1,30, "Bien" da 2 días.
- [ ] Fallar cuando quedan menos de 5 tarjetas, o cuando es la única.
- [ ] El usuario vuelve después de varias semanas sin estudiar.

Al terminar, indicá qué casos comprobaste y con qué test.
