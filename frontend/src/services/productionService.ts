import { api } from './api'
import type { ProducaoDiaria, ProducaoDiariaPayload } from '../types/petrovision'

export const productionService = {
  list: async () => (await api.get<ProducaoDiaria[]>('/api/producoes')).data,
  create: async (payload: ProducaoDiariaPayload) =>
    (await api.post<ProducaoDiaria>('/api/producoes', payload)).data,
  update: async (id: number, payload: ProducaoDiariaPayload) =>
    (await api.put<ProducaoDiaria>(`/api/producoes/${id}`, payload)).data,
  remove: async (id: number) => api.delete(`/api/producoes/${id}`),
}
