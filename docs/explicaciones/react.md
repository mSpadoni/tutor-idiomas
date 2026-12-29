# React

## Qué es
Es una librería de JavaScript para armar pantallas con componentes: funciones que reciben datos y devuelven lo que se tiene que ver. Cuando los datos cambian, React actualiza la página.

## Para qué la usamos en este proyecto
Dibuja las dos pantallas: el mazo y el repaso. La alternativa era que Spring devolviera el HTML ya armado, pero cada respuesta recargaría la página. No usamos Redux ni otra librería de estado: cada pantalla guarda lo suyo y las reglas están en el servidor.

## Cómo funciona
1. `main.tsx` dibuja la app y React Router elige la pantalla según la dirección: `/` o `/repaso`.
2. `ReviewPage` se dibuja sin datos y muestra "Cargando tus tarjetas…".
3. Un efecto llama a `openReviewSession`, de `services/reviewApi.ts`, el único archivo que usa `fetch`.
4. Al llegar la sesión, `setSession` guarda el dato y React vuelve a dibujar, ahora con la tarjeta.
5. El usuario toca "Bien". `AnswerButtons` no guarda nada: avisa con `onAnswer`, y la pantalla envía la respuesta.
6. Solo si el servidor la confirma se pasa a la tarjeta siguiente. Si falla, queda la misma, con "Reintentar".

## Conceptos
- **Estado (`useState`):** datos que un componente recuerda. Cambiarlos lo vuelve a dibujar.
- **Props:** datos y funciones que un componente recibe de quien lo usa.
- **Efecto (`useEffect`):** código que se ejecuta después de dibujar. Con la lista vacía `[]`, corre solo al entrar.
- **`useRef`:** guarda un valor sin volver a dibujar, o un elemento de la página, por ejemplo para darle el foco.
- **`key`:** identifica un componente. Si cambia, React lo crea de nuevo. `ReviewPage` usa la versión de la sesión, así la misma tarjeta vuelve a tomar el foco después de un fallo.
- **`StrictMode`:** en desarrollo ejecuta los efectos una vez más, para mostrar errores. En la app compilada no.
- **`<title>`:** se escribe en cualquier componente y React lo lleva al encabezado de la página.

## Ejemplo de nuestro código
`frontend/src/pages/ReviewPage.tsx`:
```tsx
useEffect(() => {
  if (hasOpenedSession.current) return
  hasOpenedSession.current = true
  void loadSession()
}, [])
```
`hasOpenedSession` es un `useRef`. Sin ese control, en desarrollo saldrían dos pedidos juntos para crear la sesión.

## Errores comunes
- **Leer el estado justo después de cambiarlo:** todavía tiene el valor viejo. El nuevo está en el dibujo siguiente.
- **Crear el `answerId` en cada envío:** un reintento parecería otra respuesta. Por eso la respuesta completa se guarda en `pendingAnswer` y se reenvía igual.
- **Que se pierda el foco:** si desaparece el botón que lo tenía, quien usa el teclado vuelve al principio. `CardFace` lo lleva al contenido nuevo.

## Preguntas de entrevista
**¿Qué diferencia hay entre `useState` y `useRef`?**
Los dos conservan un valor entre dibujos. Cambiar el estado vuelve a dibujar el componente; cambiar un ref, no. Uso estado para lo que se ve y ref para lo demás.

**¿Por qué las reglas de repaso no están en React?**
Porque el navegador se puede manipular y la sesión se tiene que poder retomar desde otro dispositivo. La pantalla solo envía qué botón se tocó, y el servidor decide el nivel y la fecha.
