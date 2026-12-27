# Accesibilidad: WCAG 2.2, nivel AA

Sirve para personas con una discapacidad permanente, pero también para quien está al sol, con una mano ocupada, en el colectivo o cansado. Se piensa desde el principio: corregirla al final cuesta mucho más.

Cuatro principios: **perceptible, operable, comprensible y robusto**. El objetivo es cumplir todos los criterios A y AA.

## Estructura
- `header`, `nav`, `main` y `footer`. Un `h1` por página y sin saltar niveles.
- `<html lang="es">`, y `lang="en"` en cada parte en otro idioma, para que el lector la pronuncie bien (3.1.2).
- Cada página tiene su `title`.
- Los links dicen a dónde van: "Ver mi progreso", no "Clic aquí".
- Imágenes con `alt` que cuente lo que aportan. Si son decorativas, `alt=""`.

## Teclado y foco
- Tab, Enter, Espacio, flechas y Escape alcanzan para todo. El foco nunca queda atrapado.
- El orden del foco sigue el orden visual.
- Foco visible y no tapado por barras fijas (2.4.7 y 2.4.11):
```css
:focus-visible {
  outline: 3px solid var(--focus);
  outline-offset: 2px;
}
```
- Al abrir un diálogo, el foco entra; al cerrarlo, vuelve al botón que lo abrió.
- Lo que se arrastra tiene otra forma de hacerse (2.5.7).

## Contraste y tamaño
- 4,5:1 en texto normal. 3:1 en texto grande (24 px, o 18,5 px en negrita), bordes de campos, íconos y foco.
- Área para tocar de 24 × 24 px como mínimo (2.5.8). Los links dentro de un texto son la excepción.
- Con zoom al 200 % no se pierde nada, y en 320 px no hay scroll horizontal.

## Formularios
```html
<label for="email">Correo</label>
<input id="email" type="email" autocomplete="email"
  aria-invalid="true" aria-describedby="email-error">
<p id="email-error" role="alert">
  Falta el @. Ejemplo: ana@mail.com
</p>
```
- El placeholder no reemplaza al `label`: desaparece al escribir.
- El error va al lado del campo, con texto y no solo en rojo.
- No pidas dos veces el mismo dato en un proceso (3.3.7).
- El login permite pegar la contraseña y usar un gestor (3.3.8).

## ARIA
- Si existe un elemento HTML que hace lo mismo, usalo. ARIA es la última opción.
- Botón con solo un ícono: `aria-label="Mostrar contraseña"`.
- Lo que se despliega: `aria-expanded` y `aria-controls`, actualizados al abrir y cerrar.
- Avisos que aparecen solos: `role="status"`. Para errores urgentes, `role="alert"`.

## Atención y comprensión
- Frases cortas y palabras comunes. Ninguna tecnología compensa un diseño confuso.
- Navegación y ayuda siempre en el mismo lugar.
- Nada parpadea más de 3 veces por segundo. Sin reproducción automática.
- Respetá `prefers-reduced-motion`.
- Sin límites de tiempo, o con opción de extenderlos.

## Audio y video
- Video con subtítulos y audio con su texto.
- Ningún aviso es solo sonoro. La voz nunca es la única forma de hacer algo.
