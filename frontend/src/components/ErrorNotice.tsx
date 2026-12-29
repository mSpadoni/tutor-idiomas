// `type` describe las props. `() => void` es una función que no devuelve nada.
type ErrorNoticeProps = {
  title: string
  detail: string
  onRetry: () => void
}

// Avisa qué falló y ofrece reintentar.
export function ErrorNotice({ title, detail, onRetry }: ErrorNoticeProps) {
  return (
    // `role="alert"` hace que el lector de pantalla lo lea apenas aparece.
    <div className="error-notice" role="alert">
      <p className="error-title">{title}</p>
      <p>{detail}</p>
      {/* Toma el foco para que, con el teclado, reintentar esté a una tecla. */}
      <button type="button" className="button" onClick={onRetry} autoFocus>
        Reintentar
      </button>
    </div>
  )
}
