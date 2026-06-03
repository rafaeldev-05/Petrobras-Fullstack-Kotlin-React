import { api } from './api'
import type { Ocorrencia, OcorrenciaPayload } from '../types/petrovision'

export const occurrenceService = {
  list: async () => (await api.get<Ocorrencia[]>('/api/ocorrencias')).data,
  create: async (payload: OcorrenciaPayload) =>
    (await api.post<Ocorrencia>('/api/ocorrencias', payload)).data,
  update: async (id: number, payload: OcorrenciaPayload) =>
    (await api.put<Ocorrencia>(`/api/ocorrencias/${id}`, payload)).data,
  close: async (id: number, dataFechamento: string) =>
    (await api.patch<Ocorrencia>(`/api/ocorrencias/${id}/fechar`, { dataFechamento })).data,
  remove: async (id: number) => api.delete(`/api/ocorrencias/${id}`),
}
