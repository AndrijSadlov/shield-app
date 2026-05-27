import { Link } from 'react-router-dom'
import { Server, Activity, Gauge, AlertOctagon } from 'lucide-react'
import { useSystems } from '@/hooks/useSystems'
import { ResilienceBadge } from '@/components/common/ResilienceBadge'
import { EmptyState } from '@/components/common/EmptyState'

export function DashboardPage() {
  const { data: systems = [], isLoading } = useSystems()

  const totalSystems = systems.length
  const assessedSystems = systems.filter((s) => s.lastScore != null)
  const avgScore =
    assessedSystems.length === 0
      ? 0
      : assessedSystems.reduce((acc, s) => acc + (s.lastScore ?? 0), 0) / assessedSystems.length
  const lowResilience = systems.filter((s) => s.lastResilienceLevel === 'LOW').length
  const lastAssessment = systems
    .map((s) => ({ s, t: s.updatedAt }))
    .sort((a, b) => (a.t < b.t ? 1 : -1))[0]?.s

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-extrabold text-gold mb-1">Дашборд</h1>
        <p className="text-text-muted">Огляд інформаційних систем та результатів оцінювання</p>
      </header>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard icon={<Server />} label="Систем у роботі" value={String(totalSystems)} />
        <StatCard
          icon={<Activity />}
          label="Останнє оцінювання"
          value={lastAssessment?.name ?? '—'}
          sub={
            lastAssessment?.lastScore != null
              ? `Score ${lastAssessment.lastScore.toFixed(1)}`
              : 'Немає даних'
          }
        />
        <StatCard
          icon={<Gauge />}
          label="Середній Score"
          value={assessedSystems.length === 0 ? '—' : avgScore.toFixed(1)}
        />
        <StatCard
          icon={<AlertOctagon />}
          label="Систем з низькою стійкістю"
          value={String(lowResilience)}
          danger={lowResilience > 0}
        />
      </div>

      <section>
        <h2 className="text-xl font-bold text-text-primary mb-3">Мої системи</h2>
        {isLoading ? (
          <div className="card text-text-muted">Завантаження…</div>
        ) : systems.length === 0 ? (
          <EmptyState
            title="Поки немає жодної системи"
            description="Створіть першу інформаційну систему і додайте суб'єктів та ресурси"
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
                  <th className="table-th">Система</th>
                  <th className="table-th">Модель</th>
                  <th className="table-th">Суб'єктів</th>
                  <th className="table-th">Ресурсів</th>
                  <th className="table-th">Score</th>
                  <th className="table-th">Стійкість</th>
                </tr>
              </thead>
              <tbody>
                {systems.map((s) => (
                  <tr key={s.id} className="hover:bg-mundir-light/30">
                    <td className="table-td">
                      <Link to={`/systems/${s.id}`} className="text-gold hover:underline font-medium">
                        {s.name}
                      </Link>
                    </td>
                    <td className="table-td">{s.modelType}</td>
                    <td className="table-td">{s.subjectsCount}</td>
                    <td className="table-td">{s.resourcesCount}</td>
                    <td className="table-td">{s.lastScore?.toFixed(1) ?? '—'}</td>
                    <td className="table-td">
                      {s.lastResilienceLevel ? (
                        <ResilienceBadge level={s.lastResilienceLevel} size="sm" />
                      ) : (
                        <span className="text-text-muted text-xs">не оцінено</span>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  )
}

function StatCard({
  icon,
  label,
  value,
  sub,
  danger,
}: {
  icon: React.ReactNode
  label: string
  value: string
  sub?: string
  danger?: boolean
}) {
  return (
    <div className="card flex items-center gap-4">
      <div
        className={`w-12 h-12 rounded flex items-center justify-center ${
          danger ? 'bg-[#3d1a1a] text-[#E53935]' : 'bg-mundir-dark text-gold'
        }`}
      >
        {icon}
      </div>
      <div className="min-w-0">
        <div className="text-xs uppercase text-text-muted tracking-wider">{label}</div>
        <div className="text-xl font-bold text-text-primary truncate">{value}</div>
        {sub && <div className="text-xs text-text-muted">{sub}</div>}
      </div>
    </div>
  )
}
