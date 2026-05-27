import { useState } from 'react'
import { Plus, Trash2, AlertTriangle } from 'lucide-react'
import toast from 'react-hot-toast'
import type { PermissionAction } from '@/types'
import { useResources } from '@/hooks/useResources'
import {
  useSodConflicts,
  useCreateSodConflict,
  useDeleteSodConflict,
} from '@/hooks/useSod'

const ACTIONS: PermissionAction[] = ['READ', 'WRITE', 'EXECUTE', 'DELETE', 'ADMIN']

export function SodMatrix({ systemId }: { systemId: number }) {
  const { data: resources = [] } = useResources(systemId)
  const { data: conflicts = [] } = useSodConflicts(systemId)
  const create = useCreateSodConflict(systemId)
  const remove = useDeleteSodConflict(systemId)

  const [actionA, setActionA] = useState<PermissionAction>('WRITE')
  const [resourceAId, setResourceAId] = useState<string>('')
  const [actionB, setActionB] = useState<PermissionAction>('DELETE')
  const [resourceBId, setResourceBId] = useState<string>('')
  const [description, setDescription] = useState('')

  const onAdd = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!resourceAId || !resourceBId) {
      toast.error('Оберіть обидва ресурси')
      return
    }
    try {
      await create.mutateAsync({
        actionA,
        resourceAId: Number(resourceAId),
        actionB,
        resourceBId: Number(resourceBId),
        description,
      })
      setDescription('')
      toast.success('Конфлікт додано')
    } catch {
      toast.error('Не вдалося додати')
    }
  }

  return (
    <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <form onSubmit={onAdd} className="card space-y-3 lg:col-span-1">
        <h3 className="text-lg font-bold text-gold flex items-center gap-2">
          <AlertTriangle className="w-5 h-5" /> Новий конфлікт
        </h3>
        <p className="text-xs text-text-muted">
          Принцип розподілу обов'язків (SoD) — це заборона одночасного володіння двома несумісними правами одним суб'єктом.
        </p>

        <div className="space-y-1">
          <label className="label">Дія A</label>
          <select
            className="input"
            value={actionA}
            onChange={(e) => setActionA(e.target.value as PermissionAction)}
          >
            {ACTIONS.map((a) => (
              <option key={a} value={a}>
                {a}
              </option>
            ))}
          </select>
          <label className="label">Ресурс A</label>
          <select
            className="input"
            required
            value={resourceAId}
            onChange={(e) => setResourceAId(e.target.value)}
          >
            <option value="">— виберіть —</option>
            {resources.map((r) => (
              <option key={r.id} value={r.id}>
                {r.name}
              </option>
            ))}
          </select>
        </div>

        <div className="text-center text-text-muted font-bold">⨯ несумісно з ⨯</div>

        <div className="space-y-1">
          <label className="label">Дія B</label>
          <select
            className="input"
            value={actionB}
            onChange={(e) => setActionB(e.target.value as PermissionAction)}
          >
            {ACTIONS.map((a) => (
              <option key={a} value={a}>
                {a}
              </option>
            ))}
          </select>
          <label className="label">Ресурс B</label>
          <select
            className="input"
            required
            value={resourceBId}
            onChange={(e) => setResourceBId(e.target.value)}
          >
            <option value="">— виберіть —</option>
            {resources.map((r) => (
              <option key={r.id} value={r.id}>
                {r.name}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="label">Опис</label>
          <textarea
            className="input min-h-[60px]"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
          />
        </div>
        <button type="submit" className="btn-primary w-full">
          <Plus className="w-4 h-4" /> Додати
        </button>
      </form>

      <div className="card lg:col-span-2 p-0 overflow-x-auto">
        {conflicts.length === 0 ? (
          <div className="p-6 text-center text-text-muted">Конфліктів не задано</div>
        ) : (
          <table className="w-full">
            <thead>
              <tr>
                <th className="table-th">Право A</th>
                <th className="table-th">Право B</th>
                <th className="table-th">Опис</th>
                <th className="table-th text-right">Дії</th>
              </tr>
            </thead>
            <tbody>
              {conflicts.map((c) => (
                <tr key={c.id} className="hover:bg-mundir-light/20">
                  <td className="table-td">
                    <span className="font-bold text-gold">{c.actionA}</span>{' '}
                    <span className="text-text-muted">на</span>{' '}
                    <span>{c.resourceAName}</span>
                  </td>
                  <td className="table-td">
                    <span className="font-bold text-gold">{c.actionB}</span>{' '}
                    <span className="text-text-muted">на</span>{' '}
                    <span>{c.resourceBName}</span>
                  </td>
                  <td className="table-td text-text-muted text-xs">{c.description}</td>
                  <td className="table-td text-right">
                    <button
                      onClick={() => {
                        if (confirm('Видалити цей конфлікт?')) remove.mutate(c.id)
                      }}
                      className="text-text-muted hover:text-crit-critical"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
