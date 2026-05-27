import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { resourcesApi, type ResourcePayload } from '@/api/resources.api'

export const resourcesKey = (sid: number) => ['systems', sid, 'resources'] as const

export function useResources(systemId: number | undefined) {
  return useQuery({
    queryKey: resourcesKey(systemId ?? 0),
    queryFn: () => resourcesApi.list(systemId!),
    enabled: !!systemId,
  })
}

export function useCreateResource(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (payload: ResourcePayload) => resourcesApi.create(systemId, payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: resourcesKey(systemId) }),
  })
}

export function useUpdateResource(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ rid, payload }: { rid: number; payload: ResourcePayload }) =>
      resourcesApi.update(systemId, rid, payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: resourcesKey(systemId) }),
  })
}

export function useDeleteResource(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (rid: number) => resourcesApi.remove(systemId, rid),
    onSuccess: () => qc.invalidateQueries({ queryKey: resourcesKey(systemId) }),
  })
}
