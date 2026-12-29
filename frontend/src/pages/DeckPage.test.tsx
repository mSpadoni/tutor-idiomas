import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { expect, test } from 'vitest'
import { installFakeApi } from '../test/fakeApi'
import { DeckPage } from './DeckPage'

const deck = {
  name: 'Mazo de prueba',
  counter: { newCards: 20, failed: 0, toReview: 7 },
  inProgress: false,
  nextReviewOn: '2026-12-29',
}
const settings = { newCardsPerDay: 20 }

// Dibuja la pantalla. `MemoryRouter` da las rutas sin un navegador verdadero.
function renderDeckPage() {
  render(
    <MemoryRouter>
      <DeckPage />
    </MemoryRouter>,
  )
}

// Comprueba que se ven el mazo, su contador, el límite y la acción para empezar.
test('muestra el mazo con su contador y "Empezar"', async () => {
  installFakeApi({
    'GET /api/deck': [{ body: deck }],
    'GET /api/settings/new-cards-limit': [{ body: settings }],
  })
  renderDeckPage()

  // `findBy` espera a que aparezca; `getBy` lo busca en ese instante. `ByRole`
  // busca por función y por nombre.
  expect(await screen.findByRole('heading', { name: 'Mazo de prueba' })).toBeVisible()
  expect(screen.getAllByRole('listitem')[0]).toHaveTextContent(/Nuevas\s*20/)
  expect(screen.getByRole('link', { name: 'Empezar' })).toHaveAttribute('href', '/repaso')
  expect(screen.getByLabelText('Nuevas por día')).toHaveValue('20')
})

// Comprueba que una sesión empezada se ofrece como "Seguir".
test('ofrece seguir una sesión empezada', async () => {
  installFakeApi({
    'GET /api/deck': [{ body: { ...deck, inProgress: true } }],
    'GET /api/settings/new-cards-limit': [{ body: settings }],
  })
  renderDeckPage()

  expect(await screen.findByRole('link', { name: 'Seguir' })).toBeVisible()
})

// Comprueba que, sin tarjetas para hoy, dice que está al día y cuándo vuelve.
test('avisa que está al día y cuándo es el próximo repaso', async () => {
  installFakeApi({
    'GET /api/deck': [{ body: { ...deck, counter: { newCards: 0, failed: 0, toReview: 0 } } }],
    'GET /api/settings/new-cards-limit': [{ body: settings }],
  })
  renderDeckPage()

  expect(await screen.findByText('Estás al día.')).toBeVisible()
  expect(screen.getByText('Próximo repaso: martes, 29 de diciembre.')).toBeVisible()
  // `queryBy` devuelve null si no lo encuentra, en vez de fallar: sirve para
  // comprobar que algo no está.
  expect(screen.queryByRole('link', { name: 'Empezar' })).not.toBeInTheDocument()
})

// Comprueba que un error al cargar se avisa y que "Reintentar" vuelve a pedir.
test('avisa si no puede cargar y permite reintentar', async () => {
  installFakeApi({
    'GET /api/deck': ['network-error', { body: deck }],
    'GET /api/settings/new-cards-limit': [{ body: settings }],
  })
  renderDeckPage()

  expect(await screen.findByRole('alert')).toHaveTextContent('No se pudieron cargar las tarjetas.')
  // `userEvent` escribe y toca como una persona.
  await userEvent.click(screen.getByRole('button', { name: 'Reintentar' }))

  expect(await screen.findByRole('heading', { name: 'Mazo de prueba' })).toBeVisible()
  expect(screen.queryByRole('alert')).not.toBeInTheDocument()
})

// Comprueba que cambiar el límite actualiza el contador sin recargar la página.
test('actualiza el contador al cambiar el límite', async () => {
  installFakeApi({
    'GET /api/deck': [
      { body: deck },
      { body: { ...deck, counter: { ...deck.counter, newCards: 30 } } },
    ],
    'GET /api/settings/new-cards-limit': [{ body: settings }, { body: { newCardsPerDay: 30 } }],
    'PUT /api/settings/new-cards-limit': [{ body: { newCardsPerDay: 30 } }],
  })
  renderDeckPage()

  const input = await screen.findByLabelText('Nuevas por día')
  await userEvent.clear(input)
  await userEvent.type(input, '30')
  await userEvent.click(screen.getByRole('button', { name: 'Guardar' }))

  expect(await screen.findByText('30')).toBeVisible()
  expect(screen.getByText('Guardado. Nuevas por día: 30.')).toBeVisible()
})
