import { defineStore } from 'pinia'
import { login, me, register, type AuthResponse } from '@/api/tastenote'
import type { UserSummary } from '@/api/types'

interface AuthState {
  token: string | null
  user: UserSummary | null
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: window.localStorage.getItem('tastenote_token'),
    user: loadUser()
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token && state.user)
  },
  actions: {
    applySession(session: AuthResponse) {
      this.token = session.token
      this.user = session.user
      window.localStorage.setItem('tastenote_token', session.token)
      window.localStorage.setItem('tastenote_user', JSON.stringify(session.user))
    },
    async login(username: string, password: string) {
      this.applySession(await login(username, password))
    },
    async register(username: string, password: string, nickname: string) {
      this.applySession(await register(username, password, nickname))
    },
    async refresh() {
      if (!this.token) return
      this.user = await me()
      window.localStorage.setItem('tastenote_user', JSON.stringify(this.user))
    },
    setUser(user: UserSummary) {
      this.user = user
      window.localStorage.setItem('tastenote_user', JSON.stringify(user))
    },
    logout() {
      this.token = null
      this.user = null
      window.localStorage.removeItem('tastenote_token')
      window.localStorage.removeItem('tastenote_user')
    }
  }
})

function loadUser(): UserSummary | null {
  const raw = window.localStorage.getItem('tastenote_user')
  if (!raw) return null
  try {
    return JSON.parse(raw) as UserSummary
  } catch {
    window.localStorage.removeItem('tastenote_user')
    return null
  }
}
