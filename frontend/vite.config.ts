// Configuración de Vite, que sirve la app mientras se programa y la compila,
// y de Vitest, que ejecuta los tests con esta misma configuración.
import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'
import { mockApi } from './dev/mockApi.ts'

export default defineConfig(({ mode }) => ({
  // Con `npm run dev:mock`, la API la responde un servidor simulado.
  plugins: [react(), mode === 'mock' && mockApi()],
  server: {
    // Solo se abre desde esta PC, porque todavía no hay login.
    host: '127.0.0.1',
    // Proxy: Vite recibe los pedidos a `/api`, se los pasa al servidor de Java y
    // devuelve su respuesta. Con `dev:mock` no llegan acá: los responde mockApi.
    proxy: { '/api': 'http://127.0.0.1:8080' },
  },
  test: {
    // jsdom imita el navegador dentro de Node, para poder dibujar componentes.
    environment: 'jsdom',
    setupFiles: './src/test/setup.ts',
  },
}))
