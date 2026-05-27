import { api } from './axios'
import type { AccessSystem, AccessModelType } from '@/types'

export interface SystemPayload {
  name: string
  description: string
  modelType: AccessModelType
}

export const systemsApi = {
  list: () => api.get<AccessSystem[]>('/systems').then((r) => r.data),
  get: (id: number) => api.get<AccessSystem>(`/systems/${id}`).then((r) => r.data),
  create: (payload: SystemPayload) => api.post<AccessSystem>('/systems', payload).then((r) => r.data),
  update: (id: number, payload: SystemPayload) => api.put<AccessSystem>(`/systems/${id}`, payload).then((r) => r.data),
  remove: (id: number) => api.delete(`/systems/${id}`).then(() => undefined),
}
