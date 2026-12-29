import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { ANSWER_LABELS, AnswerButtons } from '../components/AnswerButtons'
import { CardFace } from '../components/CardFace'
import { ErrorNotice } from '../components/ErrorNotice'
import { SessionCounter } from '../components/SessionCounter'
import { formatReviewDate } from '../services/formatReviewDate'
import {
  ApiError,
  getErrorDetail,
  openReviewSession,
  sendAnswer,
  type Answer,
  type ReviewSession,
} from '../services/reviewApi'
import './ReviewPage.css'

// Pantalla de repaso: muestra la tarjeta actual, envía cada respuesta y, al
// terminar, el resumen. El orden y los niveles los decide el servidor.
export function ReviewPage() {
  // `useState<X | null>` dice que guarda un X, o null si todavía no hay.
  const [session, setSession] = useState<ReviewSession | null>(null)
  const [isFlipped, setIsFlipped] = useState(false)
  const [loadError, setLoadError] = useState('')
  // La respuesta enviada y sin confirmar. Se conserva para reintentar la misma.
  const [pendingAnswer, setPendingAnswer] = useState<Answer | null>(null)
  const [saveError, setSaveError] = useState('')
  const [notice, setNotice] = useState('')
  const hasOpenedSession = useRef(false)

  // Abre la sesión, o la retoma, y muestra su tarjeta actual.
  async function loadSession() {
    setLoadError('')
    try {
      showSession(await openReviewSession())
    } catch (error) {
      setLoadError(getErrorDetail(error))
    }
  }

  // Abre la sesión una sola vez, al entrar.
  useEffect(() => {
    // En desarrollo, StrictMode ejecuta los efectos dos veces. Sin este control,
    // saldrían dos pedidos juntos para crear la sesión.
    if (hasOpenedSession.current) return
    hasOpenedSession.current = true
    // `void` avisa que no se espera a que termine: la función ya maneja sus errores.
    void loadSession()
    // La lista vacía hace que corra solo al entrar.
  }, [])

  // Muestra una sesión recién recibida, con su tarjeta de frente.
  function showSession(newSession: ReviewSession) {
    setSession(newSession)
    setIsFlipped(false)
    setPendingAnswer(null)
  }

  // Envía una respuesta. Solo pasa de tarjeta cuando el servidor la confirma.
  async function saveAnswer(sessionId: number, answer: Answer) {
    setPendingAnswer(answer)
    setSaveError('')
    setNotice('')
    try {
      showSession(await sendAnswer(sessionId, answer))
    } catch (error) {
      if (isSessionOutdated(error)) {
        // Reintentar daría siempre el mismo error: se pide la sesión actual.
        setNotice(getErrorDetail(error))
        await loadSession()
      } else {
        setSaveError(getErrorDetail(error))
      }
    }
  }

  if (loadError) {
    return (
      <main className="review-page">
        {/* React lleva `<title>` al encabezado de la página. */}
        <title>Repaso</title>
        <ErrorNotice
          title="No se pudieron cargar las tarjetas."
          detail={loadError}
          onRetry={loadSession}
        />
      </main>
    )
  }

  if (!session) {
    return (
      <main className="review-page">
        <title>Repaso</title>
        {/* `role="status"` hace que el lector de pantalla lo lea sin interrumpir. */}
        <p role="status">Cargando tus tarjetas…</p>
      </main>
    )
  }

  const { card } = session
  if (session.finished || !card) {
    return (
      <main className="review-page">
        <title>Repaso terminado</title>
        {notice && <p role="status">{notice}</p>}
        <SessionSummary session={session} />
      </main>
    )
  }

  return (
    <main className="review-page">
      <title>Repaso</title>
      {/* Al cambiar `key`, React crea la tarjeta de nuevo: así también toma el
          foco cuando la única que queda se falla y vuelve a aparecer. */}
      <CardFace
        key={session.version}
        card={card}
        isFlipped={isFlipped}
        onFlip={() => setIsFlipped(true)}
      />
      {saveError && pendingAnswer && (
        <ErrorNotice
          title={`No se pudo guardar “${ANSWER_LABELS[pendingAnswer.type]}”.`}
          detail={saveError}
          onRetry={() => saveAnswer(session.id, pendingAnswer)}
        />
      )}
      <SessionCounter counter={session.counter} currentGroup={session.group} />
      {/* El lugar de los botones está reservado desde el frente: nada se mueve
          y un doble toque en "Mostrar respuesta" no responde sin querer. */}
      <div className="answer-bar">
        {/* Existe siempre: así el lector de pantalla anuncia cada cambio. */}
        <p className="saving-status" role="status">
          {pendingAnswer && !saveError ? 'Guardando…' : notice}
        </p>
        {isFlipped && (
          <AnswerButtons
            canMarkKnown={card.canMarkKnown}
            isDisabled={pendingAnswer !== null}
            onAnswer={(type) =>
              saveAnswer(session.id, {
                // El identificador se crea una vez por respuesta, no por envío.
                answerId: crypto.randomUUID(),
                version: session.version,
                cardId: card.id,
                type,
              })
            }
          />
        )}
      </div>
    </main>
  )
}

// Dice si la sesión que se ve ya no sirve: cambió (409) o no existe (404).
// `unknown` obliga a revisar qué error es antes de usarlo.
function isSessionOutdated(error: unknown): boolean {
  return error instanceof ApiError && (error.status === 409 || error.status === 404)
}

// Muestra el resumen final, o que está al día si no había nada para repasar.
function SessionSummary({ session }: { session: ReviewSession }) {
  const { reviewedCount, nextReviewOn } = session
  const headingRef = useRef<HTMLHeadingElement>(null)

  // Lleva el foco al título, porque el botón que lo tenía ya no está.
  // `tabIndex={-1}` lo permite sin sumar el título al recorrido de Tab.
  useEffect(() => {
    headingRef.current?.focus()
  }, [])

  return (
    <section className="session-summary">
      <h1 ref={headingRef} tabIndex={-1}>
        {reviewedCount > 0 ? 'Terminaste el repaso' : 'Estás al día'}
      </h1>
      {reviewedCount > 0 && (
        <p>
          Repasaste {reviewedCount} {reviewedCount === 1 ? 'tarjeta' : 'tarjetas'}.
        </p>
      )}
      {nextReviewOn && <p>Próximo repaso: {formatReviewDate(nextReviewOn)}.</p>}
      <Link className="button button-primary" to="/">
        Volver al mazo
      </Link>
    </section>
  )
}
