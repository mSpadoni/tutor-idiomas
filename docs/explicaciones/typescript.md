# TypeScript

## Qué es
Es JavaScript con tipos: se declara qué forma tiene cada dato y un programa, `tsc`, avisa los errores antes de ejecutar. Los tipos se borran al compilar; el navegador recibe JavaScript común.

## Para qué la usamos en este proyecto
La pantalla depende de los datos que manda el servidor. Si usa un campo que no está en el tipo, el editor lo marca y `run build` falla. La alternativa era JavaScript solo, donde ese error aparece recién al usar la pantalla.

## Cómo funciona
1. `services/reviewApi.ts` declara la forma de cada respuesta: `Deck`, `Card`, `ReviewSession`.
2. Las pantallas y los componentes importan esos tipos.
3. El editor los revisa mientras se escribe, y `tsc --noEmit`, dentro de `run build`, revisa el proyecto entero sin generar archivos.
4. Vite quita los tipos y entrega el JavaScript.

## Conceptos
- **`type`:** le pone nombre a la forma de un dato.
- **Unión (`|`):** uno entre varios. `'AGAIN' | 'GOOD' | 'KNOWN'` no acepta otro texto, y `Card | null` obliga a comprobar que haya tarjeta.
- **Genérico (`<T>`):** un tipo que elige quien llama. `useState<Deck | null>(null)` guarda un mazo o null.
- **`unknown`:** dato de forma desconocida. Hay que comprobar qué es antes de usarlo, al revés que `any`, que acepta todo.
- **`Record<Clave, Valor>` y `Omit<Tipo, 'campo'>`:** un objeto con esas claves, y una copia de un tipo sin un campo.
- **`import type`:** importa solo el tipo. No queda nada en el JavaScript final.
- **`strict`:** en `tsconfig.json`, activa los controles más exigentes, como el de los null.

## Ejemplo de nuestro código
`frontend/src/components/AnswerButtons.tsx`:
```ts
export const ANSWER_LABELS: Record<AnswerType, string> = {
  AGAIN: 'Otra vez',
  GOOD: 'Bien',
  KNOWN: 'Ya la sé',
}
```
Si mañana se agrega otra respuesta a `AnswerType`, esto no compila hasta escribir su texto.

## Errores comunes
- **Creer que los tipos revisan lo que llega del servidor:** no existen al ejecutar. `request<Deck>` confía en que el JSON tenga esa forma. Si cambia la API, hay que cambiar el tipo a mano.
- **Usar `!` para callar un error:** `getElementById('root')!` le asegura a TypeScript que el elemento existe. Si no es verdad, falla al ejecutar.

## Preguntas de entrevista
**¿Qué ventaja te dio TypeScript?**
Los datos de la API están descritos en un solo archivo. Si cambio un campo, el compilador me muestra todos los lugares que lo usan.

**¿Qué diferencia hay entre `any` y `unknown`?**
Los dos aceptan cualquier valor. `any` apaga los controles; `unknown` obliga a comprobar el tipo antes de usarlo. Lo uso para los errores que atrapa un `catch`.
