---
name: ux-accesibilidad
description: "Usala siempre que diseñes, programes o revises una pantalla, un formulario, un menú, un mensaje o un flujo del frontend, y al escribir la spec de algo que el usuario va a ver. Cubre UX, interfaz, accesibilidad WCAG 2.2 AA y evaluación con las heurísticas de Nielsen."
---
# UX y accesibilidad

El usuario no lee: ojea. Elige la primera opción razonable y prueba en vez de leer instrucciones. Si la interfaz necesita explicación, hay que cambiarla.

## Qué archivo abrir
Leé solo el que necesites:
- Pensar un flujo o escribir una spec: `references/flujos-y-navegacion.md`
- Diseñar o maquetar una pantalla: `references/interfaz.md`
- Escribir HTML, formularios o ARIA: `references/accesibilidad.md`
- Revisar algo ya hecho: `references/evaluacion.md`
- Pantallas del Tutor de Idiomas: `references/tutor-de-idiomas.md`

## Antes de diseñar
1. Escribí el problema: **[usuario] necesita [necesidad] porque [motivo de fondo]**. Si la respuesta es "hacemos una pantalla", todavía no está claro.
2. Definí la acción principal de la pantalla. Es una sola.
3. Listá los estados: cargando, vacío, con datos, error, sin conexión y éxito. El camino feliz es la parte fácil; el resto también se diseña.

## Reglas que siempre se cumplen
- **Celular primero:** 375 px, y lo que más se usa abajo, al alcance del pulgar.
- **HTML correcto antes que ARIA:** `button`, `a`, `label`, `nav`, `main`, `h1` a `h3` en orden.
- **Todo se puede hacer con el teclado** y siempre se ve dónde está el foco. Nunca `outline: none` sin reemplazo.
- **Contraste AA:** 4,5:1 en texto normal; 3:1 en texto grande, bordes de campos e íconos.
- **El color nunca es la única señal:** va con texto, ícono o forma.
- **Áreas para tocar:** 44 × 44 px; 24 × 24 px es el mínimo.
- **Cada campo tiene su `label`.** El placeholder es solo un ejemplo.
- **Los errores dicen qué pasó, dónde y cómo arreglarlo,** y no se pierde lo que el usuario escribió.
- **Cada acción tiene respuesta visible.** Lo que borra o no se puede deshacer se confirma; mejor todavía, se puede deshacer.
- **Patrones conocidos y las mismas palabras** para lo mismo en toda la app.

## Al terminar
Completá esta lista e indicá cómo comprobaste cada punto. Si no pudiste, decilo.
- [ ] La acción principal se entiende sin explicación.
- [ ] Están los estados de carga, vacío, error y sin conexión.
- [ ] Recorrí la pantalla solo con el teclado.
- [ ] El contraste cumple AA y nada depende solo del color.
- [ ] Se ve bien en 375 px y con zoom al 200 %.
- [ ] Los campos y botones tienen nombre para el lector de pantalla.
- [ ] Pasé Lighthouse con el MCP de Chrome DevTools. Un 100 no garantiza que sea accesible.
