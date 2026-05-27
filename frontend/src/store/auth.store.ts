import { create } from 'zustand'
import { persist } from 'zustand/middleware'

interface AuthState {
  token: string | null
  userId: number | null
  username: string | null
  fullName: string | null
  setAuth: (data: { token: string; userId: number; username: string; fullName: string }) => void
  logout: () => void
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set) => ({
      token: null,
      userId: null,
      username: null,
      fullName: null,
      setAuth: (data) => set({ ...data }),
      logout: () => set({ token: null, userId: null, username: null, fullName: null }),
    }),
    { name: 'shield-auth' }
  )
)
