import { useParams } from 'react-router-dom'
import { useState } from 'react'
import toast from 'react-hot-toast'
import { Activity, Download } from 'lucide-react'
import {
  Radar,
  RadarChart,
  PolarGrid,
  PolarAngleAxis,
  PolarRadiusAxis,
  ResponsiveContainer,
} from 'recharts'
import { useAssessments, useRunAssessment } from '@/hooks/useAssessment'
import { useSystem } from '@/hooks/useSystems'
import { ResilienceBadge } from '@/components/common/ResilienceBadge'
import { MetricBar } from '@/components/common/MetricBar'
import { reportApi } from '@/api/report.api'
import type { Assessment, AssessmentItem } from '@/types'

export function AssessmentPage() {
  const { id } = useParams<{ id: string }>()
  const systemId = Number(id)
  const { data: system } = useSystem(systemId)
  const { data: history = [] } = useAssessments(systemId)
  const run = useRunAssessment(systemId)
  const [current, setCurrent] = useState<Assessment | null>(null)

  const display = current ?? history[0] ?? null

  const handleRun = async () => {
    try {
      const result = await run.mutateAsync()
      setCurrent(result)
      toast.success('Оцінювання завершено')
    } catch {
      toast.error('Не вдалося виконати оцінювання')
    }
  }

  const handleDownload = async () => {
    if (!display) return
    try {
      await reportApi.download(systemId, display.id)
    } catch {
      toast.error('Не вдалося завантажити PDF')
    }
  }

  return (
    <div className="space-y-6">
      <header className="flex items-center justify-between flex-wrap gap-4">
        <div>
          <h1 className="text-3xl font-extrabold text-gold mb-1">Оцінювання стійкості</h1>
          <p className="text-text-muted">{system?.name}</p>
        </div>
        <div className="flex gap-2">
          {display && (
            <button onClick={handleDownload} className="btn-secondary">
              <Download className="w-4 h-4" /> Завантажити PDF
            </button>
          )}
          <button onClick={handleRun} className="btn-primary" disabled={run.isPending}>
            <Activity className="w-4 h-4" />
            {run.isPending ? 'Розрахунок…' : 'Запустити оцінювання'}
          </button>
        </div>
      </header>

      {!display ? (
        <div className="card text-center py-16">
          <Activity className="w-12 h-12 text-gold mx-auto mb-3" />
          <h3 className="text-lg font-bold text-text-primary mb-2">Оцінювання ще не виконувалося</h3>
          <p className="text-text-muted mb-4">
            Натисніть «Запустити оцінювання», щоб обчислити всі метрики стійкості
          </p>
        </div>
      ) : (
        <>
          <ScoreOverview assessment={display} />
          <RadarOverview items={display.items} />
          <MetricCards items={display.items} />
          <HistoryTable history={history} onSelect={setCurrent} selectedId={display.id} />
        </>
      )}
    </div>
  )
}

function ScoreOverview({ assessment }: { assessment: Assessment }) {
  return (
    <div className="card flex items-center justify-between flex-wrap gap-6">
      <div>
        <div className="text-xs uppercase text-text-muted mb-1">Загальна оцінка</div>
        <div className="text-6xl font-extrabold text-gold">
          {assessment.overallScore.toFixed(1)}
          <span className="text-2xl text-text-muted"> / 100</span>
        </div>
      </div>
      <div className="flex flex-col items-end gap-2">
        <div className="text-xs uppercase text-text-muted">Рівень стійкості</div>
        <ResilienceBadge level={assessment.resilienceLevel} size="lg" />
        <div className="text-xs text-text-muted">
          {new Date(assessment.createdAt).toLocaleString('uk-UA')}
          {assessment.createdByName && ` · ${assessment.createdByName}`}
        </div>
      </div>
    </div>
  )
}

function RadarOverview({ items }: { items: AssessmentItem[] }) {
  const data = items.map((it) => ({
    metric: it.metricCode,
    score: Number(((it.score / it.weight) || 0).toFixed(2)),
    fullName: it.metricName,
  }))

  return (
    <div className="card">
      <h3 className="text-lg font-bold text-text-primary mb-3">Профіль метрик</h3>
      <div style={{ width: '100%', height: 360 }}>
        <ResponsiveContainer>
          <RadarChart data={data}>
            <PolarGrid stroke="#3d3a2a" />
            <PolarAngleAxis
              dataKey="metric"
              tick={{ fill: '#A89F8C', fontSize: 12, fontWeight: 600 }}
            />
            <PolarRadiusAxis
              angle={90}
              domain={[0, 100]}
              tick={{ fill: '#A89F8C', fontSize: 10 }}
              stroke="#3d3a2a"
            />
            <Radar
              name="Penalty"
              dataKey="score"
              stroke="#F39200"
              fill="#F39200"
              fillOpacity={0.3}
            />
          </RadarChart>
        </ResponsiveContainer>
      </div>
      <p className="text-xs text-text-muted mt-2">
        Чим менша область — тим краща стійкість (менше штрафів за метриками)
      </p>
    </div>
  )
}

