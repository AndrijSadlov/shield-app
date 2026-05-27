import { Link, useNavigate } from 'react-router-dom'
import { Plus, Trash2, Edit3, Activity } from 'lucide-react'
import { useState } from 'react'
import toast from 'react-hot-toast'
import { useSystems, useDeleteSystem } from '@/hooks/useSystems'
import { ResilienceBadge } from '@/components/common/ResilienceBadge'
import { EmptyState } from '@/components/common/EmptyState'
import { ConfirmDialog } from '@/components/common/ConfirmDialog'

export function SystemsPage() {
  const { data: systems = [], isLoading } = useSystems()
  const remove = useDeleteSystem()
  const nav = useNavigate()
  const [pendingDelete, setPendingDelete] = useState<{ id: number; name: string } | null>(null)

  const handleDelete = async () => {
    if (!pendingDelete) return
    try {
      await remove.mutateAsync(pendingDelete.id)
      toast.success('Систему видалено')
    } catch {
      toast.error('Не вдалося видалити')
    } finally {
      setPendingDelete(null)
    }
  }

  return (
    <div className="space-y-6">
      <header className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-extrabold text-gold mb-1">Системи</h1>
          <p className="text-text-muted">Інформаційні системи для оцінювання</p>
        </div>
        <Link to="/systems/new" className="btn-primary">
          <Plus className="w-4 h-4" /> Нова система
        </Link>
      </header>

      {isLoading ? (
        <div className="card text-text-muted">Завантаження…</div>
      ) : systems.length === 0 ? (
        <EmptyState
          title="Поки немає жодної системи"
          description="Створіть першу інформаційну систему"
          action={
            <Link to="/systems/new" className="btn-primary inline-flex">
              Нова система
            </Link>
          }
        />
      ) : (
        <div className="card overflow-x-auto p-0">
          <table className="w-full">
            <thead>
              <tr>
                <th className="table-th">Назва</th>
                <th className="table-th">Модель</th>
                <th className="table-th">Суб'єктів</th>
                <th className="table-th">Ресурсів</th>
                <th className="table-th">Останній Score</th>
                <th className="table-th">Оновлено</th>
                <th className="table-th text-right">Дії</th>
              </tr>
            </thead>
            <tbody>
              {systems.map((s) => (
                <tr key={s.id} className="hover:bg-mundir-light/30">
                  <td className="table-td">
                    <Link
                      to={`/systems/${s.id}`}
                      className="text-gold hover:underline font-medium"
                    >
                      {s.name}
                    </Link>
                    {s.description && (
                      <div className="text-xs text-text-muted">{s.description}</div>
                    )}
                  </td>
                  <td className="table-td">{s.modelType}</td>
                  <td className="table-td">{s.subjectsCount}</td>
                  <td className="table-td">{s.resourcesCount}</td>
                  <td className="table-td">
                    {s.lastScore != null ? (
                      <span className="flex items-center gap-2">
                        <span className="font-bold">{s.lastScore.toFixed(1)}</span>
                        {s.lastResilienceLevel && (
                          <ResilienceBadge level={s.lastResilienceLevel} size="sm" />
                        )}
                      </span>
                    ) : (
                      <span className="text-text-muted text-xs">не оцінено</span>
                    )}
                  </td>
                  <td className="table-td text-text-muted text-xs">
                    {new Date(s.updatedAt).toLocaleString('uk-UA')}
                  </td>
                  <td className="table-td text-right">
                    <div className="flex justify-end gap-2">
                      <button
                        title="Запустити оцінювання"
                        onClick={() => nav(`/systems/${s.id}/assess`)}
                        className="text-text-muted hover:text-gold"
                      >
                        <Activity className="w-4 h-4" />
                      </button>
                      <button
                        title="Редагувати"
                        onClick={() => nav(`/systems/${s.id}`)}
                        className="text-text-muted hover:text-gold"
                      >
                        <Edit3 className="w-4 h-4" />
                      </button>
                      <button
                        title="Видалити"
                        onClick={() => setPendingDelete({ id: s.id, name: s.name })}
                        className="text-text-muted hover:text-crit-critical"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <ConfirmDialog
        open={!!pendingDelete}
        title="Видалити систему?"
        message={`Це видалить «${pendingDelete?.name}» разом з усіма суб'єктами, ресурсами, правами, конфліктами та оцінюваннями. Дію не можна скасувати.`}
        confirmLabel="Видалити"
        onConfirm={handleDelete}
        onCancel={() => setPendingDelete(null)}
      />
    </div>
  )
}
