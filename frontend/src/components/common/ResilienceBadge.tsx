import type { ResilienceLevel } from '@/types'
import { cn } from '@/lib/cn'

const META: Record<ResilienceLevel, { bg: string; fg: string; label: string }> = {
  HIGH: { bg: 'bg-[#1a3020]', fg: 'text-[#4CAF50]', label: 'ВИСОКИЙ' },
  MEDIUM: { bg: 'bg-[#3d2e00]', fg: 'text-[#F39200]', label: 'СЕРЕДНІЙ' },
  LOW: { bg: 'bg-[#3d1a1a]', fg: 'text-[#E53935]', label: 'НИЗЬКИЙ' },
}

export function ResilienceBadge({
  level,
  size = 'md',
  className,
}: {
  level: ResilienceLevel
  size?: 'sm' | 'md' | 'lg'
  className?: string
}) {
  const meta = META[level]
  const padding = size === 'sm' ? 'px-2 py-0.5 text-xs' : size === 'lg' ? 'px-4 py-2 text-base' : 'px-3 py-1 text-sm'
  return (
    <span
      className={cn(
        'inline-flex items-center font-bold rounded uppercase tracking-wide',
        meta.bg,
        meta.fg,
        padding,
        className
      )}
    >
      {meta.label}
    </span>
  )
}
