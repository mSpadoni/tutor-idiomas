# En simple — Spec 001: Repaso de tarjetas

## La spec
Vas a poder estudiar las 250 palabras más usadas del inglés, como en Anki. Entrás, ves el mazo y empezás. Aparece una palabra, la das vuelta y respondés "Otra vez", "Bien" o "Ya la sé". La app decide cuándo vuelve.

Si fallás, la tarjeta reaparece 5 tarjetas después, y la sesión termina cuando acertaste todas. Si dejás pasar los días sin repasar, las palabras bajan de nivel solas. El día empieza a las 6 de la mañana.

Quedan para la spec 002: deshacer, audio, tabla de estado y los otros mazos. Tampoco hay login: la usás solo vos, en tu PC.

**Para decidir:** nada, ya está aprobada.

## El plan
Hay tres piezas. La **pantalla** (React) muestra la tarjeta y avisa qué botón tocaste. El **servidor** (Spring Boot) decide el nivel y la próxima fecha. La **base de datos** (PostgreSQL) guarda todo.

Dentro del servidor hay dos módulos. `cards` tiene las tarjetas y las reglas. `progress` guarda el historial.

Cuando tocás "Bien" en "house":
1. La pantalla le manda al servidor qué tarjeta era y qué respondiste.
2. `cards` busca la tarjeta, aplica la regla y calcula la fecha nueva.
3. Guarda el cambio y elige la tarjeta que sigue.
4. Avisa "se repasó house". `progress` escucha ese aviso y agrega una línea al historial.
5. La pantalla muestra la tarjeta siguiente.

Las reglas están en una carpeta aparte, sin nada de Spring ni de la base. Por eso se prueban en milisegundos y las podés leer sin conocer el framework.

Las tarjetas se escriben en un archivo que no se sube a GitHub. Al arrancar, la app lo lee y las copia a la base.

**Decisiones importantes:**
- La sesión se guarda en la base y no en el navegador. Así podés cerrar y seguir donde estabas.
- Las bajas por atraso se calculan cuando entrás, así que no importa si la PC estuvo apagada.
- La pantalla se hace en TypeScript, que es JavaScript con tipos.

**Riesgos:**
- El atraso y el orden de las tarjetas son lo más fácil de programar mal.
- Sin login, no hay que publicarla todavía.

**Conviene que leas vos:** "Las reglas, en pseudocódigo", porque es el corazón de la app, y "Decisiones técnicas", porque te lo pueden preguntar en una entrevista.

## Las tareas
Son 10.

**Primero, la base**
- **T0.0:** el proyecto vacío, que arranca y se conecta a la base. Todavía no hace nada visible.

**Después, el servidor**
- **T1.0:** las reglas: niveles, fechas, fallos y atraso. Se ve en los tests.
- **T1.1:** las tablas y la carga de las tarjetas, con 10 de muestra.
- **T1.2:** ver el mazo, empezar o retomar el repaso y cambiar las nuevas por día.
- **T1.3:** responder una tarjeta. Al terminarla, el servidor está completo.
- **T2.0:** el historial.

**Las pantallas**
- **T3.0:** la del mazo, con datos simulados.
- **T3.1:** la del repaso, con los tres botones.

**El contenido y el cierre**
- **T4.0:** escribir las 250 tarjetas, con frases propias.
- **T5.0:** conectar todo y probarlo. Recién acá estudiás de verdad.

**A la vez:** cuando termine T0.0, se puede avanzar en paralelo con el servidor, el historial, las pantallas y el contenido.

**La más difícil:** T1.0, por la cantidad de casos. T0.0 es la más larga: junta mucha configuración y es difícil que entre en 30 minutos.

**Lo que tenés que hacer vos:** instalar JDK 25 y Maven antes de T0.0, y probar la app a mano en T5.0.
