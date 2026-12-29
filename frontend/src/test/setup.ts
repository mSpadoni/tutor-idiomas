// Se ejecuta antes de cada archivo de tests.

// Agrega comprobaciones sobre la página, como `toBeDisabled`.
import '@testing-library/jest-dom/vitest'
import { cleanup } from '@testing-library/react'
import { afterEach, vi } from 'vitest'

// Deja todo limpio después de cada test: borra lo dibujado y devuelve el
// `fetch` verdadero, para que un test no cambie el resultado de otro.
afterEach(() => {
  cleanup()
  vi.unstubAllGlobals()
})
