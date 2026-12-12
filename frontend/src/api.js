// All calls to the backend go through this file.
const TOKEN_KEY = 'castcall_token'
const USER_KEY = 'castcall_user'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function getStoredUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY))
  } catch {
    return null
  }
}

export function saveSession(auth) {
  localStorage.setItem(TOKEN_KEY, auth.token)
  localStorage.setItem(
    USER_KEY,
    JSON.stringify({ name: auth.name, email: auth.email, role: auth.role }),
  )
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

async function request(path, { method = 'GET', body } = {}) {
  const headers = {}
  const token = getToken()
  if (token) headers.Authorization = `Bearer ${token}`

  let payload
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
    payload = JSON.stringify(body)
  }

  const res = await fetch(`/api${path}`, { method, headers, body: payload })

  if (!res.ok) {
    // Token expired or invalid: log out so the user can sign in again.
    if (res.status === 401 && token) {
      clearSession()
      window.location.href = '/login'
    }
    let message = `Something went wrong (${res.status})`
    try {
      const data = await res.json()
      message = data.message || message
    } catch {
      /* response had no JSON body */
    }
    const error = new Error(message)
    error.status = res.status
    throw error
  }
  return res.status === 204 ? null : res.json()
}

export const api = {
  login: (email, password) => request('/auth/login', { method: 'POST', body: { email, password } }),
  register: (name, email, password, role) =>
    request('/auth/register', { method: 'POST', body: { name, email, password, role } }),

  listCalls: () => request('/calls'),
  myCalls: () => request('/calls/mine'),
  createCall: (call) => request('/calls', { method: 'POST', body: call }),
  closeCall: (id) => request(`/calls/${id}/close`, { method: 'PATCH' }),

  getProfile: () => request('/profile/me'),
  saveProfile: (profile) => request('/profile/me', { method: 'PUT', body: profile }),

  apply: (callId, note) => request(`/calls/${callId}/audition`, { method: 'POST', body: { note } }),
  myAuditions: () => request('/auditions/me'),
  callAuditions: (callId) => request(`/calls/${callId}/auditions`),
  updateStatus: (id, status) =>
    request(`/auditions/${id}/status`, { method: 'PATCH', body: { status } }),
}
