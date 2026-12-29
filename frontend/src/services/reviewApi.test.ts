import { expect, test } from 'vitest'
import { installFakeApi } from '../test/fakeApi'
import { ApiError, fetchDeck, getErrorDetail } from './reviewApi'

// Comprueba que un error del servidor conserva su código y su explicación.
// `ProblemDetail` es el JSON de error del servidor.
test('convierte un ProblemDetail en un ApiError', async () => {
  installFakeApi({
    'GET /api/deck': [
      { status: 409, body: { status: 409, title: 'Conflicto', detail: 'La sesión cambió.' } },
    ],
  })

  // `rejects` espera a que la promesa falle y revisa con qué error.
  await expect(fetchDeck()).rejects.toEqual(new ApiError(409, 'La sesión cambió.'))
})

// Comprueba que, sin conexión, el mensaje no muestra el texto interno del navegador.
test('explica en español que no hay conexión', async () => {
  installFakeApi({ 'GET /api/deck': ['network-error'] })

  // `unknown` obliga a revisar qué error es antes de usarlo.
  const error = await fetchDeck().catch((reason: unknown) => reason)

  expect(getErrorDetail(error)).toBe(
    'No hay respuesta del servidor. Revisá la conexión y probá de nuevo.',
  )
})
