# Señales de mal diseño

| Señal | Cómo se ve en esta app | Qué hacer |
|---|---|---|
| Nombre que no dice nada | `CardHelper`, `processData` | Nombrarla por lo que hace: `calculateNextReviewDate`. Si no sale un nombre, el diseño no está claro |
| Código duplicado | El control "de 1 a 999" en el controller y en el caso de uso | Una sola vez, en `domain` |
| Envidia de datos | Un caso de uso pide el nivel, la espera y la fecha de una tarjeta para decidir algo | Llevar esa decisión a la tarjeta o a la regla que la usa |
| Datos que viajan juntos | Nivel, espera y facilidad, siempre los tres, antes y después | Un `record` que los junte |
| Dato suelto que merece un tipo | Un límite que es un `int` y se controla en cada lugar | Un `record` que se controla al crearse, como `StudyLimits` |
| El mismo `switch` en varios lados | "Bien", "Otra vez" y "Ya la sé" en tres clases | Una clase por caso, o un solo lugar que decida |
| Un cambio, muchos archivos | Sumar un botón obliga a tocar seis clases | Juntar lo que cambia junto |
| Una clase, muchos motivos | La misma clase cambia por el límite, por el audio y por la pantalla | Separarla por motivo |
| Hecho por las dudas | Un parámetro o una interfaz que la spec no pide | Borrarlo |
| Cadena de llamadas | `session.queue().current().get().cardId()` desde otra capa | Un método en el primero que dé la respuesta |
| Intermediario | Un caso de uso cuyo único método llama al repositorio | Juntarlo con uno relacionado |
| Herencia que sobra | Una hija que anula lo que hereda | Composición |

## No son un problema
- Una clase de solo datos que lleva información entre capas, como `SessionResponse`.
- Un `switch` sobre un `enum`, si está una sola vez.
- Funciones puras en una clase aparte, como `ReviewSchedule`: la constitución pide que los cálculos no dependan de nada.
- Traducir entre `Card` y `CardProgressEntity`: es el costo de separar las reglas de la base.
