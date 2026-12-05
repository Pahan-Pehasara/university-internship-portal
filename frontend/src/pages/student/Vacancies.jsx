import { useEffect, useState } from 'react'

export default function Vacancies({ onApply }) {
  const [skill, setSkill] = useState('')
  const [location, setLocation] = useState('')
  const [mode, setMode] = useState('')
  const [message, setMessage] = useState('')
  const [response, setResponse] = useState({ query: null, data: [], error: '' })

  const params = new URLSearchParams()
  if (skill.trim()) params.set('skill', skill.trim())
  if (location.trim()) params.set('location', location.trim())
  if (mode) params.set('workMode', mode)
  const query = params.toString()

  // Loading until the response matches the current filters
  const loading = response.query !== query

  useEffect(() => {
    const controller = new AbortController()

    fetch(`/api/vacancies/search?${query}`, { signal: controller.signal })
      .then((res) => {
        if (!res.ok) throw new Error(`HTTP ${res.status}`)
        return res.json()
      })
      .then((data) => setResponse({ query, data, error: '' }))
      .catch((err) => {
        if (err.name === 'AbortError') return
        setResponse({ query, data: [], error: `Could not load vacancies (${err.message})` })
      })

    return () => controller.abort()
  }, [query])

  function handleApply(v) {
    // API sends only ownerId, not a company name
    const company = `Company #${v.ownerId}`
    setMessage(onApply({ ...v, company })
      ? `Demo only: ${v.title} was saved in this browser. It was NOT sent to the server.`
      : `Demo only: you have already applied for ${v.title} in this session.`)
  }

  return (
    <>
      <h1>Vacancies</h1>
      <p className="message">Demo only: applications are not submitted yet and are lost on refresh.</p>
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
      {!loading && response.error && <p className="message">{response.error}</p>}
      {!loading && !response.error && response.data.length === 0 && <p>No matching vacancies.</p>}

      {!loading && response.data.map((v) => (
        <div className="card" key={v.id}>
          <h3>{v.title}</h3>
          <p>Company #{v.ownerId} | {v.location} | {v.workMode}</p>
          <p>{v.description}</p>
          <p>Skills: {v.requiredSkills}</p>
          <p>Deadline: {v.applicationDeadline}</p>
          <button onClick={() => handleApply(v)}>Apply (demo only)</button>
        </div>
      ))}
    </>
  )
}