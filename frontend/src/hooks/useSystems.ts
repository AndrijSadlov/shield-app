import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { systemsApi, type SystemPayload } from '@/api/systems.api'

export const systemsKey = ['systems'] as const
export const systemKey = (id: number) => ['systems', id] as const

export function useSystems() {
  return useQuery({ queryKey: systemsKey, queryFn: systemsApi.list })
}

export function useSystem(id: number | undefined) {
  return useQuery({
    queryKey: systemKey(id ?? 0),
    queryFn: () => systemsApi.get(id!),
    enabled: !!id,
  })
}

export function useCreateSystem() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (payload: SystemPayload) => systemsApi.create(payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: systemsKey }),
  })
}

export function useUpdateSystem(id: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (payload: SystemPayload) => systemsApi.update(id, payload),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: systemsKey })
      qc.invalidateQueries({ queryKey: systemKey(id) })
    },
  })
}

export function useDeleteSystem() {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (id: number) => systemsApi.remove(id),
    onSuccess: () => qc.invalidateQueries({ queryKey: systemsKey }),
  })
}
