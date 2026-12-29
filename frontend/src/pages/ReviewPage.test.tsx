import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { expect, test } from 'vitest'
import { installFakeApi, type FakeReply } from '../test/fakeApi'
import { ReviewPage } from './ReviewPage'

const OPEN_ROUTE = 'POST /api/review-sessions'
const ANSWER_ROUTE = 'POST /api/review-sessions/7/answers'

const lampCard = {
  id: 1,
  word: 'lamp',
  ipa: '/læmp/',
  meaning: 'lámpara',
  exampleEn: 'The lamp is next to my bed.',
  exampleEs: 'La lámpara está al lado de mi cama.',
  canMarkKnown: true,
}
const spoonCard = {
  id: 2,
  word: 'spoon',
  ipa: '/spuːn/',
  meaning: 'cuchara',
  exampleEn: 'I need a clean spoon.',
  exampleEs: 'Necesito una cuchara limpia.',
  canMarkKnown: true,
}
const lampSession = {
  id: 7,
  version: 1,
  finished: false,
  group: 'NEW',
  card: lampCard,
  counter: { newCards: 1, failed: 0, toReview: 1 },
  reviewedCount: 0,
  nextReviewOn: '2026-12-29',
}
const spoonSession = {
  ...lampSession,
  version: 2,
  group: 'REVIEW',
  card: spoonCard,
  counter: { newCards: 0, failed: 0, toReview: 1 },
  reviewedCount: 1,
}
const finishedSession = {
  ...lampSession,
  version: 3,
  finished: true,
  group: null,
  card: null,
  counter: { newCards: 0, failed: 0, toReview: 0 },
  reviewedCount: 2,
}

// Dibuja la pantalla de repaso y devuelve lo necesario para cerrarla.
// `MemoryRouter` da las rutas sin un navegador verdadero.
function renderReviewPage() {
  return render(
    <MemoryRouter>
      <ReviewPage />
    </MemoryRouter>,
  )
}

// Espera a que cargue la tarjeta y la da vuelta.
async function flipCard() {
  // `userEvent` toca como una persona. `findBy` espera a que aparezca; `getBy`
  // lo busca en ese instante. `ByRole` busca por función y por nombre.
  await userEvent.click(await screen.findByRole('button', { name: 'Mostrar respuesta' }))
}

// Comprueba que el frente muestra solo la palabra, el contador y la acción para
// darla vuelta: ni la respuesta ni los tres botones.
test('el frente no muestra la respuesta ni deja responder', async () => {
  installFakeApi({ [OPEN_ROUTE]: [{ body: lampSession }] })
  renderReviewPage()

  // Al lector de pantalla, `lang` le dice el idioma y `aria-current`, cuál es el
  // grupo actual.
  expect(await screen.findByRole('heading', { name: 'lamp' })).toHaveAttribute('lang', 'en')
  expect(screen.getAllByRole('listitem')[0]).toHaveAttribute('aria-current', 'true')
  // `queryBy` devuelve null si no lo encuentra, en vez de fallar: sirve para
  // comprobar que algo no está.
  expect(screen.queryByText('lámpara')).not.toBeInTheDocument()
  // El único botón de la pantalla es el de darla vuelta.
  expect(screen.getAllByRole('button').map((button) => button.textContent)).toEqual([
    'Mostrar respuesta',
  ])
})

// Comprueba que el dorso muestra todos los datos y los botones en su orden.
test('al darla vuelta muestra la respuesta y los tres botones', async () => {
  installFakeApi({ [OPEN_ROUTE]: [{ body: lampSession }] })
  renderReviewPage()
  await flipCard()

  expect(screen.getByRole('heading', { name: 'lamp' })).toBeVisible()
  expect(screen.getByText('/læmp/')).toHaveAttribute('lang', 'en')
  expect(screen.getByText('lámpara')).toBeVisible()
  expect(screen.getByText('The lamp is next to my bed.')).toHaveAttribute('lang', 'en')
  expect(screen.getByText('La lámpara está al lado de mi cama.')).toBeVisible()
  expect(screen.getAllByRole('button').map((button) => button.textContent)).toEqual([
    'Otra vez',
    'Bien',
    'Ya la sé',
  ])
})

