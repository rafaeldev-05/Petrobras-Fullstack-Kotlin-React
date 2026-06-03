import { api } from './api'
import type { DashboardResumo } from '../types/petrovision'

export const dashboardService = {
  resumo: async () => (await api.get<DashboardResumo>('/api/dashboard/resumo')).data,
}
