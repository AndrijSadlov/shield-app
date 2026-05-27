import { NavLink, useNavigate, useParams } from 'react-router-dom'
import { Shield, LayoutDashboard, Server, Settings, Grid3x3, AlertTriangle, Network, Activity, LogOut } from 'lucide-react'
import { cn } from '@/lib/cn'
import { useAuthStore } from '@/store/auth.store'

const baseLinks = [
  { to: '/dashboard', label: 'Дашборд', icon: LayoutDashboard },
  { to: '/systems', label: 'Системи', icon: Server },
]

export function Sidebar() {
  const { id } = useParams<{ id: string }>()
  const showSystemMenu = !!id

  return (
    <aside className="w-64 shrink-0 bg-mundir flex flex-col border-r border-mundir-light">
      <div className="px-5 py-6 border-b border-mundir-light flex items-center gap-3">
        <Shield className="w-8 h-8 text-gold" strokeWidth={2.5} />
        <div>
          <div className="text-2xl font-extrabold text-gold tracking-wider">SHIELD</div>
          <div className="text-xs text-text-muted">Оцінювання стійкості</div>
        </div>
      </div>

      <nav className="flex-1 px-3 py-4 space-y-1 overflow-y-auto">
        {baseLinks.map(({ to, label, icon: Icon }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              cn(
                'flex items-center gap-3 px-3 py-2 rounded text-sm font-medium transition-colors',
                isActive
                  ? 'bg-gold text-mundir-dark'
                  : 'text-text-primary hover:bg-mundir-light'
              )
            }
          >
            <Icon className="w-4 h-4" />
            {label}
          </NavLink>
        ))}

        {showSystemMenu && (
          <>
            <div className="px-3 pt-6 pb-2 text-xs uppercase text-text-muted font-semibold">
              Активна система
            </div>
            <NavSystemLink to={`/systems/${id}`} icon={Settings} label="Конструктор" />
            <NavSystemLink to={`/systems/${id}/matrix`} icon={Grid3x3} label="Матриця прав" />
            <NavSystemLink to={`/systems/${id}/sod`} icon={AlertTriangle} label="SoD конфлікти" />
            <NavSystemLink to={`/systems/${id}/graph`} icon={Network} label="Граф доступу" />
            <NavSystemLink to={`/systems/${id}/assess`} icon={Activity} label="Оцінювання" />
          </>
        )}
      </nav>

      <UserBlock />
    </aside>
  )
}

function NavSystemLink({
  to,
  icon: Icon,
  label,
}: {
  to: string
  icon: typeof Shield
  label: string
}) {
  return (
    <NavLink
      to={to}
      end
      className={({ isActive }) =>
        cn(
          'flex items-center gap-3 px-3 py-2 rounded text-sm font-medium transition-colors',
          isActive
            ? 'bg-gold text-mundir-dark'
            : 'text-text-primary hover:bg-mundir-light'
        )
      }
    >
      <Icon className="w-4 h-4" />
      {label}
    </NavLink>
  )
}

function UserBlock() {
  const { fullName, username, logout } = useAuthStore()
  const nav = useNavigate()
  return (
    <div className="px-4 py-4 border-t border-mundir-light">
      <div className="text-sm text-text-primary font-medium truncate">{fullName ?? username}</div>
      <div className="text-xs text-text-muted truncate mb-3">@{username}</div>
      <button
        onClick={() => {
          logout()
          nav('/login', { replace: true })
        }}
        className="flex items-center gap-2 text-xs text-text-muted hover:text-gold transition-colors"
      >
        <LogOut className="w-3 h-3" /> Вийти
      </button>
    </div>
  )
}
