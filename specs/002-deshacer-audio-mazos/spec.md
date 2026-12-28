# Spec 002 — Deshacer, audio, tabla de estado y todos los mazos

Estado: borrador

## Contexto y objetivo
Completa el repaso de la spec 001 con lo que el usuario ya usa en Anki: corregir un toque equivocado, escuchar la palabra y la frase, ver el avance por mazo (More Overview Stats) y estudiar todo su vocabulario. Se empieza cuando la spec 001 esté implementada, y usa sus definiciones.

## Usuarios / actores
- Un único usuario, sin login.

## Historias de usuario
- HU-1: Como estudiante quiero deshacer mi última respuesta para corregir un toque equivocado.
- HU-2: Como estudiante quiero escuchar la palabra y la frase para aprender cómo suenan.
- HU-3: Como estudiante quiero ver el estado de cada mazo para saber cuánto avancé y cuánto falta.
- HU-4: Como estudiante quiero tener el vocabulario de mi Anki para no depender de dos apps.

## Definiciones
- **Mazo**: grupo de tarjetas. Son siete y tienen este orden: 1) puestos 1 a 250; 2) 251 a 500; 3) 501 a 1000; 4) 1001 a 1500; 5) 1501 a 2000; 6) resto del vocabulario (2886); 7) entrevistas y trabajo (43). Las palabras gramaticales van en el mazo de su puesto.
- **Límite de repasos**: cuántas pendientes se muestran por día. Es independiente del límite de nuevas, y las repeticiones no cuentan para ninguno.

## Requisitos funcionales (criterios de aceptación en EARS)

### Mazos
- RF-1: EL SISTEMA incluye una tarjeta por cada una de las 4929 palabras o expresiones del Anki del usuario, sin repetidas y cada una en un solo mazo, con el contenido y las reglas de RF-2 y RF-3 de la spec 001.
- RF-2: EL SISTEMA repasa todos los mazos juntos en una sola sesión, con un único límite de nuevas.
- RF-3: EL SISTEMA presenta las nuevas en el orden de los mazos y, en los mazos 1 a 5, de la más frecuente a la menos frecuente. En los mazos 6 y 7 el orden no importa.
- RF-4: EL SISTEMA aplica un límite fijo de 999 repasos por día. SI hay más pendientes, ENTONCES muestra las más antiguas, deja el resto pendiente y lo informa al terminar la sesión.
- RF-15: EL SISTEMA muestra los siete mazos con su nombre y su contador al lado (nuevas, falladas y para repasar de ese mazo), y el contador total de la sesión debajo de la tarjeta. Las nuevas de cada mazo son las que entran en el límite de hoy.

### Deshacer
- RF-5: CUANDO el usuario deshace, EL SISTEMA anula su última respuesta ("Otra vez", "Bien" o "Ya la sé"), devuelve la tarjeta al estado y al lugar en la sesión que tenía antes, y la muestra otra vez para responder.
- RF-6: CUANDO se deshace una respuesta, EL SISTEMA conserva el registro original y agrega otro que indica que fue anulada.
- RF-7: MIENTRAS la sesión no terminó, EL SISTEMA permite deshacer la última respuesta una vez, también después de salir y volver a entrar.
- RF-8: SI la sesión terminó o no hay una respuesta para deshacer, ENTONCES EL SISTEMA muestra la acción deshabilitada.

### Audio
- RF-9: MIENTRAS el audio automático está activado, EL SISTEMA pronuncia la palabra al aparecer la tarjeta y la frase al darla vuelta.
- RF-10: EL SISTEMA trae el audio automático activado, permite apagarlo desde la pantalla de repaso y recuerda la elección.
- RF-11: CUANDO el usuario pide escuchar la palabra o la frase, EL SISTEMA la pronuncia, aunque el audio automático esté apagado.
- RF-12: SI no se puede reproducir el audio, ENTONCES EL SISTEMA lo avisa una sola vez por sesión y permite seguir repasando.

### Tabla de estado
- RF-13: EL SISTEMA muestra, por cada mazo y para el total, la cantidad y el porcentaje de tarjetas nuevas, en aprendizaje (vista 1 a 5) y aprendidas, y cuántas están pendientes hoy.
- RF-14: EL SISTEMA muestra para el total los días que faltan para ver todas las nuevas: las nuevas restantes divididas por el límite de nuevas, redondeado hacia arriba.

## Requisitos no funcionales
- Los mismos de la spec 001.
- Excepción aceptada por el usuario: el audio arranca solo, aunque la guía del proyecto dice lo contrario. Se compensa con la opción para apagarlo.

## Casos límite
- El dispositivo no tiene voz en inglés: se aplica RF-12.
- Se deshace un "Ya la sé" sobre una nueva: vuelve a ser nueva y libera su lugar en el límite.
- Se deshace la primera respuesta del día: la sesión vuelve a la primera tarjeta.

## Fuera de alcance
- Lo mismo que en la spec 001, salvo lo que se agrega acá.
- Elegir un solo mazo para repasar y cambiar el límite de repasos.

## Criterios de finalización
- Todos los RF tienen su test en verde.
- Las 4929 tarjetas cumplen los criterios de contenido de la spec 001.
- Demo en 375 px y en escritorio: deshacer, escuchar, apagar el audio y ver la tabla.

## Dudas abiertas
- [NECESITA ACLARACIÓN] RF-4: ¿una pendiente que quedó fuera por el límite de 999 baja de nivel por atraso?
- [NECESITA ACLARACIÓN] RF-4: ¿"Ya la sé" sobre una pendiente cuenta para los 999 repasos?
- [NECESITA ACLARACIÓN] RF-9: ¿el audio se corta si el usuario responde mientras suena?
- [NECESITA ACLARACIÓN] RF-13: ¿cómo se redondean los porcentajes?
- [NECESITA ACLARACIÓN] RF-13: ¿las pendientes de hoy incluyen las que pasan de 999?
