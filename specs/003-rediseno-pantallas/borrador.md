# Borrador para la spec 003 — Aviso de cambios del mazo

**No aprobado. No es una spec y no se implementa.** Son notas para no volver a preguntar lo que ya se habló. Cuando se escriba la spec 003, va en esta misma carpeta, como `spec.md`, y toma de acá lo que sirva. Los RF se numeran en ese momento.

## De dónde sale
- El aviso se definió el 2026-12-28 dentro de la spec 001 y ese mismo día el usuario lo pasó a la 003, junto con el rediseño de todas las pantallas, más parecido a Anki. El rediseño todavía no se definió.
- En la 001 quedó lo que el aviso necesita: ocultar las palabras que salen de la lista y conservar su progreso.
- Orden acordado: primero la spec 002, después esta.
- En la 001 estos requisitos eran RF-44, 45, 46, 48 y 50. Allá esos números no se reutilizan.

## Historia de usuario
Como estudiante quiero que la app me avise qué palabras entraron y salieron del mazo cuando corrijo la lista, para comprobar que el cambio se aplicó.

## Requisitos ya conversados
Las letras son solo para nombrarlos en este archivo.

- **A. Qué dice.** CUANDO entran o salen palabras del mazo, EL SISTEMA lo informa en la pantalla del mazo con un aviso que dice cuáles salieron y cuáles entraron. Por ejemplo: "Se actualizó el mazo: salió hause y entró house". Las que salen y las que entran se tratan por separado: hasta 5 muestra sus nombres; con más, solo la cantidad. No avisa en la primera carga, con el mazo vacío, ni si cambia solo otro dato de una palabra.
- **B. Cómo se va.** CUANDO pasan 8 segundos desde que apareció el aviso, EL SISTEMA lo hace desaparecer solo, desvaneciéndolo durante 1 segundo. MIENTRAS el puntero o el foco del teclado están sobre el aviso, no desaparece; cuando salen, o si se lo toca en el celular, los 8 segundos empiezan de nuevo. El tiempo corre solo con la pantalla a la vista. SI el dispositivo pide reducir el movimiento, ENTONCES desaparece sin animación.
- **C. Una sola vez.** EL SISTEMA muestra el aviso de cada cambio una sola vez: la primera vez que se abre la pantalla del mazo después de ese cambio. Cuenta como mostrado desde que aparece. SI la lista cambia otra vez antes de eso, ENTONCES un solo aviso junta la diferencia entre el mazo actual y el que había en el último aviso mostrado o, si no hubo ninguno, en la primera carga.
- **D. La línea que queda.** MIENTRAS no hay un aviso a la vista y ya se mostró alguno, EL SISTEMA deja en la pantalla del mazo la línea "Último cambio del mazo", cerrada. Al activarla se abre y muestra el mismo texto del último aviso; al activarla otra vez, se cierra. Se usa también con el teclado, y los lectores de pantalla anuncian si está abierta o cerrada. Sigue ahí al recargar la pantalla y al reiniciar la app. SI todavía no se mostró ningún aviso, ENTONCES la línea no aparece.
- **E. Los nombres completos.** CUANDO se abre la línea de un aviso que mostró solo la cantidad de palabras, EL SISTEMA muestra además los nombres de todas las que salieron y entraron.
- **Accesibilidad.** Los lectores de pantalla anuncian el aviso sin que se mueva el foco. Se puede llegar a él con el teclado, y no tapa el contador ni las acciones.

## Casos límite ya conversados
- De las 10 tarjetas de muestra se pasa a la lista de 250: hay aviso, porque el mazo ya no estaba vacío.
- Se corrige solo la frase de una palabra: no hay aviso.
- El archivo de la lista falta y el mazo queda como estaba: no hay aviso.
- Salen 12 palabras y entra "house": "Se actualizó el mazo: salieron 12 palabras y entró house". Si solo salen o solo entran, nombra solo esa parte.
- Se corrige "hause" por "hose" y después por "house", sin abrir el mazo en el medio: un solo aviso dice que salió "hause" y entró "house". Si una palabra sale y vuelve antes del aviso, no se la nombra; si no hay otra diferencia, no hay aviso.
- No se puede cargar el mazo: se ve el error de siempre y el aviso queda sin mostrar hasta que la carga funcione.
- El usuario recarga la pantalla o empieza el repaso antes de los 8 segundos: el aviso no vuelve a aparecer, y al volver al mazo está la línea.
- La lista cambia otra vez después de un aviso: sale el aviso nuevo y, cuando desaparece, la línea muestra ese texto y ya no el anterior.
- La app se usa por primera vez o el mazo nunca cambió: no hay aviso ni línea.
- El mazo se abre en dos pestañas: el aviso sale en la primera. Si se abren a la vez, puede salir en las dos.
- El aviso apareció, pero no se pudo guardar que ya se mostró: vuelve a aparecer la próxima vez que se abre el mazo.

## Decisiones de plan ya pensadas
Tampoco están aprobadas. Hay que revisarlas contra el código que exista en ese momento.

### API
- `GET /api/deck` suma `notice` = `{ id, shown, removed, added }`, o null si nunca hubo un cambio. Devuelve solo el último.
- `PUT /api/deck/notices/{id}/shown`, sin cuerpo → 204. Anota que ese aviso ya se mostró. Repetirlo no cambia nada; si el id no existe, 404.
- Lo marca un `PUT` aparte y no el `GET`, porque un `GET` no debe cambiar datos: el navegador puede repetirlo, y el aviso se perdería sin verse.
- El servidor manda las palabras y la pantalla arma la frase, porque la línea necesita los nombres y cada palabra se marca como inglés (`lang="en"`).

