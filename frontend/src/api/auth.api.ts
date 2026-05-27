import { api } from './axios'
import type { LoginResponse } from '@/types'

export const authApi = {
  login: (username: string, password: string) =>
    api.post<LoginResponse>('/auth/login', { username, password }).then((r) => r.data),
  register: (username: string, password: string, fullName?: string) =>
    api.post<LoginResponse>('/auth/register', { username, password, fullName }).then((r) => r.data),
}
