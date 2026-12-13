import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../services/api'

export default function Vacancies() {
  const { student, sessionExpired } = useOutletContext()
  return <VacancySearch key={student?.userId ?? 'guest'} student={student} sessionExpired={sessionExpired} />
}

function VacancySearch({ student, sessionExpired }) {
  const [skill, setSkill] = useState('')
  const [location, setLocation] = useState('')
  const [mode, setMode] = useState('')
  const [message, setMessage] = useState('')
  const [applicationError, setApplicationError] = useState('')
  const [applyingId, setApplyingId] = useState(null)
  const [response, setResponse] = useState(null)

  const params = new URLSearchParams()
  if (skill.trim()) params.set('skill', skill.trim())
  if (location.trim()) params.set('location', location.trim())
  if (mode) params.set('workMode', mode)
  const query = params.toString()

  // null means the latest request has not finished yet
  const loading = response === null

  function changeFilter(setValue, value) {
    setValue(value)
    setResponse(null)
  }

  useEffect(() => {
    const controller = new AbortController()

    fetch(`/api/vacancies/search?${query}`, { signal: controller.signal })
      .then((res) => {
        if (!res.ok) throw new Error(`HTTP ${res.status}`)
        return res.json()
      })
      .then((data) => setResponse({ data, error: '' }))
      .catch((err) => {
        if (err.name === 'AbortError') return
        setResponse({ data: [], error: `Could not load vacancies (${err.message})` })
      })

    return () => controller.abort()
  }, [skill, location, mode, query])

  async function handleApply(vacancy) {
    if (!student || applyingId !== null) return
    setApplyingId(vacancy.id)
    setMessage('')
    setApplicationError('')
    try {
      await request('/api/applications', {
        method: 'POST',
        body: JSON.stringify({ vacancyId: vacancy.id }),
      })
      setMessage(`Application submitted for ${vacancy.title}.`)
    } catch (reason) {
      if (reason.status === 401 || reason.status === 403) sessionExpired()
      else setApplicationError(reason.status === 409
        ? `You have already applied for ${vacancy.title}.`
        : reason.message)
    } finally {
      setApplyingId(null)
    }
  }

  return (
    <>
      <h1>Vacancies</h1>
      {!student && <p>Sign in as a student to apply.</p>}
      {message && <p className="message" role="status">{message}</p>}
      {applicationError && <p className="message" role="alert">{applicationError}</p>}

      <div className="filters">
        <input placeholder="Skill" value={skill} onChange={(e) => changeFilter(setSkill, e.target.value)} />
        <input placeholder="Location" value={location} onChange={(e) => changeFilter(setLocation, e.target.value)} />
        <select value={mode} onChange={(e) => changeFilter(setMode, e.target.value)}>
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
          <button type="button" disabled={!student || applyingId !== null} onClick={() => handleApply(v)}>
            {applyingId === v.id ? 'Submitting…' : 'Apply'}
          </button>
        </div>
      ))}
    </>
  )
}
