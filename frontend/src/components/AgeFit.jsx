// Shows whether the actor's age is inside the casting call's age range.
export default function AgeFit({ ok }) {
  return (
    <span className={`age-fit ${ok ? 'age-ok' : 'age-bad'}`}>
      {ok ? 'Age in range' : 'Age outside range'}
    </span>
  )
}
