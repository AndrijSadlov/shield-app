import { useQuery } from '@tanstack/react-query'
import { graphApi } from '@/api/graph.api'

export const graphKey = (sid: number) => ['systems', sid, 'graph'] as const

export function useGraph(systemId: number | undefined) {
  return useQuery({
    queryKey: graphKey(systemId ?? 0),
    queryFn: () => graphApi.get(systemId!),
    enabled: !!systemId,
  })
}
