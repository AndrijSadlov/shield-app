import { api } from './axios'
import type { Assessment } from '@/types'

export const assessmentApi = {
  run: (systemId: number) => api.post<Assessment>(`/systems/${systemId}/assess`).then((r) => r.data),
  list: (systemId: number) =>
    api.get<Assessment[]>(`/systems/${systemId}/assessments`).then((r) => r.data),
  get: (systemId: number, aid: number) =>
    api.get<Assessment>(`/systems/${systemId}/assessments/${aid}`).then((r) => r.data),
}
