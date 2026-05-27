import { api } from './axios'
import type { Subject, SubjectType } from '@/types'

export interface SubjectPayload {
  name: string
  type: SubjectType
  description: string
  parentRoleId?: number | null
}

export const subjectsApi = {
  list: (systemId: number) => api.get<Subject[]>(`/systems/${systemId}/subjects`).then((r) => r.data),
  create: (systemId: number, payload: SubjectPayload) =>
    api.post<Subject>(`/systems/${systemId}/subjects`, payload).then((r) => r.data),
  update: (systemId: number, sid: number, payload: SubjectPayload) =>
    api.put<Subject>(`/systems/${systemId}/subjects/${sid}`, payload).then((r) => r.data),
  remove: (systemId: number, sid: number) =>
    api.delete(`/systems/${systemId}/subjects/${sid}`).then(() => undefined),
}
