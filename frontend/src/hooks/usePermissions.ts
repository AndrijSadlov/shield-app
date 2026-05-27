import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { permissionsApi, type PermissionPayload } from '@/api/permissions.api'

export const permissionsKey = (sid: number) => ['systems', sid, 'permissions'] as const
export const matrixKey = (sid: number) => ['systems', sid, 'permissions', 'matrix'] as const

export function usePermissions(systemId: number | undefined) {
  return useQuery({
    queryKey: permissionsKey(systemId ?? 0),
    queryFn: () => permissionsApi.list(systemId!),
    enabled: !!systemId,
  })
}

export function usePermissionMatrix(systemId: number | undefined) {
  return useQuery({
    queryKey: matrixKey(systemId ?? 0),
    queryFn: () => permissionsApi.matrix(systemId!),
    enabled: !!systemId,
  })
}

export function useUpsertPermission(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (payload: PermissionPayload) => permissionsApi.upsert(systemId, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: permissionsKey(systemId) })
      qc.invalidateQueries({ queryKey: matrixKey(systemId) })
    },
  })
}

export function useDeletePermission(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (pid: number) => permissionsApi.remove(systemId, pid),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: permissionsKey(systemId) })
      qc.invalidateQueries({ queryKey: matrixKey(systemId) })
    },
  })
}
