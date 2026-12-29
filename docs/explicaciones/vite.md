# Vite

## Qué es
Es la herramienta que sirve el frontend mientras se programa y lo compila para publicarlo. Convierte TypeScript y JSX en JavaScript que entiende el navegador.

## Para qué la usamos en este proyecto
Con `npm --prefix frontend run dev` se ve cada cambio al guardar, sin recargar a mano. Además pasa los pedidos de la pantalla al servidor de Java. La alternativa era Next.js, que suma un servidor de Node; no hace falta, porque el servidor ya es Spring Boot.

## Cómo funciona
En desarrollo hay dos servidores: Vite, en el puerto 5173, y Spring Boot, en el 8080.
1. El navegador abre `http://127.0.0.1:5173` y Vite le entrega la pantalla.
2. La pantalla pide `/api/deck`, sin dirección ni puerto, así que el pedido va a Vite.
3. La ruta empieza con `/api`: Vite se la pasa a `http://127.0.0.1:8080/api/deck`.
4. Spring responde y Vite devuelve esa respuesta al navegador.

`npm --prefix frontend run build` es otro camino: primero `tsc` revisa los tipos y después Vite deja los archivos finales en `frontend/dist/`.

## Conceptos
- **Proxy:** servidor intermedio que recibe un pedido y se lo pasa a otro. En Express se hace con `http-proxy-middleware`.
- **Origen:** protocolo, dirección y puerto. Un navegador no deja leer la respuesta de otro origen si ese servidor no lo permite; esa regla se llama CORS. Con el proxy, para el navegador todo viene del 5173 y no hay que configurar CORS en Spring.
- **Plugin:** función que le agrega algo a Vite. Usamos el de React y `mockApi`, propio.
- **Modo:** nombre que cambia la configuración. `dev:mock` usa el modo `mock`, en el que `mockApi` responde los pedidos con datos inventados y no hace falta el servidor de Java.
- **`host: '127.0.0.1'`:** la pantalla se abre solo desde esta PC, porque todavía no hay login.

## Ejemplo de nuestro código
`frontend/vite.config.ts`:
```ts
server: {
  host: '127.0.0.1',
  proxy: { '/api': 'http://127.0.0.1:8080' },
},
```

## Errores comunes
- **"El servidor respondió con un error (502)" al cargar el mazo:** suele ser que el servidor de Java está apagado. Vite no puede pasarle el pedido y responde ese 502.
- **Contar con el proxy en la app publicada:** funciona solo con el servidor de desarrollo. Al publicar, otro servidor tiene que entregar la pantalla y pasar `/api`.
- **Suponer que Vite revisa los tipos:** solo los quita. Un error de tipos se ve en el editor o con `run build`.

## Preguntas de entrevista
**¿Cómo se comunican tu frontend y tu backend en desarrollo?**
La pantalla pide rutas relativas, como `/api/deck`. El servidor de Vite las reenvía a Spring Boot, así el navegador ve un solo origen y no necesito abrir CORS.

**¿Qué diferencia hay entre `vite` y `vite build`?**
`vite` levanta un servidor para programar y actualiza cada cambio. `vite build` genera los archivos estáticos para publicar.
