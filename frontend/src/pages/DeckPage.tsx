import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { ErrorNotice } from '../components/ErrorNotice'
import { NewLimitForm } from '../components/NewLimitForm'
import { SessionCounter } from '../components/SessionCounter'
import { formatReviewDate } from '../services/formatReviewDate'
import {
  fetchDeck,
  fetchStudySettings,
  getErrorDetail,
  type Deck,
} from '../services/reviewApi'

// Pantalla inicial: el mazo, lo que falta hoy y el límite de nuevas.
export function DeckPage() {
  // `useState<Deck | null>` dice que guarda un mazo, o null hasta que llegue.
  const [deck, setDeck] = useState<Deck | null>(null)
  const [newLimit, setNewLimit] = useState<number | null>(null)
  const [loadError, setLoadError] = useState('')

  // Pide el mazo y el límite. Los dos salen a la vez para esperar menos.
  async function loadDeck() {
    setLoadError('')
    try {
      const [loadedDeck, settings] = await Promise.all([fetchDeck(), fetchStudySettings()])
      setDeck(loadedDeck)
      setNewLimit(settings.newCardsPerDay)
    } catch (error) {
      setLoadError(getErrorDetail(error))
    }
  }

  // Carga una vez, al entrar a la pantalla.
  useEffect(() => {
    // `void` avisa que no se espera a que termine: la función ya maneja sus errores.
    void loadDeck()
  }, [])

  // Guarda el límite nuevo y vuelve a pedir el mazo, porque su contador cambia.
  function handleLimitSaved(savedLimit: number) {
    setNewLimit(savedLimit)
    void loadDeck()
  }

  return (
    <main className="deck-page">
      {/* React lleva `<title>` al encabezado de la página. */}
      <title>Tus tarjetas</title>
      <h1>Tus tarjetas</h1>
      {loadError && (
        <ErrorNotice
          title="No se pudieron cargar las tarjetas."
          detail={loadError}
          onRetry={loadDeck}
        />
      )}
      {/* `role="status"` hace que el lector de pantalla lo lea sin interrumpir. */}
      {!loadError && !deck && <p role="status">Cargando tus tarjetas…</p>}
      {!loadError && deck && <DeckSummary deck={deck} />}
      {newLimit !== null && <NewLimitForm savedLimit={newLimit} onSaved={handleLimitSaved} />}
    </main>
  )
}

// Muestra el mazo con su contador y la acción que corresponde.
function DeckSummary({ deck }: { deck: Deck }) {
  const { newCards, failed, toReview } = deck.counter
  const isUpToDate = newCards + failed + toReview === 0

  return (
    // `aria-labelledby`: la sección toma como nombre el texto del elemento con ese id.
    <section className="deck" aria-labelledby="deck-name">
      <div className="deck-header">
        <h2 id="deck-name">{deck.name}</h2>
        <SessionCounter counter={deck.counter} />
      </div>
      {isUpToDate ? (
        <div>
          <p className="up-to-date">Estás al día.</p>
          {deck.nextReviewOn && <p>Próximo repaso: {formatReviewDate(deck.nextReviewOn)}.</p>}
        </div>
      ) : (
        <Link className="button button-primary" to="/repaso">
          {deck.inProgress ? 'Seguir' : 'Empezar'}
        </Link>
      )}
    </section>
  )
}
