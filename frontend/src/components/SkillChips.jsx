export default function SkillChips({ skills, variant = 'default' }) {
  if (!skills || skills.length === 0) return null
  return (
    <div className="chips">
      {skills.map((skill) => (
        <span key={skill} className={`chip chip-${variant}`}>
          {skill}
        </span>
      ))}
    </div>
  )
}
