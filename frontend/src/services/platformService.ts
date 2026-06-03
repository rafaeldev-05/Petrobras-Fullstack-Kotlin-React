import { api } from './api'
import type { Plataforma, PlataformaPayload } from '../types/petrovision'

export const platformService = {
  list: async () => (await api.get<Plataforma[]>('/api/plataformas')).data,
  create: async (payload: PlataformaPayload) =>
    (await api.post<Plataforma>('/api/plataformas', payload)).data,
  update: async (id: number, payload: PlataformaPayload) =>
    (await api.put<Plataforma>(`/api/plataformas/${id}`, payload)).data,
  remove: async (id: number) => api.delete(`/api/plataformas/${id}`),
}
