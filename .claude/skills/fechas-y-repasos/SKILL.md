---
name: fechas-y-repasos
description: "Usala siempre que escribas, cambies o revises código con fechas, repasos, niveles de palabras o racha, tanto en el backend como en el frontend."
---
# Fechas y repasos

## Fechas
- "Hoy" es el día en la zona horaria del usuario: `LocalDate.now(clock.withZone(zonaDelUsuario))`. Nunca `LocalDate.now()` solo.
- Las funciones del dominio reciben `today` como parámetro. No leen el reloj.
- El momento exacto de un repaso se guarda como `Instant`. El próximo repaso, como `LocalDate`.
- La repetición a los 10 minutos también se guarda como `Instant`, porque ahí importa la hora.
- Para sumar días se usa `plusDays`, nunca horas ni milisegundos.
- En el frontend, nunca `toISOString()` para obtener el día: lo devuelve en UTC.

## Repasos
- Días hasta el próximo repaso: vista 1, 1; vista 2, 3; vista 3, 8; vista 4, 20; vista 5, 50; aprendida, 125 y después 150 (máximo).
- "Bien" sube un nivel. Al acertar en vista 5, pasa a aprendida.
- "Otra vez" no baja el nivel la primera vez: la tarjeta vuelve a los 10 minutos y al día siguiente. Si falla de nuevo en alguna de esas dos, baja un nivel.
- Acertar en la repetición de los 10 minutos no sube el nivel: la tarjeta queda igual y se repasa al día siguiente. Si ese día la acierta, sube un nivel.
- Cada respuesta se guarda como un registro nuevo. No se modifica ni se borra.

## Casos que hay que probar
- [ ] Un repaso a las 23:50 y otro a las 00:10 del usuario caen en días distintos.
- [ ] El servidor está en UTC y el usuario en Buenos Aires.
- [ ] Vista 1 no baja más, y aprendida no pasa de 150 días.
- [ ] Fallar, acertar a los 10 minutos y fallar al día siguiente baja un solo nivel.
- [ ] Fallar en vista 3, acertar a los 10 minutos: sigue en vista 3 y se repasa mañana. Si mañana acierta, pasa a vista 4.
- [ ] El usuario vuelve después de varias semanas sin estudiar.

Al terminar, indicá qué casos comprobaste y con qué test.
