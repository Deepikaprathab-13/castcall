// Shows the resume-to-job match score as a coloured bar.
export default function MatchBar({ score }) {
  const level = score >= 70 ? 'high' : score >= 40 ? 'mid' : 'low'
  return (
    <div className="match">
      <div className="match-track">
        <div className={`match-fill match-${level}`} style={{ width: `${score}%` }} />
      </div>
      <span className="match-text">{score}%</span>
    </div>
  )
}
