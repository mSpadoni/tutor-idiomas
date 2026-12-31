---
name: react-buenas-practicas
description: "Usala siempre que escribas, cambies o revises código del frontend: componentes, hooks, estado, pedidos a la API, tipos o tests de React con TypeScript. Dice cómo escribir el código; el aspecto y el uso de la pantalla están en frontend-design y ux-accesibilidad."
---
# Buenas prácticas de React

El frontend usa React 19, TypeScript, Vite y React Router. No es Next.js: no uses componentes de servidor, `next/*` ni `'use server'`.

## Dónde va cada cosa
- `pages/`: una pantalla por ruta. Une los datos con los componentes.
- `components/`: piezas que reciben datos por props y avisan con funciones `onAlgo`. No piden datos a la API.
- `services/`: los pedidos a la API y sus tipos. Es el único lugar con `fetch`.
- Un hook propio va al lado de la pantalla que lo usa: `pages/useReviewSession.ts`.

## Componentes
- Cada uno hace una sola cosa. Si mezcla pedidos, reglas y pantalla, pasá los pedidos y el estado a un hook propio. La pantalla queda solo con lo que se ve.
- Nunca definas un componente dentro de otro: React lo crea de nuevo en cada render y se pierden su estado y el foco.
- Si un componente junta varias props de sí o no para cambiar de forma, hacé un componente por variante.
- Separá en componentes reutilizables lo que se repite de verdad, no lo que quizás se repita.
- En las listas, `key` es el id del dato, nunca la posición.
- Con números, `{total > 0 && ...}` y no `{total && ...}`: con 0, React muestra un "0" en la pantalla.

## Estado
- No guardes lo que se puede calcular. `isUpToDate` sale del contador: es una constante, no un `useState`.
- El estado va en el componente más bajo que lo necesita. Context, solo para lo que usa toda la app, como el usuario.
- Si el valor nuevo depende del anterior, usá una función: `setCount((current) => current + 1)`.
- Nunca modifiques un objeto o una lista del estado: creá una copia.
- Las reglas de repaso y los niveles los decide el servidor. No los repitas acá.

## useEffect
Sirve para conectarse con algo externo a React: pedir datos al entrar, escuchar el teclado o mover el foco.
- Lo que pasa por un clic o un envío va en la función de ese evento, no en un efecto.
- No lo uses para calcular un dato a partir de otro.
- Si abre algo (un temporizador, un evento), devolvé la función que lo cierra.
- Poné todas las dependencias. Si por eso se repite de más, cambiá el código; no escondas el aviso.

## Pedidos a la API
- Cada pantalla muestra carga, error con "Reintentar", vacío y datos.
- Los pedidos que no dependen uno del otro salen juntos, con `Promise.all`.
- Mientras se guarda, el botón se deshabilita. Si falla, no se pierde lo que el usuario hizo.

## TypeScript
- Sin `any`. Si no sabés qué llega, usá `unknown` y revisalo.
- Evitá `as` y `!`: le dicen a TypeScript que no controle.
- Los tipos de la API se definen una sola vez, en `services/`, iguales a los del backend.
- Valores fijos con `|`: `'AGAIN' | 'GOOD' | 'KNOWN'`, no `string`.

## Rendimiento
Primero, código simple. `memo` y `useMemo`, solo si hay una lentitud comprobada. `useCallback`, además, cuando un efecto depende de esa función.

## Tests
- Probá lo que el usuario ve y hace: buscá por rol o por texto (`getByRole`) y usá `userEvent`. No revises el estado interno.
- Simulá la API con `test/fakeApi.ts`, no los componentes.
- Cada pantalla prueba el camino correcto, el error y el reintento.

## Antes de terminar
- [ ] `npm --prefix frontend run lint`, `npm --prefix frontend run build` y `npm --prefix frontend test` pasan, sin avisos.
- [ ] No agregaste ningún `eslint-disable`. Si hace falta uno, preguntá.
- [ ] No agregaste librerías sin preguntar.

Parte de estas reglas se basa en las skills de React de Vercel (`vercel-labs/agent-skills`, licencia MIT).