function MetricCards({ items }: { items: AssessmentItem[] }) {
  return (
    <div className="grid grid-cols-1 lg:grid-cols-2 gap-4">
      {items.map((it) => (
        <MetricCard key={it.metricCode} item={it} />
      ))}
    </div>
  )
}

function MetricCard({ item }: { item: AssessmentItem }) {
  const normalized = (item.score / item.weight) || 0
  let parsed: any = null
  try {
    parsed = JSON.parse(item.details)
  } catch {
    /* ignore */
  }

  return (
    <div className="card">
      <div className="flex items-center justify-between mb-2">
        <div>
          <div className="text-xs uppercase text-text-muted tracking-wider">{item.metricCode}</div>
          <div className="text-lg font-bold text-text-primary">{item.metricName}</div>
        </div>
        <div className="text-right text-xs text-text-muted">
          вага {item.weight.toFixed(2)} <br />
          штраф {item.score.toFixed(2)}
        </div>
      </div>
      <MetricBar value={normalized} max={100} />
      <div className="mt-3 text-xs">
        <div className="text-text-muted">
          Сире значення: <span className="text-text-primary font-mono">{item.rawValue.toFixed(3)}</span>
        </div>
        {parsed && <DetailsBlock details={parsed} />}
      </div>
    </div>
  )
}

function DetailsBlock({ details }: { details: Record<string, any> }) {
  const interesting = Object.entries(details).filter(([_, v]) => {
    if (Array.isArray(v)) return v.length > 0
    if (v && typeof v === 'object') return Object.keys(v).length > 0
    return v != null
  })
  if (interesting.length === 0) return null
  return (
    <div className="mt-2 pt-2 border-t border-border space-y-1">
      {interesting.map(([k, v]) => (
        <div key={k} className="flex gap-2 items-start">
          <span className="text-text-muted">{k}:</span>
          <span className="text-text-primary font-mono break-all">{formatVal(v)}</span>
        </div>
      ))}
    </div>
  )
}

function formatVal(v: any): string {
  if (v == null) return '—'
  if (Array.isArray(v)) {
    if (v.length === 0) return '—'
    if (typeof v[0] === 'string' || typeof v[0] === 'number') return v.join(', ')
    return v.map((x) => JSON.stringify(x)).join('; ')
  }
  if (typeof v === 'object') return JSON.stringify(v)
  return String(v)
}

function HistoryTable({
  history,
  onSelect,
  selectedId,
}: {
  history: Assessment[]
  onSelect: (a: Assessment) => void
  selectedId: number
}) {
  if (history.length <= 1) return null
  return (
    <div className="card p-0 overflow-x-auto">
      <div className="px-4 py-3 border-b border-border">
        <h3 className="text-sm font-bold text-text-primary">Історія оцінювань</h3>
      </div>
      <table className="w-full text-sm">
        <thead>
          <tr>
            <th className="table-th">Дата</th>
            <th className="table-th">Score</th>
            <th className="table-th">Стійкість</th>
            <th className="table-th">Аналітик</th>
            <th className="table-th text-right">Дії</th>
          </tr>
        </thead>
        <tbody>
          {history.map((a) => (
            <tr
              key={a.id}
              className={`hover:bg-mundir-light/30 ${a.id === selectedId ? 'bg-mundir-light/20' : ''}`}
            >
              <td className="table-td text-text-muted">
                {new Date(a.createdAt).toLocaleString('uk-UA')}
              </td>
              <td className="table-td font-bold">{a.overallScore.toFixed(1)}</td>
              <td className="table-td">
                <ResilienceBadge level={a.resilienceLevel} size="sm" />
              </td>
              <td className="table-td text-text-muted">{a.createdByName ?? '—'}</td>
              <td className="table-td text-right">
                <button
                  onClick={() => onSelect(a)}
                  className="text-xs text-gold hover:underline"
                >
                  Показати
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