### Datos
- **`deck_notice`:** el id del aviso y si ya se mostró.
- **`deck_notice_word`:** las palabras de cada aviso y, de cada una, si entró o salió.
- Van en una migración nueva, con el número que siga.
- "Ya se mostró" se guarda en la base y no en `localStorage`, para que no se repita en otro dispositivo.
- El cambio se guarda al arrancar y no al abrir el mazo, porque después de importar ya no se sabe qué había antes.

### Servidor, en `cards`
- **`domain/DeckChange`:** qué palabras salieron y cuáles entraron, y cómo se juntan dos cambios.
- **`domain/DeckNotice`:** un aviso: su cambio y si ya se mostró.
- **`application/DeckNoticeWriter`:** prepara el aviso, dentro de la misma transacción que actualiza el mazo.
- **`application/MarkDeckNoticeShownUseCase`** y **`port/DeckNoticeRepository`:** anotan que ya se mostró, y lo que hace falta para guardarlo.
- **`adapter/`:** `DeckNoticeController` y `DeckNoticeResponse` en `in/web`; `DeckNoticeEntity`, `DeckNoticeWordRow`, `DeckNoticeJpa` y `JpaDeckNoticeRepository` en `out/persistence`.
- **`errors/DeckNoticeNotFoundException`**, que hereda de `NotFoundException`.
- Cambian `ImportCardsUseCase`, `CardRepository` (hace falta saber qué palabras estaban a la vista antes de actualizar), `GetDeckUseCase`, `DeckView` y `DeckResponse`.

```
DeckChange(salieron, entraron)
  luego(otro)  salieron = (salieron - otro.entraron) + (otro.salieron - entraron)
               entraron = (entraron - otro.salieron) + (otro.entraron - salieron)

DeckNoticeWriter(cambio)
  si el mazo estaba vacío o el cambio está vacío -> no hace nada
  si el último aviso no se mostró -> cambio = aviso.cambio.luego(cambio); borrar ese aviso
  si el cambio quedó con algo -> guardar un aviso nuevo, sin mostrar
```
- El aviso junto lleva un id nuevo. Así, un pedido atrasado sobre el anterior recibe 404 y no da por visto algo que no se vio.
- Hay como máximo un aviso sin mostrar, y es siempre el último.
- Las palabras van en orden alfabético.

### Pantalla, en `components/`
- **`DeckNotice`:** elige entre el aviso y la línea.
- **`FadingNotice`:** se desvanece a los 8 segundos; no sabe nada del mazo, así que sirve para otros avisos.
- **`LastDeckChange`:** la línea que se abre y se cierra. Es un `<details>` de HTML, que ya funciona con el teclado y anuncia si está abierto.
- **`DeckChangeText`:** arma la frase del cambio.
- Cambian `DeckPage`, `reviewApi` (acepta un 204) e `index.css`. Ninguna librería nueva.

```
DeckPage pide el mazo -> DeckNotice
  shown = false -> FadingNotice, y PUT .../shown apenas aparece
  al irse, o shown = true -> LastDeckChange

FadingNotice
  en pausa (puntero o foco encima) -> no cuenta
  al salir de la pausa -> cuenta desde 0
  cada segundo, si la pestaña está a la vista -> cuenta + 1
  en 8 -> se desvanece 1 s y avisa que terminó; con movimiento reducido, sin ese segundo
```
- **Tocar en el celular:** el navegador lo informa como un puntero que entra y sale, así que reinicia la cuenta. Un toque o un clic no dejan el foco en el aviso, porque lo frenarían para siempre.
- **Volver a pedir el mazo**, por ejemplo al cambiar el límite: si el aviso tiene el mismo id, `DeckPage` conserva el que ya muestra. Si no, llegaría como mostrado y se cortaría antes.
- **Si falla el `PUT`:** no se avisa; el aviso vuelve a salir la próxima vez.
- **Lugar:** debajo del mazo y arriba del límite de nuevas. Puede cambiar con el rediseño.
- **Lectores de pantalla:** el aviso va dentro de un `role="status"` que existe siempre. La línea queda afuera.

### Tests
- **Reglas:** juntar cambios, y una palabra que sale y vuelve.
- **Pasos:** primera carga sin aviso, corregir una palabra, corregir solo una frase y pasar de la muestra a la lista.
- **Con PostgreSQL real:** `notice` en `GET /api/deck` y el `PUT`: 204, repetido y 404.
- **Pantallas, con el tiempo simulado:** 8 segundos, pausa con puntero y con foco, toque, pestaña oculta, movimiento reducido, un solo aviso al recargar, cambiar el límite con el aviso a la vista, `PUT` fallido, 5 y 6 palabras, y la línea con el teclado.
- **Demo:** corregir una palabra, reiniciar, ver que el aviso aparece, se desvanece solo y no vuelve al recargar, y abrir la línea.

## Falta decidir al escribir la spec 003
- Todo el rediseño de las pantallas.
- Desde dónde se cuentan los cambios. La spec 001 no guarda qué cambió en cada arranque, así que "la primera carga" del requisito C ya no se puede reconstruir. Recomendación: contar desde el primer arranque con la 003 instalada, sin avisar lo anterior.
- Si el aviso sigue saliendo solo en la pantalla del mazo cuando existan los siete mazos de la spec 002, y si dice de qué mazo es cada palabra.
