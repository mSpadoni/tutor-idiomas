# En simple — Spec 001: Repaso de tarjetas

## La spec
Vas a poder estudiar las 250 palabras más usadas del inglés, como en Anki. Entrás, ves el mazo y empezás. Aparece una palabra, la das vuelta y respondés "Otra vez", "Bien" o "Ya la sé". La app decide cuándo vuelve.

Si fallás, la tarjeta reaparece 5 tarjetas después, y la sesión termina cuando acertaste todas. El día empieza a las 6 de la mañana.

**Cuándo vuelve cada tarjeta.** Cada una guarda su espera, en días, y su facilidad, que empieza en 2,5, como en Anki:
- **"Bien":** la espera se multiplica por la facilidad. Si acertás siempre: 1, 3, 8, 20, 50 y 120 días.
- **Máximo:** 120 días. En Anki son 100 años.
- **"Otra vez":** la espera vuelve a 1 día y la facilidad baja 0,20, una sola vez por sesión.
- **"Ya la sé":** la facilidad pasa a 3 y la espera se multiplica por 3, sin un mínimo. Una palabra nueva pasa a aprendida y vuelve en 3 días.
- **Atraso:** si acertás tarde, la próxima espera se acorta un 20 % (de 3 a 7 días) o un 40 % (8 o más), así vuelve antes. Afecta solo a las tarjetas que tocaban en los días que perdiste, y no cambia la facilidad. Es distinto de Anki, que alarga la espera.
- **Facilidad:** baja solo con los fallos y sube solo con "Ya la sé". "Bien" y el atraso no la cambian.

El nivel va aparte de la espera. La primera respuesta pasa la palabra a vista 1, cada "Bien" sube uno, hasta vista 5, y un fallo baja uno. A aprendida se llega solo con "Ya la sé"; si la fallás, pasa a vista 5.

Quedan para la spec 002: deshacer, audio, tabla de estado y los otros mazos. Tampoco hay login: la usás solo vos, en tu PC.

**Para decidir:** nada. La spec, el plan y las tareas están aprobados, también los errores comunes (grupo 7).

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

**Los errores.** Lo común está en `shared/errors/`: tres errores base, uno para "dato no válido" (400), otro para "no existe" (404) y otro para "ahora no se puede" (409). Cada módulo tiene en su `errors/` los suyos, que heredan de una de esas bases y agregan su mensaje. Un solo manejador, en `shared`, atiende a las tres bases, así que un error nuevo ya sale con su código sin tocar nada más.

Un aviso `CardReviewed` con datos imposibles es distinto: es una falla del código, no del usuario. Sigue dando un 500 con un mensaje general.

**Decisiones importantes:**
- Los errores base van en `shared` y los de cada módulo quedan en su módulo. La alternativa era un manejador por módulo, pero todos repetirían el mismo código.
- La sesión se guarda en la base y no en el navegador. Así podés cerrar y seguir donde estabas.
- El atraso se calcula cuando respondés, restando dos fechas, así que no importa si la PC estuvo apagada.
- La facilidad se guarda como número entero (250 es 2,50), para que el redondeo sea siempre exacto.
- La pantalla se hace en TypeScript, que es JavaScript con tipos.

**Riesgos:**
- El atraso y el orden de las tarjetas son lo más fácil de programar mal.
- Sin login, no hay que publicarla todavía.

**Conviene que leas vos:** "Las reglas, en pseudocódigo", porque es el corazón de la app, y "Decisiones técnicas", porque te lo pueden preguntar en una entrevista.

## Las tareas
Son 13. Las dos nuevas son T7.0 y T7.1.

**Primero, la base**
- **T0.0:** el proyecto vacío, que arranca y se conecta a la base. Todavía no hace nada visible.
- **T6.0:** ajustar el aviso que ya existe a las reglas nuevas. Es corta y va después de T0.0, antes de T1.3 y T2.0. Tiene el número 6 porque se agregó después.
- **T7.0:** los tres errores base y el manejador que los convierte en 400, 404 y 409. Va antes de T1.0, que ya usa uno.
- **T7.1:** `CardReviewed` con un solo control de rango, para que se lea fácil que el 0 vale solo antes de responder. Además, rechaza el nivel 0 después de responder, porque toda tarjeta respondida queda por lo menos en vista 1. Lo demás no cambia.

**Después, el servidor**
- **T1.0:** las reglas: niveles, esperas, facilidad, fallos y atraso. Se ve en los tests.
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

**A la vez:** cuando apruebes T0.0, pueden ir en paralelo T6.0, las pantallas y el contenido. Cuando apruebes T6.0, se suman los errores comunes y el historial. El servidor (T1.0 a T1.3) espera a que apruebes los errores comunes. T5.0 va al final.

**La más difícil:** T1.0, por la cantidad de casos. T0.0 es la más larga: junta mucha configuración y es difícil que entre en 30 minutos.

**Lo que tenés que hacer vos:** instalar JDK 25 y Maven antes de T0.0, y probar la app a mano en T5.0.
