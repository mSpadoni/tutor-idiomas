// Punto de entrada: dibuja la app y dice qué pantalla va en cada dirección.
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Route, Routes } from 'react-router'
import { DeckPage } from './pages/DeckPage'
import { ReviewPage } from './pages/ReviewPage'
import './index.css'

// El `!` le asegura a TypeScript que ese elemento existe: está en index.html.
// En desarrollo, `StrictMode` ejecuta dos veces los efectos para mostrar errores.
createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<DeckPage />} />
        <Route path="/repaso" element={<ReviewPage />} />
      </Routes>
    </BrowserRouter>
  </StrictMode>,
)
