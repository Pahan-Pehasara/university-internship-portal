import { useState } from 'react'
import { vacancies } from '../../data/mockData'

export default function Vacancies({ onApply }) {
  const [skill, setSkill] = useState('')
  const [location, setLocation] = useState('')
  const [mode, setMode] = useState('')
  const [message, setMessage] = useState('')

  function handleApply(v) {
    setMessage(onApply(v)
      ? `Application submitted: ${v.title}`
      : `Error: you have already applied for ${v.title}`)
  }

  const results = vacancies.filter((v) =>
    v.status === 'OPEN' &&
    v.skills.join(' ').toLowerCase().includes(skill.toLowerCase()) &&
    v.location.toLowerCase().includes(location.toLowerCase()) &&
    (mode === '' || v.workMode === mode)
  )

  return (
    <>
      <h1>Vacancies</h1>
       {message && <p className="message">{message}</p>}
 
      <div className="filters">
        <input
          placeholder="Skill"
          value={skill}
          onChange={(e) => setSkill(e.target.value)}
        />
        <input
          placeholder="Location"
          value={location}
          onChange={(e) => setLocation(e.target.value)}
        />
        <select value={mode} onChange={(e) => setMode(e.target.value)}>
          <option value="">All work modes</option>
          <option>Remote</option>
          <option>Hybrid</option>
          <option>Onsite</option>
        </select>
      </div>

      {results.length === 0 && <p>No matching vacancies.</p>}

      {results.map((v) => (
        <div className="card" key={v.id}>
          <h3>{v.title}</h3>
          <p>{v.company} · {v.location} · {v.workMode}</p>
          <p>Skills: {v.skills.join(', ')}</p>
          <p>Deadline: {v.deadline}</p>
           <button onClick={() => handleApply(v)}>Apply</button>
        </div>
      ))}
    </>
  )
}