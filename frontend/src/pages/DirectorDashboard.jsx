import { useEffect, useState } from 'react'
import { api } from '../api.js'
import AgeFit from '../components/AgeFit.jsx'
import MatchBar from '../components/MatchBar.jsx'
import SkillChips from '../components/SkillChips.jsx'
import StatusBadge, { STATUSES, statusLabel } from '../components/StatusBadge.jsx'

const EMPTY_FORM = {
  title: '',
  projectName: '',
  location: '',
  language: '',
  minAge: '',
  maxAge: '',
  deadline: '',
  roleDescription: '',
  skills: '',
}

// Only open real web links, never javascript: or other schemes.
function isSafeLink(url) {
  return typeof url === 'string' && /^https?:\/\//i.test(url)
}

function NewCallForm({ onCreated }) {
  const [form, setForm] = useState(EMPTY_FORM)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const update = (field) => (event) => setForm({ ...form, [field]: event.target.value })

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setLoading(true)
    try {
      const call = await api.createCall({
        title: form.title,
        projectName: form.projectName,
        location: form.location,
        language: form.language,
        minAge: form.minAge === '' ? null : Number(form.minAge),
        maxAge: form.maxAge === '' ? null : Number(form.maxAge),
        deadline: form.deadline === '' ? null : form.deadline,
        roleDescription: form.roleDescription,
        requiredSkills: form.skills.split(',').map((s) => s.trim()).filter(Boolean),
      })
      setForm(EMPTY_FORM)
      onCreated(call)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  return (
    <form className="card" onSubmit={submit}>
      <h2>Post a casting call</h2>
      <label>
        Role title
        <input value={form.title} onChange={update('title')} placeholder="Lead actress" required />
      </label>
      <label>
        Film / series
        <input value={form.projectName} onChange={update('projectName')} required />
      </label>
      <div className="form-row">
        <label>
          City
          <input value={form.location} onChange={update('location')} />
        </label>
        <label>
          Language
          <input value={form.language} onChange={update('language')} />
        </label>
      </div>
      <div className="form-row">
        <label>
          Min age
          <input type="number" min="0" value={form.minAge} onChange={update('minAge')} />
        </label>
        <label>
          Max age
          <input type="number" min="0" value={form.maxAge} onChange={update('maxAge')} />
        </label>
      </div>
      <label>
        Apply before
        <input type="date" value={form.deadline} onChange={update('deadline')} />
      </label>
      <label>
        Role description
        <textarea
          rows={3}
          value={form.roleDescription}
          onChange={update('roleDescription')}
          required
        />
      </label>
      <label>
        Required skills (comma separated)
        <input
          value={form.skills}
          onChange={update('skills')}
          placeholder="acting, tamil, dancing"
          required
        />
      </label>
      {error && <p className="error">{error}</p>}
      <button className="btn btn-primary" disabled={loading}>
        {loading ? 'Posting...' : 'Post casting call'}
      </button>
    </form>
  )
}

function Submissions({ call, onCallClosed }) {
  const [items, setItems] = useState([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    setLoading(true)
    setError('')
    api
      .callAuditions(call.id)
      .then(setItems)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [call.id])

  const changeStatus = async (id, status) => {
    try {
      const updated = await api.updateStatus(id, status)
      setItems((list) => list.map((a) => (a.id === id ? updated : a)))
    } catch (err) {
      setError(err.message)
    }
  }

  const closeCall = async () => {
    try {
      onCallClosed(await api.closeCall(call.id))
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <section className="card">
      <div className="row-between">
        <div>
          <h2>{call.title}</h2>
          <p className="project">{call.projectName}</p>
          <SkillChips skills={call.requiredSkills} />
        </div>
        {call.status === 'OPEN' ? (
          <button className="btn btn-ghost" onClick={closeCall}>
            Close call
          </button>
        ) : (
          <span className="badge badge-rejected">Closed</span>
        )}
      </div>

      {loading && <p className="muted">Loading submissions...</p>}
      {error && <p className="error">{error}</p>}
      {!loading && items.length === 0 && <p className="muted">No submissions yet.</p>}

      {items.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Actor</th>
                <th>Skill match</th>
                <th>Skills</th>
                <th>Showreel</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {items.map((item) => (
                <tr key={item.id}>
                  <td>
                    <strong>{item.actorName}</strong>
                    <br />
                    <small className="muted">
                      {[item.actorAge && `${item.actorAge} yrs`, item.actorLocation]
                        .filter(Boolean)
                        .join(' · ')}
                    </small>
                    <br />
                    <small className="muted">{item.actorEmail}</small>
                    {item.note && <p className="note">"{item.note}"</p>}
                  </td>
                  <td style={{ minWidth: 150 }}>
                    <MatchBar score={item.matchScore} />
                    <AgeFit ok={item.ageInRange} />
                  </td>
                  <td>
                    <SkillChips skills={item.matchedSkills} variant="match" />
                  </td>
                  <td>
                    {isSafeLink(item.showreelUrl) ? (
                      <a href={item.showreelUrl} target="_blank" rel="noopener noreferrer">
                        Watch
                      </a>
                    ) : (
                      <span className="muted">None</span>
                    )}
                  </td>
                  <td>
                    <StatusBadge status={item.status} />
                    <select value={item.status} onChange={(e) => changeStatus(item.id, e.target.value)}>
                      {STATUSES.map((s) => (
                        <option key={s} value={s}>
                          {statusLabel(s)}
                        </option>
                      ))}
                    </select>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

export default function DirectorDashboard() {
  const [calls, setCalls] = useState([])
  const [selectedId, setSelectedId] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api
      .myCalls()
      .then((list) => {
        setCalls(list)
        if (list.length > 0) setSelectedId(list[0].id)
      })
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  const selected = calls.find((c) => c.id === selectedId)

  const handleCreated = (call) => {
    setCalls((list) => [call, ...list])
    setSelectedId(call.id)
  }

  const handleClosed = (closed) => {
    setCalls((list) => list.map((c) => (c.id === closed.id ? closed : c)))
  }

  return (
    <>
      <div className="page-head">
        <h1>Director dashboard</h1>
      </div>
      {error && <p className="error">{error}</p>}

      <div className="hr-layout">
        <aside>
          <NewCallForm onCreated={handleCreated} />
          <div className="card">
            <h2>My casting calls</h2>
            {loading && <p className="muted">Loading...</p>}
            {!loading && calls.length === 0 && <p className="muted">You have not posted any call.</p>}
            <ul className="job-list">
              {calls.map((c) => (
                <li key={c.id}>
                  <button
                    className={`job-list-item ${c.id === selectedId ? 'active' : ''}`}
                    onClick={() => setSelectedId(c.id)}
                  >
                    <span>{c.title}</span>
                    <small>{c.status === 'OPEN' ? 'Open' : 'Closed'}</small>
                  </button>
                </li>
              ))}
            </ul>
          </div>
        </aside>

        <div>
          {selected ? (
            <Submissions key={selected.id} call={selected} onCallClosed={handleClosed} />
          ) : (
            <div className="card">
              <p className="muted">Select or post a casting call to see submissions.</p>
            </div>
          )}
        </div>
      </div>
    </>
  )
}
