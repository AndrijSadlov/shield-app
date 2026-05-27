import type { PermissionAction, PermissionMatrix as Matrix } from '@/types'
import { useUpsertPermission, useDeletePermission } from '@/hooks/usePermissions'

const ACTIONS: PermissionAction[] = ['READ', 'WRITE', 'EXECUTE', 'DELETE', 'ADMIN']

const ACTION_BG: Record<PermissionAction, string> = {
  READ: 'bg-[#1a3020]',
  WRITE: 'bg-[#3d3000]',
  EXECUTE: 'bg-[#1c2a3d]',
  DELETE: 'bg-[#3d2500]',
  ADMIN: 'bg-[#3d1a1a]',
}

const ACTION_TEXT: Record<PermissionAction, string> = {
  READ: 'text-[#4CAF50]',
  WRITE: 'text-[#F39200]',
  EXECUTE: 'text-[#6B9FD4]',
  DELETE: 'text-[#FF6F00]',
  ADMIN: 'text-[#E53935]',
}

export function PermissionMatrix({ systemId, matrix }: { systemId: number; matrix: Matrix }) {
  const upsert = useUpsertPermission(systemId)
  const remove = useDeletePermission(systemId)

  const cellMap = new Map<string, { granted: boolean; permissionId: number | null }>()
  for (const c of matrix.cells) {
    cellMap.set(`${c.subjectId}:${c.resourceId}:${c.action}`, {
      granted: c.granted,
      permissionId: c.permissionId,
    })
  }

  const toggle = async (subjectId: number, resourceId: number, action: PermissionAction) => {
    const key = `${subjectId}:${resourceId}:${action}`
    const cell = cellMap.get(key)
    if (cell?.granted && cell.permissionId) {
      await remove.mutateAsync(cell.permissionId)
    } else {
      await upsert.mutateAsync({ subjectId, resourceId, action, granted: true })
    }
  }

  if (matrix.subjects.length === 0 || matrix.resources.length === 0) {
    return (
      <div className="card text-center py-12 text-text-muted">
        Додайте суб'єктів та ресурси, щоб переглянути матрицю прав
      </div>
    )
  }

  return (
    <div className="card p-0 overflow-x-auto">
      <table className="w-full text-xs">
        <thead>
          <tr>
            <th className="table-th sticky left-0 bg-mundir z-10">Суб'єкт</th>
            {matrix.resources.map((r) => (
              <th key={r.id} className="table-th text-center" colSpan={ACTIONS.length}>
                <div className="font-bold text-text-primary">{r.name}</div>
                <div className="text-[10px] font-normal opacity-60">{r.criticality}</div>
              </th>
            ))}
          </tr>
          <tr>
            <th className="table-th sticky left-0 bg-mundir z-10"></th>
            {matrix.resources.flatMap((r) =>
              ACTIONS.map((a) => (
                <th
                  key={`${r.id}-${a}`}
                  className={`table-th text-center text-[10px] ${ACTION_TEXT[a]}`}
                >
                  {a[0]}
                </th>
              ))
            )}
          </tr>
        </thead>
        <tbody>
          {matrix.subjects.map((s) => (
            <tr key={s.id} className="hover:bg-mundir-light/20">
              <td className="table-td font-medium sticky left-0 bg-surface">
                <div className="font-medium text-text-primary">{s.name}</div>
                <div className="text-[10px] text-text-muted">
                  {s.type}
                  {s.parentRoleName && ` ← ${s.parentRoleName}`}
                </div>
              </td>
              {matrix.resources.flatMap((r) =>
                ACTIONS.map((a) => {
                  const k = `${s.id}:${r.id}:${a}`
                  const cell = cellMap.get(k)
                  return (
                    <td
                      key={k}
                      className={`table-td text-center cursor-pointer transition-colors ${
                        cell?.granted ? ACTION_BG[a] : ''
                      } hover:bg-mundir-light`}
                      onClick={() => toggle(s.id, r.id, a)}
                    >
                      <div className={`w-4 h-4 mx-auto rounded ${
                        cell?.granted
                          ? `${ACTION_TEXT[a]} font-bold`
                          : 'border border-border'
                      }`}>
                        {cell?.granted ? '✓' : ''}
                      </div>
                    </td>
                  )
                })
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
