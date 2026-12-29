# Vitest

## Qué es
Es la herramienta que ejecuta los tests del frontend. Se usa casi igual que Jest y aprovecha la configuración de Vite.

## Para qué la usamos en este proyecto
Comprueba las pantallas sin abrir un navegador ni encender el servidor. La alternativa era Jest, pero habría que configurarle aparte TypeScript y JSX, que Vite ya resuelve. Para dibujar y usar los componentes se suma Testing Library.

## Cómo funciona
1. `npm --prefix frontend test` ejecuta `vitest run`, que lee `vite.config.ts` y busca los archivos `*.test.ts` y `*.test.tsx`.
2. Antes de cada archivo ejecuta `src/test/setup.ts`, que agrega comprobaciones y la limpieza entre tests.
3. El test llama a `installFakeApi`, que reemplaza `fetch` por respuestas preparadas y anota cada pedido.
4. `render` dibuja el componente en jsdom y `userEvent` escribe y toca como una persona.
5. `expect` comprueba lo que se ve y lo que se envió.

## Conceptos
- **jsdom:** imita la página del navegador dentro de Node. No calcula tamaños ni posiciones, así que el diseño se prueba en un navegador.
- **`getBy`, `findBy` y `queryBy`:** el primero busca en ese instante y falla si no está; el segundo espera a que aparezca; el tercero devuelve null, para comprobar que algo no está.
- **`ByRole`:** busca por función y nombre, como un lector de pantalla. Si un botón no tiene nombre, el test no lo encuentra.
- **`vi.fn()`:** función que anota con qué datos la llamaron.
- **`vi.stubGlobal`:** reemplaza algo global, como `fetch`. `vi.unstubAllGlobals` lo devuelve.
- **`test.each`:** repite un test con varios valores.

## Ejemplo de nuestro código
`frontend/src/components/NewLimitForm.test.tsx`:
```tsx
test.each(['', '0', '1000', '2.5', '-3', 'veinte'])('rechaza el límite "%s"', async (text) => {
  const requests = installFakeApi({})
  render(<NewLimitForm savedLimit={20} onSaved={vi.fn()} />)

  await submitLimit(text)
  // ...
  expect(requests).toHaveLength(0)
})
```
Son seis tests. La última línea comprueba que un valor no válido no llega al servidor.

## Errores comunes
- **Buscar con `getBy` algo que llega del servidor:** todavía no está dibujado y falla. Se usa `await screen.findBy...`.
- **Confiar en que revisa los tipos:** Vitest ejecuta el test aunque haya un error de tipos. Lo encuentra `run build`.
- **Suponer que prueba la conexión real:** las respuestas son inventadas. Que el servidor responda así lo comprueban los tests del backend.

## Preguntas de entrevista
**¿Cómo probás una pantalla que depende de una API?**
Reemplazo `fetch` por respuestas preparadas y uso la pantalla como el usuario. Así puedo probar también lo difícil de provocar, como un corte de conexión o un servidor que tarda.

**¿Por qué buscás por rol y no por clase de CSS?**
Porque la clase es un detalle interno que puede cambiar. El rol y el nombre son lo que percibe el usuario, y de paso comprueban la accesibilidad.
