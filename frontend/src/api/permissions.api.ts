import { api } from './axios'
import type { Permission, PermissionAction, PermissionMatrix } from '@/types'

export interface PermissionPayload {
  subjectId: number
  resourceId: number
  action: PermissionAction
  granted: boolean
}

export const permissionsApi = {
  list: (systemId: number) => api.get<Permission[]>(`/systems/${systemId}/permissions`).then((r) => r.data),
  matrix: (systemId: number) =>
    api.get<PermissionMatrix>(`/systems/${systemId}/permissions/matrix`).then((r) => r.data),
  upsert: (systemId: number, payload: PermissionPayload) =>
    api.post<Permission>(`/systems/${systemId}/permissions`, payload).then((r) => r.data),
  remove: (systemId: number, pid: number) =>
    api.delete(`/systems/${systemId}/permissions/${pid}`).then(() => undefined),
}