// Comprueba que "Ya la sé" no se puede usar con un fallo sin recuperar.
test('deshabilita "Ya la sé" si la tarjeta tiene un fallo sin recuperar', async () => {
  installFakeApi({
    [OPEN_ROUTE]: [{ body: { ...lampSession, card: { ...lampCard, canMarkKnown: false } } }],
  })
  renderReviewPage()
  await flipCard()

  expect(screen.getByRole('button', { name: 'Ya la sé' })).toBeDisabled()
  expect(screen.getByRole('button', { name: 'Otra vez' })).toBeEnabled()
  expect(screen.getByRole('button', { name: 'Bien' })).toBeEnabled()
})

// Comprueba que cada botón envía su tipo y que se pasa a la tarjeta siguiente,
// de frente y con el contador actualizado. `test.each` repite el test por fila.
test.each([
  ['Otra vez', 'AGAIN'],
  ['Bien', 'GOOD'],
  ['Ya la sé', 'KNOWN'],
])('"%s" envía %s y pasa a la siguiente', async (label, type) => {
  const requests = installFakeApi({
    [OPEN_ROUTE]: [{ body: lampSession }],
    [ANSWER_ROUTE]: [{ body: spoonSession }],
  })
  renderReviewPage()
  await flipCard()
  await userEvent.click(screen.getByRole('button', { name: label }))

  expect(await screen.findByRole('heading', { name: 'spoon' })).toBeVisible()
  expect(screen.queryByText('cuchara')).not.toBeInTheDocument()
  expect(screen.getAllByRole('listitem')[0]).toHaveTextContent(/Nuevas\s*0/)
  expect(requests[1].body).toEqual({
    // `expect.any(String)` acepta cualquier texto: el identificador es al azar.
    answerId: expect.any(String),
    version: 1,
    cardId: 1,
    type,
  })
})

// Comprueba que, mientras se guarda, otro toque no envía una segunda respuesta.
test('no deja responder dos veces mientras guarda', async () => {
  // Una promesa que se resuelve a mano: imita un servidor que tarda.
  const { promise: slowReply, resolve } = Promise.withResolvers<FakeReply>()
  const requests = installFakeApi({
    [OPEN_ROUTE]: [{ body: lampSession }],
    [ANSWER_ROUTE]: [slowReply],
  })
  renderReviewPage()
  await flipCard()
  await userEvent.dblClick(screen.getByRole('button', { name: 'Bien' }))

  expect(screen.getByRole('button', { name: 'Bien' })).toBeDisabled()
  expect(requests).toHaveLength(2)

  resolve({ body: spoonSession })
  expect(await screen.findByRole('heading', { name: 'spoon' })).toBeVisible()
})

// Comprueba que un error al guardar no pasa de tarjeta y que "Reintentar" envía
// la misma respuesta, con el mismo identificador.
test('si no puede guardar, avisa y reintenta con el mismo answerId', async () => {
  const requests = installFakeApi({
    [OPEN_ROUTE]: [{ body: lampSession }],
    [ANSWER_ROUTE]: ['network-error', { body: spoonSession }],
  })
  renderReviewPage()
  await flipCard()
  await userEvent.click(screen.getByRole('button', { name: 'Bien' }))

  expect(await screen.findByRole('alert')).toHaveTextContent('No se pudo guardar “Bien”.')
  expect(screen.getByRole('heading', { name: 'lamp' })).toBeVisible()

  await userEvent.click(screen.getByRole('button', { name: 'Reintentar' }))

  expect(await screen.findByRole('heading', { name: 'spoon' })).toBeVisible()
  expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  expect(requests[2].body).toEqual(requests[1].body)
})

