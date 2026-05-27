import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import toast from 'react-hot-toast'
import { Plus, Trash2 } from 'lucide-react'
import type { AccessModelType, ResourceCriticality, SubjectType } from '@/types'
import { useSystem, useCreateSystem, useUpdateSystem } from '@/hooks/useSystems'
import {
  useSubjects,
  useCreateSubject,
  useDeleteSubject,
} from '@/hooks/useSubjects'
import {
  useResources,
  useCreateResource,
  useDeleteResource,
} from '@/hooks/useResources'

const MODEL_TYPES: AccessModelType[] = ['DAC', 'MAC', 'RBAC', 'ABAC']
const SUBJECT_TYPES: SubjectType[] = ['USER', 'ROLE']
const CRITICALITIES: ResourceCriticality[] = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL']

const CRIT_COLOR: Record<ResourceCriticality, string> = {
  LOW: 'bg-[#1a3020] text-[#4CAF50]',
  MEDIUM: 'bg-[#3d3000] text-[#F39200]',
  HIGH: 'bg-[#3d2500] text-[#FF6F00]',
  CRITICAL: 'bg-[#3d1a1a] text-[#E53935]',
}

export function SystemBuilderPage() {
  const { id } = useParams<{ id: string }>()
  const systemId = id ? Number(id) : undefined
  const isEdit = !!systemId
  const nav = useNavigate()

  const { data: system } = useSystem(systemId)
  const create = useCreateSystem()
  const update = useUpdateSystem(systemId ?? 0)

  const [tab, setTab] = useState<'subjects' | 'resources' | 'settings'>(
    isEdit ? 'subjects' : 'settings'
  )

  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [modelType, setModelType] = useState<AccessModelType>('RBAC')

  useEffect(() => {
    if (system) {
      setName(system.name)
      setDescription(system.description ?? '')
      setModelType(system.modelType)
    }
  }, [system])

  const saveSettings = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      if (isEdit) {
        await update.mutateAsync({ name, description, modelType })
        toast.success('Збережено')
      } else {
        const created = await create.mutateAsync({ name, description, modelType })
        toast.success('Систему створено')
        nav(`/systems/${created.id}`, { replace: true })
      }
    } catch {
      toast.error('Не вдалося зберегти')
    }
  }

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-extrabold text-gold mb-1">
          {isEdit ? system?.name ?? 'Система' : 'Нова система'}
        </h1>
        <p className="text-text-muted">Конструктор схеми керування доступом</p>
      </header>

      <div className="flex border-b border-border">
        <TabButton active={tab === 'subjects'} onClick={() => setTab('subjects')} disabled={!isEdit}>
          Суб'єкти
        </TabButton>
        <TabButton active={tab === 'resources'} onClick={() => setTab('resources')} disabled={!isEdit}>
          Ресурси
        </TabButton>
        <TabButton active={tab === 'settings'} onClick={() => setTab('settings')}>
          Налаштування
        </TabButton>
      </div>

      {tab === 'settings' && (
        <form onSubmit={saveSettings} className="card max-w-2xl space-y-4">
          <div>
            <label className="label">Назва системи</label>
            <input
              className="input"
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
            />
          </div>
          <div>
            <label className="label">Опис</label>
            <textarea
              className="input min-h-[80px]"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>
          <div>
            <label className="label">Модель доступу</label>
            <select
              className="input"
              value={modelType}
              onChange={(e) => setModelType(e.target.value as AccessModelType)}
            >
              {MODEL_TYPES.map((m) => (
                <option key={m} value={m}>
                  {m}
                </option>
              ))}
            </select>
          </div>
          <div className="flex gap-2 justify-end">
            <button type="submit" className="btn-primary">
              {isEdit ? 'Зберегти' : 'Створити'}
            </button>
          </div>
        </form>
      )}

      {tab === 'subjects' && systemId && <SubjectsTab systemId={systemId} />}
      {tab === 'resources' && systemId && <ResourcesTab systemId={systemId} />}
    </div>
  )
}

function TabButton({
  active,
  disabled,
  onClick,
  children,
}: {
  active: boolean
  disabled?: boolean
  onClick: () => void
  children: React.ReactNode
}) {
  return (
    <button
      onClick={onClick}
      disabled={disabled}
      className={`px-5 py-3 text-sm font-semibold transition-colors border-b-2 ${
        disabled
          ? 'text-text-muted/40 cursor-not-allowed border-transparent'
          : active
            ? 'border-gold text-gold'
            : 'border-transparent text-text-muted hover:text-text-primary'
      }`}
    >
      {children}
    </button>
  )
}

