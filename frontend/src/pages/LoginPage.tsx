import { useState } from 'react'
import { useNavigate, Navigate } from 'react-router-dom'
import { Shield } from 'lucide-react'
import toast from 'react-hot-toast'
import { authApi } from '@/api/auth.api'
import { useAuthStore } from '@/store/auth.store'

export function LoginPage() {
  const [mode, setMode] = useState<'login' | 'register'>('login')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [fullName, setFullName] = useState('')
  const [loading, setLoading] = useState(false)
  const setAuth = useAuthStore((s) => s.setAuth)
  const token = useAuthStore((s) => s.token)
  const nav = useNavigate()

  if (token) return <Navigate to="/dashboard" replace />

  const onSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setLoading(true)
    try {
      const data =
        mode === 'login'
          ? await authApi.login(username, password)
          : await authApi.register(username, password, fullName || undefined)
      setAuth(data)
      toast.success(mode === 'login' ? 'Вхід виконано' : 'Реєстрація успішна')
      nav('/dashboard', { replace: true })
    } catch (err: any) {
      toast.error(err?.response?.data?.message ?? 'Помилка авторизації')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-mundir-dark px-4">
      <div className="w-full max-w-md">
        <div className="text-center mb-8">
          <Shield className="w-14 h-14 text-gold mx-auto mb-3" strokeWidth={2.5} />
          <h1 className="text-4xl font-extrabold text-gold tracking-wider">SHIELD</h1>
          <p className="text-text-muted mt-2 text-sm">
            Оцінювання стійкості схеми керування доступом
          </p>
        </div>

        <form onSubmit={onSubmit} className="card space-y-4">
          <div className="flex border border-border rounded overflow-hidden">
            <button
              type="button"
              onClick={() => setMode('login')}
              className={`flex-1 py-2 text-sm font-semibold transition-colors ${
                mode === 'login' ? 'bg-gold text-mundir-dark' : 'bg-surface text-text-muted'
              }`}
            >
              Увійти
            </button>
            <button
              type="button"
              onClick={() => setMode('register')}
              className={`flex-1 py-2 text-sm font-semibold transition-colors ${
                mode === 'register' ? 'bg-gold text-mundir-dark' : 'bg-surface text-text-muted'
              }`}
            >
              Реєстрація
            </button>
          </div>

          <div>
            <label className="label">Логін</label>
            <input
              className="input"
              required
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              autoComplete="username"
            />
          </div>

          <div>
            <label className="label">Пароль</label>
            <input
              type="password"
              className="input"
              required
              minLength={6}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
            />
          </div>

          {mode === 'register' && (
            <div>
              <label className="label">ПІБ</label>
              <input
                className="input"
                value={fullName}
                onChange={(e) => setFullName(e.target.value)}
              />
            </div>
          )}

          <button type="submit" className="btn-primary w-full" disabled={loading}>
            {loading ? 'Зачекайте…' : mode === 'login' ? 'Увійти' : 'Зареєструватись'}
          </button>

          {mode === 'login' && (
            <p className="text-xs text-text-muted text-center">
              Тестовий акаунт: <span className="text-gold">demo / demo123</span>
            </p>
          )}
        </form>
      </div>
    </div>
  )
}
