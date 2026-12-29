// Servidor simulado para los tests: reemplaza `fetch` y anota cada pedido.
import { vi } from 'vitest'

// `type` describe la forma de un dato. TypeScript la controla al compilar.
// `?` marca un campo que se puede omitir, `|` separa los valores posibles y
// `unknown` es un dato de forma desconocida.
export type FakeReply = { status?: number; body: unknown } | 'network-error'

export type RecordedRequest = { route: string; body: unknown }

// Responde cada ruta con su lista de respuestas, en orden. La última se repite.
// `Record<string, X>` es un objeto con claves de texto y valores de tipo X.
export function installFakeApi(
  replies: Record<string, (FakeReply | Promise<FakeReply>)[]>,
): RecordedRequest[] {
  const requests: RecordedRequest[] = []

  // `vi.stubGlobal` cambia una función global mientras dura el test.
  vi.stubGlobal('fetch', async (path: string, options: RequestInit = {}) => {
    const route = `${options.method ?? 'GET'} ${path}`
    const timesAskedBefore = requests.filter((request) => request.route === route).length
    requests.push({
      route,
      body: options.body ? JSON.parse(String(options.body)) : undefined,
    })

    const routeReplies = replies[route]
    if (!routeReplies) throw new Error(`El test no preparó una respuesta para ${route}`)
    const reply = await routeReplies[Math.min(timesAskedBefore, routeReplies.length - 1)]

    // `fetch` falla con un TypeError cuando no hay conexión.
    if (reply === 'network-error') throw new TypeError('Failed to fetch')
    return new Response(JSON.stringify(reply.body), { status: reply.status ?? 200 })
  })

  return requests
}
