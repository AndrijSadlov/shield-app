import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { subjectsApi, type SubjectPayload } from '@/api/subjects.api'

export const subjectsKey = (sid: number) => ['systems', sid, 'subjects'] as const

export function useSubjects(systemId: number | undefined) {
  return useQuery({
    queryKey: subjectsKey(systemId ?? 0),
    queryFn: () => subjectsApi.list(systemId!),
    enabled: !!systemId,
  })
}

export function useCreateSubject(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (payload: SubjectPayload) => subjectsApi.create(systemId, payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: subjectsKey(systemId) }),
  })
}

export function useUpdateSubject(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: ({ sid, payload }: { sid: number; payload: SubjectPayload }) =>
      subjectsApi.update(systemId, sid, payload),
    onSuccess: () => qc.invalidateQueries({ queryKey: subjectsKey(systemId) }),
  })
}

export function useDeleteSubject(systemId: number) {
  const qc = useQueryClient()
  return useMutation({
    mutationFn: (sid: number) => subjectsApi.remove(systemId, sid),
    onSuccess: () => qc.invalidateQueries({ queryKey: subjectsKey(systemId) }),
  })
}
