import { createContext, useContext, useState, useEffect } from 'react'

const AuthContext = createContext(null)

function loadToken() {
  try { return localStorage.getItem('parking_token') || null } catch { return null }
}

function loadUser() {
  try { const u = localStorage.getItem('parking_user'); return u ? JSON.parse(u) : null } catch { return null }
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(loadToken)
  const [user, setUser] = useState(loadUser)

  const login = (newToken, newUser) => {
    setToken(newToken)
    setUser(newUser)
    localStorage.setItem('parking_token', newToken)
    localStorage.setItem('parking_user', JSON.stringify(newUser))
  }

  const logout = () => {
    setToken(null)
    setUser(null)
    localStorage.removeItem('parking_token')
    localStorage.removeItem('parking_user')
  }

  const isAuthenticated = !!token

  return (
    <AuthContext.Provider value={{ token, user, login, logout, isAuthenticated }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }
  return context
}
