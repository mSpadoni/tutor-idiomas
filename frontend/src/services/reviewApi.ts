// Los pedidos al servidor y la forma de sus datos. Es el único archivo que usa
// `fetch`: si cambia la API, se cambia acá.

// `type` describe la forma de un dato. Al compilar, TypeScript avisa si una
// pantalla usa un campo que no existe. `|` separa los valores posibles.
export type CounterGroup = 'NEW' | 'FAILED' | 'REVIEW'
export type AnswerType = 'AGAIN' | 'GOOD' | 'KNOWN'

export type Counter = { newCards: number; failed: number; toReview: number }

// Las fechas llegan como texto, por ejemplo "2026-12-29".
export type Deck = {
  name: string
  counter: Counter
  inProgress: boolean
  nextReviewOn: string | null
}

export type Card = {
  id: number
  word: string
  ipa: string
  meaning: string
  exampleEn: string
  exampleEs: string
  canMarkKnown: boolean
}

// Una sesión terminada no tiene tarjeta actual: `card` y `group` son null.
export type ReviewSession = {
  id: number
  version: number
  finished: boolean
  group: CounterGroup | null
  card: Card | null
  counter: Counter
  reviewedCount: number
  nextReviewOn: string | null
}

// `answerId` identifica la respuesta: si llega dos veces, se registra una sola.
export type Answer = {
  answerId: string
  version: number
  cardId: number
  type: AnswerType
}

export type StudySettings = { newCardsPerDay: number }

// Tiempo máximo de un pedido: sin esto, la pantalla podría esperar para siempre.
const REQUEST_TIMEOUT_MS = 10_000

// Error que respondió el servidor, con su código (400, 404 o 409) y su explicación.
export class ApiError extends Error {
  // `readonly` impide cambiar el dato después de crearlo.
  readonly status: number

  constructor(status: number, detail: string) {
    super(detail)
    this.name = 'ApiError'
    this.status = status
  }
}

// Hace un pedido y devuelve su JSON, o lanza un error si no salió bien.
// `<T>` es un tipo que elige quien llama: dice qué forma tiene la respuesta.
async function request<T>(path: string, method = 'GET', body?: unknown): Promise<T> {
  const response = await fetch(path, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined,
    signal: AbortSignal.timeout(REQUEST_TIMEOUT_MS),
  })

  // `fetch` no falla con un 400 o un 500: hay que revisarlo a mano.
  if (!response.ok) throw await readApiError(response)
  return response.json()
}

// Saca la explicación de un ProblemDetail, el JSON de error del servidor.
async function readApiError(response: Response): Promise<ApiError> {
  // Si el error no trae JSON (por ejemplo, el de un proxy), queda en null.
  const problem = await response.json().catch(() => null)
  const detail = problem?.detail ?? `El servidor respondió con un error (${response.status}).`
  return new ApiError(response.status, detail)
}

// Devuelve un mensaje para mostrar. `unknown` obliga a revisar qué error es.
export function getErrorDetail(error: unknown): string {
  return error instanceof ApiError
    ? error.message
    : 'No hay respuesta del servidor. Revisá la conexión y probá de nuevo.'
}

// Pide los datos del mazo para la pantalla inicial.
export function fetchDeck(): Promise<Deck> {
  return request('/api/deck')
}

// Pide cuántas tarjetas nuevas se ven por día.
export function fetchStudySettings(): Promise<StudySettings> {
  return request('/api/settings/new-cards-limit')
}

// Guarda cuántas tarjetas nuevas se ven por día.
export function saveNewCardsLimit(newCardsPerDay: number): Promise<StudySettings> {
  return request('/api/settings/new-cards-limit', 'PUT', { newCardsPerDay })
}

// Empieza la sesión de hoy o sigue la que está abierta.
export function openReviewSession(): Promise<ReviewSession> {
  return request('/api/review-sessions', 'POST')
}

// Envía una respuesta y recibe la sesión con la tarjeta siguiente.
export function sendAnswer(sessionId: number, answer: Answer): Promise<ReviewSession> {
  return request(`/api/review-sessions/${sessionId}/answers`, 'POST', answer)
}
