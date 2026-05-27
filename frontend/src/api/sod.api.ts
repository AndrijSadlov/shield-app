import { api } from './axios'
import type { PermissionAction, SodConflict } from '@/types'

export interface SodPayload {
  actionA: PermissionAction
  resourceAId: number
  actionB: PermissionAction
  resourceBId: number
  description: string
}

export const sodApi = {
  list: (systemId: number) =>
    api.get<SodConflict[]>(`/systems/${systemId}/sod-conflicts`).then((r) => r.data),
  create: (systemId: number, payload: SodPayload) =>
    api.post<SodConflict>(`/systems/${systemId}/sod-conflicts`, payload).then((r) => r.data),
  remove: (systemId: number, cid: number) =>
    api.delete(`/systems/${systemId}/sod-conflicts/${cid}`).then(() => undefined),
}
