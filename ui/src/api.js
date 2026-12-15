const API_BASE = ''

async function apiFetch(path, options = {}) {
  const token = localStorage.getItem('parking_token')
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  }
  if (token) {
    headers['Authorization'] = `Bearer ${token}`
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  })

  if (!response.ok) {
    const errorBody = await response.text()
    let message
    try {
      const parsed = JSON.parse(errorBody)
      message = parsed.message || parsed.error || errorBody
    } catch {
      message = errorBody
    }
    throw new Error(message || `Request failed with status ${response.status}`)
  }

  const text = await response.text()
  if (!text) return null
  return JSON.parse(text)
}

export async function register(data) {
  return apiFetch('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function login(email, password) {
  return apiFetch('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ email, password }),
  })
}

export async function getMe() {
  return apiFetch('/api/auth/me')
}

export async function getZones() {
  return apiFetch('/api/zones')
}

export async function getVehicles() {
  return apiFetch('/api/vehicles')
}

export async function addVehicle(licensePlate) {
  return apiFetch('/api/vehicles', {
    method: 'POST',
    body: JSON.stringify({ licensePlate }),
  })
}

export async function deleteVehicle(id) {
  return apiFetch(`/api/vehicles/${id}`, {
    method: 'DELETE',
  })
}

export async function getSessions() {
  return apiFetch('/api/sessions')
}

export async function getActiveSessions() {
  return apiFetch('/api/sessions/active')
}

export async function createSession(data) {
  return apiFetch('/api/sessions', {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export async function retryPayment(sessionId) {
  return apiFetch(`/api/sessions/${sessionId}/retry-payment`, {
    method: 'POST',
  })
}
