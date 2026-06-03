import { api } from './api'
import type { Poco, PocoPayload } from '../types/petrovision'

export const wellService = {
  list: async () => (await api.get<Poco[]>('/api/pocos')).data,
  create: async (payload: PocoPayload) => (await api.post<Poco>('/api/pocos', payload)).data,
  update: async (id: number, payload: PocoPayload) =>
    (await api.put<Poco>(`/api/pocos/${id}`, payload)).data,
  remove: async (id: number) => api.delete(`/api/pocos/${id}`),
}
