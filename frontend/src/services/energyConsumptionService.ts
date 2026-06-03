import { api } from './api'
import type { ConsumoEnergetico, ConsumoEnergeticoPayload } from '../types/petrovision'

export const energyConsumptionService = {
  list: async () => (await api.get<ConsumoEnergetico[]>('/api/consumos-energeticos')).data,
  create: async (payload: ConsumoEnergeticoPayload) =>
    (await api.post<ConsumoEnergetico>('/api/consumos-energeticos', payload)).data,
  update: async (id: number, payload: ConsumoEnergeticoPayload) =>
    (await api.put<ConsumoEnergetico>(`/api/consumos-energeticos/${id}`, payload)).data,
  remove: async (id: number) => api.delete(`/api/consumos-energeticos/${id}`),
}
