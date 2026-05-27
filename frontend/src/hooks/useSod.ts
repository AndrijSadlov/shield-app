import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { sodApi, type SodPayload } from '@/api/sod.api'

export const sodKey = (sid: number) => ['systems', sid, 'sod'] as const

export function useSodConflicts(systemId: number | undefined) {
  return useQuery({
    queryKey: sodKey(systemId ?? 0),
    queryFn: () => sodApi.list(systemId!),
    enabled: !!systemId,
  })
}

export function useCreateSodConflict(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (payload: SodPayload) => sodApi.create(systemId, payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: sodKey(systemId) }),
  })
}

export function useDeleteSodConflict(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (cid: number) => sodApi.remove(systemId, cid),
    onSuccess: () => qc.invalidateQueries({ queryKey: sodKey(systemId) }),
  })
}