// Comprueba que, si se cierra la pantalla con una respuesta sin guardar, al volver
// está la misma tarjeta de frente, sin el error y sin los tres botones.
test('al volver con una respuesta sin guardar, muestra la tarjeta sin responder', async () => {
  installFakeApi({
    [OPEN_ROUTE]: [{ body: lampSession }],
    [ANSWER_ROUTE]: ['network-error'],
  })
  // `unmount` saca la pantalla, como al cerrar la app.
  const { unmount } = renderReviewPage()
  await flipCard()
  await userEvent.click(screen.getByRole('button', { name: 'Bien' }))
  expect(await screen.findByRole('alert')).toBeVisible()

  unmount()
  renderReviewPage()

  expect(await screen.findByRole('heading', { name: 'lamp' })).toBeVisible()
  expect(screen.queryByText('lámpara')).not.toBeInTheDocument()
  expect(screen.queryByRole('alert')).not.toBeInTheDocument()
  // El único botón es el de darla vuelta: no están los tres para responder.
  expect(screen.getAllByRole('button').map((button) => button.textContent)).toEqual([
    'Mostrar respuesta',
  ])
})

// Comprueba que, si la sesión cambió en otro lugar o ya no existe, la pantalla
// se actualiza con lo que dice el servidor y explica por qué.
test.each([409, 404])('con un %i actualiza la pantalla', async (status) => {
  installFakeApi({
    [OPEN_ROUTE]: [{ body: lampSession }, { body: spoonSession }],
    [ANSWER_ROUTE]: [{ status, body: { status, detail: 'El repaso cambió en otro lugar.' } }],
  })
  renderReviewPage()
  await flipCard()
  await userEvent.click(screen.getByRole('button', { name: 'Bien' }))

  expect(await screen.findByRole('heading', { name: 'spoon' })).toBeVisible()
  expect(screen.getByText('El repaso cambió en otro lugar.')).toBeVisible()
  expect(screen.queryByRole('button', { name: 'Reintentar' })).not.toBeInTheDocument()
})

// Comprueba que un error al cargar se avisa y que se puede reintentar.
test('avisa si no puede cargar la sesión y permite reintentar', async () => {
  installFakeApi({ [OPEN_ROUTE]: ['network-error', { body: lampSession }] })
  renderReviewPage()

  expect(await screen.findByRole('alert')).toHaveTextContent('No se pudieron cargar las tarjetas.')
  await userEvent.click(screen.getByRole('button', { name: 'Reintentar' }))

  expect(await screen.findByRole('heading', { name: 'lamp' })).toBeVisible()
})

// Comprueba que, si no había nada para repasar, dice que está al día.
test('avisa que está al día si la sesión llega vacía', async () => {
  installFakeApi({ [OPEN_ROUTE]: [{ body: { ...finishedSession, reviewedCount: 0 } }] })
  renderReviewPage()

  expect(await screen.findByRole('heading', { name: 'Estás al día' })).toBeVisible()
  expect(screen.getByText('Próximo repaso: martes, 29 de diciembre.')).toBeVisible()
})

// Comprueba que el repaso entero se hace con el teclado, hasta el resumen final,
// y que el foco va siempre a lo que acaba de aparecer.
test('se recorre entero con el teclado', async () => {
  installFakeApi({
    [OPEN_ROUTE]: [{ body: lampSession }],
    [ANSWER_ROUTE]: [{ body: spoonSession }, { body: finishedSession }],
  })
  const user = userEvent.setup()
  renderReviewPage()

  expect(await screen.findByRole('heading', { name: 'lamp' })).toHaveFocus()
  await user.tab()
  expect(screen.getByRole('button', { name: 'Mostrar respuesta' })).toHaveFocus()
  await user.keyboard('{Enter}')
  await user.tab()
  expect(screen.getByRole('button', { name: 'Otra vez' })).toHaveFocus()
  await user.tab()
  expect(screen.getByRole('button', { name: 'Bien' })).toHaveFocus()
  await user.keyboard('{Enter}')

  expect(await screen.findByRole('heading', { name: 'spoon' })).toHaveFocus()
  await user.tab()
  await user.keyboard(' ')
  await user.tab()
  await user.tab()
  await user.tab()
  expect(screen.getByRole('button', { name: 'Ya la sé' })).toHaveFocus()
  await user.keyboard(' ')

  expect(await screen.findByRole('heading', { name: 'Terminaste el repaso' })).toHaveFocus()
  expect(screen.getByText('Repasaste 2 tarjetas.')).toBeVisible()
  expect(screen.getByText('Próximo repaso: martes, 29 de diciembre.')).toBeVisible()
  await user.tab()
  expect(screen.getByRole('link', { name: 'Volver al mazo' })).toHaveFocus()
})
