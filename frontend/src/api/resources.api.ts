import { api } from './axios'
import type { Resource, ResourceCriticality } from '@/types'

export interface ResourcePayload {
  name: string
  description: string
  criticality: ResourceCriticality
}

export const resourcesApi = {
  list: (systemId: number) => api.get<Resource[]>(`/systems/${systemId}/resources`).then((r) => r.data),
  create: (systemId: number, payload: ResourcePayload) =>
    api.post<Resource>(`/systems/${systemId}/resources`, payload).then((r) => r.data),
  update: (systemId: number, rid: number, payload: ResourcePayload) =>
    api.put<Resource>(`/systems/${systemId}/resources/${rid}`, payload).then((r) => r.data),
  remove: (systemId: number, rid: number) =>
    api.delete(`/systems/${systemId}/resources/${rid}`).then(() => undefined),
}
