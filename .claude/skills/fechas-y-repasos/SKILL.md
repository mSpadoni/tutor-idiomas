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
- Días hasta el próximo repaso: vista 1, 1; vista 2, 3; vista 3, 8; vista 4, 20; vista 5, 30; aprendida, 45 al llegar y después 60 (máximo).
- La primera respuesta a una tarjeta nueva, sea "Bien" u "Otra vez", la pasa a vista 1 y vuelve mañana.
- "Bien" sube un nivel. Al acertar en vista 5, pasa a aprendida.
- "Otra vez" muestra la tarjeta de nuevo después de otras 5, sin esperar un tiempo. Si quedan menos de 5, va después de las que queden. Además, siempre vuelve mañana, también si es aprendida.
- El primer fallo no baja el nivel. Desde el segundo, cada uno baja uno, hasta vista 1. La cuenta no vence: sigue hasta que recibe un "Bien" en una sesión posterior.
- "Bien" en la repetición no sube el nivel: la tarjeta queda igual y se repasa mañana. Si mañana la acierta, sube un nivel; si es aprendida, vuelve a los 45 días.
- "Ya la sé" pasa la tarjeta a aprendida: 45 días, o 60 si ya lo era. Está deshabilitada mientras haya un fallo sin recuperar.
- La sesión termina cuando la última respuesta de cada tarjeta es "Bien" o "Ya la sé".
- Una sesión abierta a las 6:00 se mantiene hasta que el usuario la complete o salga, y como máximo hasta el cambio de día siguiente. Todas sus respuestas usan como `today` el día en que empezó.
- Cada respuesta y cada baja por atraso se guarda como un registro nuevo, con su tipo. No se modifica ni se borra.

## Atraso
- Una tarjeta que no se repasa, fallada o no, baja un nivel cuando sus días de atraso llegan a su tolerancia: 1 para la primera baja, 2, 4, 6 y 5 desde la quinta. Los días se cuentan desde la baja anterior. Al llegar a vista 1, vuelve a empezar por la primera.
- Sin bajas anteriores, vista 5 baja a los 1, 3, 7 y 13 días de la fecha. En las aprendidas no cuentan los 2 primeros días: baja a los 3, 5, 9, 15 y 20.
- Las bajas se aplican antes de mostrar la tarjeta y antes de aplicar su respuesta.

## Casos que hay que probar
- [ ] Un repaso a las 23:50 y otro a las 00:10 del usuario caen en el mismo día; uno a las 5:59 y otro a las 6:01, en sesiones distintas, en días distintos.
- [ ] Una sesión que empieza a las 5:50 y sigue a las 6:10 cuenta entera para el día anterior. Si sale y vuelve a las 6:10, empieza la del día nuevo.
- [ ] El servidor está en UTC y el usuario en Buenos Aires.
- [ ] Vista 1 no baja más, y aprendida no pasa de 60 días.
- [ ] Fallar en vista 3 y acertar en la repetición: sigue en vista 3. Si mañana acierta, pasa a vista 4; si falla, baja a vista 2.
- [ ] Lo mismo, pero con 4 días de atraso: la encuentra en vista 1.
- [ ] Una aprendida con 2 días de atraso no baja; con 3, baja a vista 5; con 20, llega a vista 1.
- [ ] La tolerancia sigue donde estaba si la repasa antes de llegar a vista 1, y vuelve a la primera al llegar.
- [ ] Una aprendida falla y acierta en la repetición: vuelve mañana. Si mañana acierta, vuelve a los 45 días; si falla, baja a vista 5.
- [ ] Fallar tres veces en vista 4 en la misma sesión: queda en vista 2.
- [ ] Fallar varias veces una tarjeta nueva: queda en vista 1.
- [ ] Fallar cuando quedan menos de 5 tarjetas, o cuando es la única.
- [ ] El usuario vuelve después de varias semanas sin estudiar.

Al terminar, indicá qué casos comprobaste y con qué test.
