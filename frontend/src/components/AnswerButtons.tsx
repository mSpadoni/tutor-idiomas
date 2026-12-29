import type { AnswerType } from '../services/reviewApi'

// Texto de cada respuesta. `Record<AnswerType, string>` obliga a que estén las
// tres: si falta una, no compila.
export const ANSWER_LABELS: Record<AnswerType, string> = {
  AGAIN: 'Otra vez',
  GOOD: 'Bien',
  KNOWN: 'Ya la sé',
}

// `type` describe las props. `=> void` es una función que no devuelve nada.
type AnswerButtonsProps = {
  canMarkKnown: boolean
  isDisabled: boolean
  onAnswer: (type: AnswerType) => void
}

// Muestra los tres botones para responder, siempre en el mismo orden.
export function AnswerButtons({ canMarkKnown, isDisabled, onAnswer }: AnswerButtonsProps) {
  return (
    <>
      {/* Va arriba de los botones para que no se muevan cuando aparece. */}
      {!canMarkKnown && (
        <p id="known-hint" className="known-hint">
          Vas a poder usar “Ya la sé” cuando aciertes esta tarjeta en otra sesión.
        </p>
      )}
      <div className="answer-buttons">
        <button
          type="button"
          className="button"
          disabled={isDisabled}
          onClick={() => onAnswer('AGAIN')}
        >
          {ANSWER_LABELS.AGAIN}
        </button>
        <button
          type="button"
          className="button"
          disabled={isDisabled}
          onClick={() => onAnswer('GOOD')}
        >
          {ANSWER_LABELS.GOOD}
        </button>
        {/* `aria-describedby` hace que el lector de pantalla lea también el texto
            que explica por qué está deshabilitado. */}
        <button
          type="button"
          className="button"
          disabled={isDisabled || !canMarkKnown}
          aria-describedby={canMarkKnown ? undefined : 'known-hint'}
          onClick={() => onAnswer('KNOWN')}
        >
          {ANSWER_LABELS.KNOWN}
        </button>
      </div>
    </>
  )
}
