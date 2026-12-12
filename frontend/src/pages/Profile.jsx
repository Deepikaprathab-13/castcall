import { useEffect, useState } from 'react'
import { api } from '../api.js'

const EMPTY = {
  age: '',
  gender: '',
  location: '',
  languages: '',
  skills: '',
  bio: '',
  showreelUrl: '',
}

const toList = (text) =>
  text
    .split(',')
    .map((s) => s.trim())
    .filter(Boolean)

export default function Profile() {
  const [form, setForm] = useState(EMPTY)
  const [isNew, setIsNew] = useState(false)
  const [error, setError] = useState('')
  const [saved, setSaved] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)

  useEffect(() => {
    api
      .getProfile()
      .then((p) =>
        setForm({
          age: p.age ?? '',
          gender: p.gender ?? '',
          location: p.location ?? '',
          languages: (p.languages || []).join(', '),
          skills: (p.skills || []).join(', '),
          bio: p.bio ?? '',
          showreelUrl: p.showreelUrl ?? '',
        }),
      )
      .catch((err) => {
        // 404 just means the actor has not created a profile yet.
        if (err.status === 404) setIsNew(true)
        else setError(err.message)
      })
      .finally(() => setLoading(false))
  }, [])

  const update = (field) => (event) => {
    setSaved(false)
    setForm({ ...form, [field]: event.target.value })
  }

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setSaved(false)
    setSaving(true)
    try {
      await api.saveProfile({
        age: form.age === '' ? null : Number(form.age),
        gender: form.gender,
        location: form.location,
        languages: toList(form.languages),
        skills: toList(form.skills),
        bio: form.bio,
        showreelUrl: form.showreelUrl,
      })
      setSaved(true)
      setIsNew(false)
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  if (loading) return <p className="muted">Loading...</p>

  return (
    <>
      <div className="page-head">
        <h1>My actor profile</h1>
      </div>
      {isNew && (
        <p className="notice">
          Create your profile first. Directors see it when you apply, and your skills are matched
          against each role.
        </p>
      )}
      <form className="card profile-form" onSubmit={submit}>
        <div className="form-row">
          <label>
            Age
            <input
              type="number"
              min="5"
              max="100"
              value={form.age}
              onChange={update('age')}
              required
            />
          </label>
          <label>
            Gender
            <input value={form.gender} onChange={update('gender')} />
          </label>
          <label>
            City
            <input value={form.location} onChange={update('location')} />
          </label>
        </div>
        <label>
          Languages (comma separated)
          <input
            value={form.languages}
            onChange={update('languages')}
            placeholder="Tamil, English"
          />
        </label>
        <label>
          Skills (comma separated)
          <input
            value={form.skills}
            onChange={update('skills')}
            placeholder="acting, dancing, singing, theatre"
            required
          />
        </label>
        <label>
          About me
          <textarea rows={4} maxLength={2000} value={form.bio} onChange={update('bio')} />
        </label>
        <label>
          Showreel link (YouTube / Google Drive)
          <input
            type="url"
            value={form.showreelUrl}
            onChange={update('showreelUrl')}
            placeholder="https://..."
          />
        </label>
        {error && <p className="error">{error}</p>}
        {saved && <p className="success">Profile saved.</p>}
        <button className="btn btn-primary" disabled={saving}>
          {saving ? 'Saving...' : 'Save profile'}
        </button>
      </form>
    </>
  )
}
