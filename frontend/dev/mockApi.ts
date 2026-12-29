// Servidor simulado para ver las pantallas antes de que exista el verdadero.
// Se usa solo con `npm run dev:mock` y no entra en la app compilada. Imita la
// forma de la API, no las reglas: los datos viven en memoria y son inventados.
import type { Connect, Plugin } from 'vite'
import type { Answer, Card, CounterGroup, Deck, ReviewSession } from '../src/services/reviewApi'

// `type` describe la forma de un dato. `Omit` copia un tipo sin uno de sus campos.
type QueuedCard = Omit<Card, 'canMarkKnown'> & { group: CounterGroup }

const NEXT_REVIEW_ON = '2026-12-29'

const cards: QueuedCard[] = [
  { id: 1, group: 'REVIEW', word: 'lamp', ipa: '/læmp/', meaning: 'lámpara', exampleEn: 'The lamp is next to my bed.', exampleEs: 'La lámpara está al lado de mi cama.' },
  { id: 2, group: 'NEW', word: 'spoon', ipa: '/spuːn/', meaning: 'cuchara', exampleEn: 'I need a clean spoon.', exampleEs: 'Necesito una cuchara limpia.' },
  { id: 3, group: 'REVIEW', word: 'cloud', ipa: '/klaʊd/', meaning: 'nube', exampleEn: 'That cloud looks like a rabbit.', exampleEs: 'Esa nube parece un conejo.' },
  { id: 4, group: 'NEW', word: 'whisper', ipa: '/ˈwɪspər/', meaning: 'susurrar', exampleEn: 'They whisper so the baby can keep sleeping.', exampleEs: 'Susurran para que el bebé pueda seguir durmiendo.' },
]

let queue = [...cards]
let version = 1
let isStarted = false
let reviewedCount = 0
let newCardsPerDay = 20
let lastAnswerId = ''

// Cuenta las tarjetas que faltan en cada grupo.
function countCards() {
  const count = (group: CounterGroup) => queue.filter((card) => card.group === group).length
  return { newCards: count('NEW'), failed: count('FAILED'), toReview: count('REVIEW') }
}

// Arma la sesión como la describe la API.
function buildSession(): ReviewSession {
  const current = queue.at(0)
  return {
    id: 1,
    version,
    finished: !current,
    group: current?.group ?? null,
    card: current ? { ...current, canMarkKnown: current.group !== 'FAILED' } : null,
    counter: countCards(),
    reviewedCount,
    nextReviewOn: NEXT_REVIEW_ON,
  }
}

// Arma los datos del mazo como los describe la API.
function buildDeck(): Deck {
  return {
    name: 'Mazo de prueba',
    counter: countCards(),
    inProgress: isStarted && queue.length > 0,
    nextReviewOn: NEXT_REVIEW_ON,
  }
}

// Saca la tarjeta respondida o, si falló, la pone 5 lugares después.
function applyAnswer(answer: Answer) {
  const [current, ...others] = queue
  queue = others
  if (answer.type === 'AGAIN') queue.splice(5, 0, { ...current, group: 'FAILED' })
  else reviewedCount += 1
  version += 1
  lastAnswerId = answer.answerId
}

// Elige qué responder a cada pedido: el código y el cuerpo. `unknown` es un dato
// de forma desconocida, porque cada ruta devuelve algo distinto.
function handleRequest(route: string, body: string): [number, unknown] {
  switch (route) {
    case 'GET /api/deck':
      return [200, buildDeck()]
    case 'GET /api/settings/new-cards-limit':
      return [200, { newCardsPerDay }]
    case 'PUT /api/settings/new-cards-limit':
      newCardsPerDay = JSON.parse(body).newCardsPerDay
      return [200, { newCardsPerDay }]
    case 'POST /api/review-sessions':
      isStarted = true
      return [200, buildSession()]
    case 'POST /api/review-sessions/1/answers': {
      const answer: Answer = JSON.parse(body)
      if (answer.answerId === lastAnswerId) return [200, buildSession()]
      if (answer.version !== version) {
        return [409, { status: 409, title: 'Conflicto', detail: 'El repaso cambió en otro lugar. Esta es la tarjeta actual.' }]
      }
      applyAnswer(answer)
      return [200, buildSession()]
    }
    default:
      return [404, { status: 404, title: 'No encontrado', detail: 'Esa dirección no existe.' }]
  }
}

// Atiende los pedidos a `/api` y deja pasar los demás, como un middleware de Express.
const answerApiRequest: Connect.NextHandleFunction = (request, response, next) => {
  if (!request.url?.startsWith('/api')) return next()
  let body = ''
  request.on('data', (chunk) => (body += chunk))
  request.on('end', () => {
    const [status, reply] = handleRequest(`${request.method} ${request.url}`, body)
    response.statusCode = status
    response.setHeader('Content-Type', 'application/json')
    response.end(JSON.stringify(reply))
  })
}

// Un plugin de Vite: agrega lo de arriba a su servidor de desarrollo.
export function mockApi(): Plugin {
  return {
    name: 'mock-api',
    configureServer(server) {
      server.middlewares.use(answerApiRequest)
    },
  }
}
