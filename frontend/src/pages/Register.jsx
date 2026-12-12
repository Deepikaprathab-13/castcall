import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api.js'
import { useAuth } from '../AuthContext.jsx'

export default function Register() {
  const { signIn } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '', role: 'ACTOR' })
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const update = (field) => (event) => setForm({ ...form, [field]: event.target.value })

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      const auth = await api.register(form.name, form.email, form.password, form.role)
      signIn(auth)
      // Actors build their profile first; directors go straight to posting calls.
      navigate(auth.role === 'DIRECTOR' ? '/director' : '/profile')
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="card auth-card">
      <h1>Create an account</h1>
      <form onSubmit={submit}>
        <div className="role-switch">
          <label className={form.role === 'ACTOR' ? 'role-option active' : 'role-option'}>
            <input
              type="radio"
              name="role"
              value="ACTOR"
              checked={form.role === 'ACTOR'}
              onChange={update('role')}
            />
            I am an actor
          </label>
          <label className={form.role === 'DIRECTOR' ? 'role-option active' : 'role-option'}>
            <input
              type="radio"
              name="role"
              value="DIRECTOR"
              checked={form.role === 'DIRECTOR'}
              onChange={update('role')}
            />
            I am a director
          </label>
        </div>
        <label>
          Full name
          <input value={form.name} onChange={update('name')} required />
        </label>
        <label>
          Email
          <input type="email" value={form.email} onChange={update('email')} required />
        </label>
        <label>
          Password (min 6 characters)
          <input
            type="password"
            value={form.password}
            onChange={update('password')}
            minLength={6}
            required
          />
        </label>
        {error && <p className="error">{error}</p>}
        <button className="btn btn-primary btn-block" disabled={loading}>
          {loading ? 'Creating...' : 'Sign up'}
        </button>
      </form>
      <p className="muted">
        Already have an account? <Link to="/login">Log in</Link>
      </p>
    </div>
  )
}
