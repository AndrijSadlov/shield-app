import { api } from './axios'
import type { GraphData } from '@/types'

export const graphApi = {
  get: (systemId: number) => api.get<GraphData>(`/systems/${systemId}/graph`).then((r) => r.data),
}
