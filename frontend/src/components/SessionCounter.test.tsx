import { render, screen, within } from '@testing-library/react'
import { expect, test } from 'vitest'
import { SessionCounter } from './SessionCounter'

const counter = { newCards: 12, failed: 3, toReview: 25 }

// Comprueba que cada número se identifica con texto, no solo por el color.
test('muestra cada número con su nombre', () => {
  render(<SessionCounter counter={counter} />)

  // `getByRole` busca como un lector de pantalla: por función y por nombre.
  const list = screen.getByRole('list', { name: 'Tarjetas que faltan hoy' })
  // `within` limita la búsqueda a lo que está dentro de ese elemento.
  const items = within(list).getAllByRole('listitem')

  expect(items[0]).toHaveTextContent(/Nuevas\s*12/)
  expect(items[1]).toHaveTextContent(/Falladas\s*3/)
  expect(items[2]).toHaveTextContent(/Para repasar\s*25/)
})

// Comprueba que se marca solo el grupo de la tarjeta actual.
test('marca el grupo de la tarjeta actual', () => {
  render(<SessionCounter counter={counter} currentGroup="FAILED" />)

  const [newCards, failed, toReview] = screen.getAllByRole('listitem')

  // `aria-current` le dice al lector de pantalla cuál es el grupo actual.
  expect(failed).toHaveAttribute('aria-current', 'true')
  expect(newCards).not.toHaveAttribute('aria-current')
  expect(toReview).not.toHaveAttribute('aria-current')
})
