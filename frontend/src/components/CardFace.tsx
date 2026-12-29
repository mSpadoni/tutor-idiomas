import { useEffect, useRef } from 'react'
import type { Card } from '../services/reviewApi'

// `type` describe las props y el tipo de cada dato. `() => void` es una función
// que no devuelve nada.
type CardFaceProps = {
  card: Card
  isFlipped: boolean
  onFlip: () => void
}

// Muestra la tarjeta: de frente, solo la palabra; dada vuelta, también la
// respuesta. `lang="en"` hace que el lector de pantalla pronuncie en inglés.
export function CardFace({ card, isFlipped, onFlip }: CardFaceProps) {
  // El tipo entre `< >` dice qué elemento de la página va a guardar: un título.
  const wordRef = useRef<HTMLHeadingElement>(null)
  const answerRef = useRef<HTMLDivElement>(null)

  // Lleva el foco a lo que acaba de aparecer: el botón que lo tenía ya no está,
  // y sin esto el teclado volvería al principio de la página.
  useEffect(() => {
    const newContent = isFlipped ? answerRef.current : wordRef.current
    newContent?.focus()
  }, [isFlipped])

  return (
    <article className="card-face">
      {/* `tabIndex={-1}` permite darle el foco desde el código, sin sumarlo al
          recorrido de Tab. */}
      <h1 className="card-word" lang="en" ref={wordRef} tabIndex={-1}>
        {card.word}
      </h1>
      {isFlipped ? (
        <div className="card-answer" ref={answerRef} tabIndex={-1}>
          <p className="card-ipa" lang="en">
            {card.ipa}
          </p>
          <p className="card-meaning">{card.meaning}</p>
          <div>
            <p className="card-example" lang="en">
              {card.exampleEn}
            </p>
            <p className="card-translation">{card.exampleEs}</p>
          </div>
        </div>
      ) : (
        <button type="button" className="button button-primary flip-button" onClick={onFlip}>
          Mostrar respuesta
        </button>
      )}
    </article>
  )
}
