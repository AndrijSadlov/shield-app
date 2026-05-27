import { useParams } from 'react-router-dom'
import { usePermissionMatrix } from '@/hooks/usePermissions'
import { PermissionMatrix } from '@/components/matrix/PermissionMatrix'

export function PermissionMatrixPage() {
  const { id } = useParams<{ id: string }>()
  const systemId = Number(id)
  const { data: matrix, isLoading } = usePermissionMatrix(systemId)

  return (
    <div className="space-y-6">
      <header>
        <h1 className="text-3xl font-extrabold text-gold mb-1">Матриця прав</h1>
        <p className="text-text-muted">
          Натисніть на клітинку щоб надати або відкликати право. R=READ, W=WRITE, E=EXECUTE, D=DELETE, A=ADMIN
        </p>
      </header>

      <div className="flex gap-4 text-xs flex-wrap">
        <Legend color="text-[#4CAF50]" label="READ" />
        <Legend color="text-[#F39200]" label="WRITE" />
        <Legend color="text-[#6B9FD4]" label="EXECUTE" />
        <Legend color="text-[#FF6F00]" label="DELETE" />
        <Legend color="text-[#E53935]" label="ADMIN" />
      </div>

      {isLoading ? (
        <div className="card text-text-muted">Завантаження…</div>
      ) : matrix ? (
        <PermissionMatrix systemId={systemId} matrix={matrix} />
      ) : null}
    </div>
  )
}

function Legend({ color, label }: { color: string; label: string }) {
  return (
    <span className={`flex items-center gap-1 ${color}`}>
      <span className="w-3 h-3 rounded border border-current"></span>
      {label}
    </span>
  )
}