function SubjectsTab({ systemId }: { systemId: number }) {
  const { data: subjects = [] } = useSubjects(systemId)
  const create = useCreateSubject(systemId)
  const remove = useDeleteSubject(systemId)

  const [name, setName] = useState('')
  const [type, setType] = useState<SubjectType>('USER')
  const [parentRoleId, setParentRoleId] = useState<string>('')
  const [description, setDescription] = useState('')

  const roles = subjects.filter((s) => s.type === 'ROLE')

  const onAdd = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      await create.mutateAsync({
        name,
        type,
        description,
        parentRoleId: parentRoleId ? Number(parentRoleId) : null,
      })
      setName('')
      setDescription('')
      setParentRoleId('')
      toast.success('Суб\'єкта додано')
    } catch {
      toast.error('Не вдалося додати')
    }
  }

  return (
    <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <form onSubmit={onAdd} className="card space-y-3 lg:col-span-1">
        <h3 className="text-lg font-bold text-gold">Новий суб'єкт</h3>
        <div>
          <label className="label">Назва</label>
          <input className="input" required value={name} onChange={(e) => setName(e.target.value)} />
        </div>
        <div>
          <label className="label">Тип</label>
          <select
            className="input"
            value={type}
            onChange={(e) => setType(e.target.value as SubjectType)}
          >
            {SUBJECT_TYPES.map((t) => (
              <option key={t} value={t}>
                {t}
              </option>
            ))}
          </select>
        </div>
        <div>
          <label className="label">Батьківська роль</label>
          <select
            className="input"
            value={parentRoleId}
            onChange={(e) => setParentRoleId(e.target.value)}
          >
            <option value="">— немає —</option>
            {roles.map((r) => (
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
        {subjects.length === 0 ? (
          <div className="p-6 text-center text-text-muted">Ще немає суб'єктів</div>
        ) : (
          <table className="w-full">
            <thead>
              <tr>
                <th className="table-th">Назва</th>
                <th className="table-th">Тип</th>
                <th className="table-th">Батьківська роль</th>
                <th className="table-th">Опис</th>
                <th className="table-th text-right">Дії</th>
              </tr>
            </thead>
            <tbody>
              {subjects.map((s) => (
                <tr key={s.id} className="hover:bg-mundir-light/30">
                  <td className="table-td font-medium">{s.name}</td>
                  <td className="table-td">
                    <span className="text-xs px-2 py-0.5 rounded bg-sky text-text-primary">
                      {s.type}
                    </span>
                  </td>
                  <td className="table-td text-text-muted">{s.parentRoleName ?? '—'}</td>
                  <td className="table-td text-text-muted">{s.description}</td>
                  <td className="table-td text-right">
                    <button
                      onClick={() => {
                        if (confirm(`Видалити "${s.name}"?`)) remove.mutate(s.id)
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

function ResourcesTab({ systemId }: { systemId: number }) {
  const { data: resources = [] } = useResources(systemId)
  const create = useCreateResource(systemId)
  const remove = useDeleteResource(systemId)

  const [name, setName] = useState('')
  const [criticality, setCriticality] = useState<ResourceCriticality>('MEDIUM')
  const [description, setDescription] = useState('')

  const onAdd = async (e: React.FormEvent) => {
    e.preventDefault()
    try {
      await create.mutateAsync({ name, description, criticality })
      setName('')
      setDescription('')
      setCriticality('MEDIUM')
      toast.success('Ресурс додано')
    } catch {
      toast.error('Не вдалося додати')
    }
  }

  return (
    <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <form onSubmit={onAdd} className="card space-y-3 lg:col-span-1">
        <h3 className="text-lg font-bold text-gold">Новий ресурс</h3>
        <div>
          <label className="label">Назва</label>
          <input className="input" required value={name} onChange={(e) => setName(e.target.value)} />
        </div>
        <div>
          <label className="label">Критичність</label>
          <select
            className="input"
            value={criticality}
            onChange={(e) => setCriticality(e.target.value as ResourceCriticality)}
          >
            {CRITICALITIES.map((c) => (
              <option key={c} value={c}>
                {c}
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
        {resources.length === 0 ? (
          <div className="p-6 text-center text-text-muted">Ще немає ресурсів</div>
        ) : (
          <table className="w-full">
            <thead>
              <tr>
                <th className="table-th">Назва</th>
                <th className="table-th">Критичність</th>
                <th className="table-th">Опис</th>
                <th className="table-th text-right">Дії</th>
              </tr>
            </thead>
            <tbody>
              {resources.map((r) => (
                <tr key={r.id} className="hover:bg-mundir-light/30">
                  <td className="table-td font-medium">{r.name}</td>
                  <td className="table-td">
                    <span
                      className={`text-xs px-2 py-0.5 rounded font-semibold ${CRIT_COLOR[r.criticality]}`}
                    >
                      {r.criticality}
                    </span>
                  </td>
                  <td className="table-td text-text-muted">{r.description}</td>
                  <td className="table-td text-right">
                    <button
                      onClick={() => {
                        if (confirm(`Видалити "${r.name}"?`)) remove.mutate(r.id)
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
