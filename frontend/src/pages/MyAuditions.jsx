import { useEffect, useState } from 'react'
import { api } from '../api.js'
import AgeFit from '../components/AgeFit.jsx'
import MatchBar from '../components/MatchBar.jsx'
import SkillChips from '../components/SkillChips.jsx'
import StatusBadge from '../components/StatusBadge.jsx'

export default function MyAuditions() {
  const [items, setItems] = useState([])
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    api
      .myAuditions()
      .then(setItems)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false))
  }, [])

  return (
    <>
      <div className="page-head">
        <h1>My auditions</h1>
      </div>
      {loading && <p className="muted">Loading...</p>}
      {error && <p className="error">{error}</p>}
      {!loading && items.length === 0 && (
        <p className="muted">You have not applied to any role yet. Browse the casting calls to get started.</p>
      )}

      <div className="grid">
        {items.map((item) => (
          <article className="card" key={item.id}>
            <div className="row-between">
              <div>
                <h2>{item.callTitle}</h2>
                <p className="project">{item.projectName}</p>
              </div>
              <StatusBadge status={item.status} />
            </div>
            <p className="muted">Submitted on {new Date(item.appliedAt).toLocaleDateString()}</p>
            <small>Skill match</small>
            <MatchBar score={item.matchScore} />
            <AgeFit ok={item.ageInRange} />
            <SkillChips skills={item.matchedSkills} variant="match" />
            <SkillChips skills={item.missingSkills} variant="missing" />
          </article>
        ))}
      </div>
    </>
  )
}
