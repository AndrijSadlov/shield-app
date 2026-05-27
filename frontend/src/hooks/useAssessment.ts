import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { assessmentApi } from '@/api/assessment.api'
import { systemsKey, systemKey } from './useSystems'

export const assessmentsKey = (sid: number) => ['systems', sid, 'assessments'] as const
export const assessmentKey = (sid: number, aid: number) =>
  ['systems', sid, 'assessments', aid] as const

export function useAssessments(systemId: number | undefined) {
  return useQuery({
    queryKey: assessmentsKey(systemId ?? 0),
    queryFn: () => assessmentApi.list(systemId!),
    enabled: !!systemId,
  })
}

export function useAssessment(systemId: number | undefined, aid: number | undefined) {
  return useQuery({
    queryKey: assessmentKey(systemId ?? 0, aid ?? 0),
    queryFn: () => assessmentApi.get(systemId!, aid!),
    enabled: !!systemId && !!aid,
  })
}

export function useRunAssessment(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: () => assessmentApi.run(systemId),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: assessmentsKey(systemId) })
      qc.invalidateQueries({ queryKey: systemsKey })
      qc.invalidateQueries({ queryKey: systemKey(systemId) })
    },
  })
}
