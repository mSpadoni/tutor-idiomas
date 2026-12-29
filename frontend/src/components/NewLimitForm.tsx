import { useState, type SubmitEvent } from 'react'
import { getErrorDetail, saveNewCardsLimit } from '../services/reviewApi'

const MIN_LIMIT = 1
const MAX_LIMIT = 999

// `type` describe las props y el tipo de cada dato. `=> void` es una función que
// no devuelve nada.
type NewLimitFormProps = {
  savedLimit: number
  onSaved: (newLimit: number) => void
}

// Convierte el texto en un límite, o devuelve null si no es un entero de 1 a 999.
function parseLimit(text: string): number | null {
  // Solo dígitos: `Number` aceptaría también "1e2", "2.0" o un texto vacío.
  if (!/^\d+$/.test(text)) return null
  const limit = Number(text)
  return limit >= MIN_LIMIT && limit <= MAX_LIMIT ? limit : null
}

// Permite cambiar cuántas tarjetas nuevas se ven por día.
export function NewLimitForm({ savedLimit, onSaved }: NewLimitFormProps) {
  const [limitText, setLimitText] = useState(String(savedLimit))
  const [errorMessage, setErrorMessage] = useState('')
  const [successMessage, setSuccessMessage] = useState('')
  const [isSaving, setIsSaving] = useState(false)

  // Valida el límite, lo guarda y avisa el resultado.
  // El tipo entre `< >` dice qué elemento produce el evento: un formulario.
  async function handleSubmit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    if (isSaving) return
    setErrorMessage('')
    setSuccessMessage('')

    const newLimit = parseLimit(limitText.trim())
    if (newLimit === null) {
      setErrorMessage(`Escribí un número entero de ${MIN_LIMIT} a ${MAX_LIMIT}.`)
      return
    }

    setIsSaving(true)
    try {
      const settings = await saveNewCardsLimit(newLimit)
      setSuccessMessage(`Guardado. Nuevas por día: ${settings.newCardsPerDay}.`)
      onSaved(settings.newCardsPerDay)
    } catch (error) {
      setErrorMessage(getErrorDetail(error))
    } finally {
      setIsSaving(false)
    }
  }

  return (
    <form className="limit-form" onSubmit={handleSubmit}>
      <label htmlFor="new-limit">Nuevas por día</label>
      <div className="limit-row">
        {/* Es de texto porque uno numérico entrega "" si se escriben letras.
            `inputMode` abre igual el teclado de números en el celular.
            `aria-invalid` le dice al lector de pantalla que el valor no sirve, y
            `aria-describedby`, qué texto explica el error. */}
        <input
          id="new-limit"
          type="text"
          inputMode="numeric"
          autoComplete="off"
          value={limitText}
          onChange={(event) => setLimitText(event.target.value)}
          aria-invalid={errorMessage !== ''}
          aria-describedby={errorMessage ? 'new-limit-error' : undefined}
        />
        <button type="submit" className="button">
          {isSaving ? 'Guardando…' : 'Guardar'}
        </button>
      </div>
      {errorMessage && (
        // `role="alert"` hace que el lector de pantalla lo lea apenas aparece.
        <p id="new-limit-error" className="field-error" role="alert">
          {errorMessage} El límite sigue en {savedLimit}.
        </p>
      )}
      {/* Existe siempre: así el lector de pantalla anuncia el cambio de texto. */}
      <p className="field-success" role="status">
        {successMessage}
      </p>
    </form>
  )
}
