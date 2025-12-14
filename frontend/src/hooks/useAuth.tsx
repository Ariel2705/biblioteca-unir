import React, { useState, useEffect, createContext, useContext } from 'react'
import { me as meApi } from '../services/authService'

type AuthContextType = {
  token: string | null
  user: any | null
  login: (t: string) => void
  logout: () => void
}

const AuthContext = createContext<AuthContextType>({ token: null, user: null, login: () => {}, logout: () => {} })

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [token, setToken] = useState<string | null>(localStorage.getItem('token'))
  const [user, setUser] = useState<any | null>(null)

  useEffect(() => {
    if (token) {
      localStorage.setItem('token', token)
      // fetch current user
      meApi().then(r => setUser(r.data)).catch(() => setUser(null))
    } else {
      localStorage.removeItem('token')
      setUser(null)
    }
  }, [token])

  const login = (t: string) => setToken(t)
  const logout = () => { setToken(null); setUser(null) }

  return (
    <AuthContext.Provider value={{ token, user, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  return useContext(AuthContext)
}
