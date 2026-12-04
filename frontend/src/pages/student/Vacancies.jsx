import { useEffect, useState } from 'react'

export default function Vacancies({ onApply }) {
  const [skill, setSkill] = useState('')
  const [location, setLocation] = useState('')
  const [mode, setMode] = useState('')
  const [message, setMessage] = useState('')
  const [results, setResults] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    const params = new URLSearchParams()
    if (skill.trim()) params.set('skill', skill.trim())
    if (location.trim()) params.set('location', location.trim())
    if (mode) params.set('workMode', mode)

    fetch(`/api/vacancies/search?${params}`, { signal: controller.signal })
      .then((res) => {
        if (!res.ok) throw new Error(`HTTP ${res.status}`)
        return res.json()
      })
      .then((data) => {
        setResults(data)
        setError('')
        setLoading(false)
      })
      .catch((err) => {
        if (err.name === 'AbortError') return
        setResults([])
        setError(`Could not load vacancies (${err.message})`)
        setLoading(false)
      })

    return () => controller.abort()
  }, [skill, location, mode])

  function handleApply(v) {
    // API sends only ownerId, not a company name
    const company = `Company #${v.ownerId}`
    setMessage(onApply({ ...v, company })
      ? `Application submitted: ${v.title}`
      : `Error: you have already applied for ${v.title}`)
  }

  return (
    <>
      <h1>Vacancies</h1>
      {message && <p className="message">{message}</p>}

      <div className="filters">
        <input placeholder="Skill" value={skill} onChange={(e) => setSkill(e.target.value)} />
        <input placeholder="Location" value={location} onChange={(e) => setLocation(e.target.value)} />
        <select value={mode} onChange={(e) => setMode(e.target.value)}>
          <option value="">All work modes</option>
          <option value="REMOTE">Remote</option>
          <option value="HYBRID">Hybrid</option>
          <option value="ONSITE">Onsite</option>
        </select>
      </div>

      {loading && <p>Loading...</p>}
      {error && <p className="message">{error}</p>}
      {!loading && !error && results.length === 0 && <p>No matching vacancies.</p>}

      {results.map((v) => (
        <div className="card" key={v.id}>
          <h3>{v.title}</h3>
          <p>Company #{v.ownerId} | {v.location} | {v.workMode}</p>
          <p>{v.description}</p>
          <p>Skills: {v.requiredSkills}</p>
          <p>Deadline: {v.applicationDeadline}</p>
          <button onClick={() => handleApply(v)}>Apply</button>
        </div>
      ))}
    </>
  )
}