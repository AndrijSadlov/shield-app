import { cn } from '@/lib/cn'

export function MetricBar({ value, max = 100 }: { value: number; max?: number }) {
  const pct = Math.max(0, Math.min(100, (value / max) * 100))
  const color =
    pct <= 30 ? 'bg-[#4CAF50]' : pct <= 60 ? 'bg-[#F39200]' : 'bg-[#E53935]'
  return (
    <div className="w-full">
      <div className="h-2 w-full bg-mundir-dark border border-border rounded overflow-hidden">
        <div
          className={cn('h-full transition-all', color)}
          style={{ width: `${pct}%` }}
        />
      </div>
      <div className="text-xs text-text-muted mt-1">
        {value.toFixed(2)} / {max}
      </div>
    </div>
  )
}
