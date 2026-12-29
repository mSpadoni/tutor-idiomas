import type { Counter, CounterGroup } from '../services/reviewApi'

// `type` describe las props. `?` marca una que se puede omitir y `|`
// separa los tipos posibles.
type SessionCounterProps = {
  counter: Counter
  currentGroup?: CounterGroup | null
}

// Muestra cuántas tarjetas faltan hoy, cada número con su color y su nombre.
// Si recibe el grupo de la tarjeta actual, lo marca.
export function SessionCounter({ counter, currentGroup }: SessionCounterProps) {
  const groups = [
    { id: 'NEW', label: 'Nuevas', count: counter.newCards },
    { id: 'FAILED', label: 'Falladas', count: counter.failed },
    { id: 'REVIEW', label: 'Para repasar', count: counter.toReview },
  ]

  return (
    // `aria-label` le da un nombre a la lista para el lector de pantalla, sin mostrarlo.
    <ul className="session-counter" aria-label="Tarjetas que faltan hoy">
      {groups.map(({ id, label, count }) => (
        // `aria-current` le dice al lector de pantalla cuál es el grupo actual.
        <li
          key={id}
          className={`counter-group counter-group-${id.toLowerCase()}`}
          aria-current={id === currentGroup ? 'true' : undefined}
        >
          <span className="counter-label">{label}</span>{' '}
          <span className="counter-number">{count}</span>
        </li>
      ))}
    </ul>
  )
}
