import { Navigate, Route, Routes } from 'react-router-dom'
import { EnergyPage } from '../pages/EnergyPage'
import { HomePage } from '../pages/HomePage'
import { OccurrencesPage } from '../pages/OccurrencesPage'
import { PlatformsPage } from '../pages/PlatformsPage'
import { ProductionsPage } from '../pages/ProductionsPage'
import { WellsPage } from '../pages/WellsPage'

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/plataformas" element={<PlatformsPage />} />
      <Route path="/pocos" element={<WellsPage />} />
      <Route path="/producoes" element={<ProductionsPage />} />
      <Route path="/consumos" element={<EnergyPage />} />
      <Route path="/ocorrencias" element={<OccurrencesPage />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
