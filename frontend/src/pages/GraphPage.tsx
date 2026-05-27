import { useParams } from 'react-router-dom'
import { useGraph } from '@/hooks/useGraph'
import { AccessGraph } from '@/components/graph/AccessGraph'

export function GraphPage() {
  const { id } = useParams<{ id: string }>()
  const { data, isLoading } = useGraph(Number(id))

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-extrabold text-gold mb-1">Граф доступу</h1>
        <p className="text-text-muted">Візуальне представлення суб'єктів, ресурсів та зв'язків між ними</p>
      </header>

      <div className="flex gap-4 text-xs flex-wrap">
        <Legend bg="#293757" border="#6B9FD4" label="USER" />
        <Legend bg="#4D4634" border="#F39200" label="ROLE" />
        <Legend bg="#3d1a1a" border="#E53935" label="CRITICAL" />
        <Legend bg="#3d2500" border="#FF6F00" label="HIGH" />
        <Legend bg="#3d3000" border="#F39200" label="MEDIUM" />
        <Legend bg="#1a3020" border="#4CAF50" label="LOW" />
      </div>

      {isLoading ? (
        <div className="card text-text-muted">Завантаження…</div>
      ) : data ? (
        <AccessGraph data={data} />
      ) : null}
    </div>
  )
}

function Legend({ bg, border, label }: { bg: string; border: string; label: string }) {
  return (
    <span className="flex items-center gap-1 text-text-muted">
      <span
        className="w-3 h-3 rounded"
        style={{ background: bg, border: `2px solid ${border}` }}
      ></span>
      {label}
    </span>
  )
}
