import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api.js'
import { useAuth } from '../AuthContext.jsx'
import AgeFit from '../components/AgeFit.jsx'
import MatchBar from '../components/MatchBar.jsx'
import SkillChips from '../components/SkillChips.jsx'

function ageRange(call) {
  if (call.minAge != null && call.maxAge != null) return `Age ${call.minAge}-${call.maxAge}`
  if (call.minAge != null) return `Age ${call.minAge}+`
  if (call.maxAge != null) return `Up to age ${call.maxAge}`
  return null
}

function ApplyPanel({ call }) {
  const [note, setNote] = useState('')
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [needsProfile, setNeedsProfile] = useState(false)
  const [loading, setLoading] = useState(false)

  const submit = async (event) => {
    event.preventDefault()
    setError('')
    setNeedsProfile(false)
    setLoading(true)
    try {
      setResult(await api.apply(call.id, note))
    } catch (err) {
      setError(err.message)
      if (err.message.toLowerCase().includes('profile')) setNeedsProfile(true)
    } finally {
      setLoading(false)
    }
  }

  // After applying, show the actor instantly how well their skills matched.
  if (result) {
    return (
      <div className="apply-result">
        <strong>Submission sent!</strong>
        <p className="muted">Your skill match for this role:</p>
        <MatchBar score={result.matchScore} />
        <AgeFit ok={result.ageInRange} />
        {result.matchedSkills.length > 0 && (
          <>
            <small>Skills you have</small>
            <SkillChips skills={result.matchedSkills} variant="match" />
          </>
        )}
        {result.missingSkills.length > 0 && (
          <>
            <small>Skills not on your profile</small>
            <SkillChips skills={result.missingSkills} variant="missing" />
          </>
        )}
      </div>
    )
  }

  return (
    <form className="apply-form" onSubmit={submit}>
      <textarea
        rows={2}
        maxLength={1000}
        placeholder="Optional note to the director"
        value={note}
        onChange={(e) => setNote(e.target.value)}
      />
      <button className="btn btn-primary" disabled={loading}>
        {loading ? 'Submitting...' : 'Submit for this role'}
      </button>
      {error && <p className="error">{error}</p>}
      {needsProfile && (
        <Link className="btn btn-ghost" to="/profile">
          Complete my profile
        </Link>
      )}
    </form>
  )
}

export default function Calls() {
  const { user } = useAuth()
  const [calls, setCalls] = useState([])
  const [query, setQuery] = useState('')
  const [openCallId, setOpenCallId] = useState(null)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api
      .listCalls()
      .then(setCalls)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase()
    if (!q) return calls
    return calls.filter(
      (call) =>
        call.title.toLowerCase().includes(q) ||
        call.projectName.toLowerCase().includes(q) ||
        (call.location || '').toLowerCase().includes(q) ||
        (call.language || '').toLowerCase().includes(q) ||
        call.requiredSkills.some((skill) => skill.toLowerCase().includes(q)),
    )
  }, [calls, query])

  return (
    <>
      <div className="page-head">
        <h1>Open casting calls</h1>
        <input
          className="search"
          placeholder="Search by role, film, skill, language or city"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
      </div>

      {loading && <p className="muted">Loading casting calls...</p>}
      {error && <p className="error">{error}</p>}
      {!loading && filtered.length === 0 && <p className="muted">No casting calls found.</p>}

      <div className="grid">
        {filtered.map((call) => (
          <article className="card call-card" key={call.id}>
            <h2>{call.title}</h2>
            <p className="project">{call.projectName}</p>
            <p className="muted">
              {[call.location, call.language, ageRange(call)].filter(Boolean).join(' · ') ||
                'Details not specified'}
            </p>
            <p>{call.roleDescription}</p>
            <SkillChips skills={call.requiredSkills} />
            {call.deadline && <p className="muted small">Apply before {call.deadline}</p>}
            <p className="muted small">Posted by {call.postedBy}</p>

            {user?.role === 'ACTOR' && (
              <>
                {openCallId === call.id ? (
                  <ApplyPanel call={call} />
                ) : (
                  <button className="btn btn-primary" onClick={() => setOpenCallId(call.id)}>
                    Apply for this role
                  </button>
                )}
              </>
            )}
            {!user && (
              <Link className="btn btn-primary" to="/login">
                Log in to apply
              </Link>
            )}
          </article>
        ))}
      </div>
    </>
  )
}
