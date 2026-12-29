import { render, screen } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { expect, test, vi } from 'vitest'
import { installFakeApi } from '../test/fakeApi'
import { NewLimitForm } from './NewLimitForm'

const ROUTE = 'PUT /api/settings/new-cards-limit'

// Escribe un límite en el campo y toca "Guardar".
async function submitLimit(text: string) {
  // `userEvent` escribe y toca como una persona, tecla por tecla.
  const user = userEvent.setup()
  // `getBy` busca en ese instante: `LabelText`, por la etiqueta del campo, y
  // `Role`, por función y por nombre.
  const input = screen.getByLabelText('Nuevas por día')
  await user.clear(input)
  if (text) await user.type(input, text)
  await user.click(screen.getByRole('button', { name: 'Guardar' }))
}

// Comprueba que un límite no válido se rechaza sin llamar al servidor, dice qué
// valores acepta y conserva el anterior. `test.each` repite el test por valor.
test.each(['', '0', '1000', '2.5', '-3', 'veinte'])('rechaza el límite "%s"', async (text) => {
  const requests = installFakeApi({})
  // `vi.fn()` crea una función que anota con qué datos la llamaron.
  render(<NewLimitForm savedLimit={20} onSaved={vi.fn()} />)

  await submitLimit(text)

  const input = screen.getByLabelText('Nuevas por día')
  expect(input).toBeInvalid()
  expect(input).toHaveAccessibleDescription(
    'Escribí un número entero de 1 a 999. El límite sigue en 20.',
  )
  expect(input).toHaveValue(text)
  expect(requests).toHaveLength(0)
})

// Comprueba que los dos extremos permitidos se guardan y se confirma.
test.each([1, 999])('guarda el límite %i', async (limit) => {
  const requests = installFakeApi({ [ROUTE]: [{ body: { newCardsPerDay: limit } }] })
  const onSaved = vi.fn()
  render(<NewLimitForm savedLimit={20} onSaved={onSaved} />)

  await submitLimit(String(limit))

  // `findBy` espera a que aparezca, porque guardar tarda.
  expect(await screen.findByText(`Guardado. Nuevas por día: ${limit}.`)).toBeVisible()
  expect(requests).toEqual([{ route: ROUTE, body: { newCardsPerDay: limit } }])
  expect(onSaved).toHaveBeenCalledWith(limit)
})

// Comprueba que un rechazo del servidor muestra su explicación y no da por
// guardado el límite.
test('muestra el error del servidor al guardar', async () => {
  installFakeApi({
    [ROUTE]: [{ status: 400, body: { status: 400, detail: 'El límite va de 1 a 999.' } }],
  })
  const onSaved = vi.fn()
  render(<NewLimitForm savedLimit={20} onSaved={onSaved} />)

  await submitLimit('30')

  expect(await screen.findByRole('alert')).toHaveTextContent(
    'El límite va de 1 a 999. El límite sigue en 20.',
  )
  expect(onSaved).not.toHaveBeenCalled()
})
