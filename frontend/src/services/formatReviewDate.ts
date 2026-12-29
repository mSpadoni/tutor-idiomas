// Convierte "2026-12-29" en "martes, 29 de diciembre".
export function formatReviewDate(isoDate: string): string {
  const [year, month, day] = isoDate.split('-').map(Number)
  // Se arma con números porque `new Date("2026-12-29")` usa la hora UTC y en
  // Argentina mostraría el día anterior. Los meses empiezan en 0.
  const date = new Date(year, month - 1, day)
  return new Intl.DateTimeFormat('es-AR', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
  }).format(date)
}
