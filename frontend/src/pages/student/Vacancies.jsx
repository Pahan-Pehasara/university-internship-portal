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
  const [refresh, setRefresh] = useState(0)

  const params = new URLSearchParams()
  if (skill.trim()) params.set('skill', skill.trim())
  if (location.trim()) params.set('location', location.trim())
  if (mode) params.set('workMode', mode)
  const query = params.toString()

  const loading = response === null

  function changeFilter(setValue, value) {
    setValue(value)
    setResponse(null)
  }

  useEffect(() => {
    const controller = new AbortController()

    request(`/api/vacancies/search?${query}`, { signal: controller.signal })
      .then(data => {
        if (!controller.signal.aborted) setResponse({ data, error: '' })
      })
      .catch(error => {
        if (!controller.signal.aborted) setResponse({ data: [], error: error.message })
      })

    return () => controller.abort()
  }, [skill, location, mode, query, refresh])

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
      <h2>Vacancies</h2>
      {!student && <p>Sign in as a student to apply.</p>}
      {message && <p className="feedback-success" role="status">{message}</p>}
      {applicationError && <p role="alert">{applicationError}</p>}

      <div className="filters">
        <label>Skill<input value={skill} onChange={e => changeFilter(setSkill, e.target.value)} /></label>
        <label>Location<input value={location} onChange={e => changeFilter(setLocation, e.target.value)} /></label>
        <div>
          <label htmlFor="vacancy-work-mode">Work mode</label>
          <select id="vacancy-work-mode" value={mode} onChange={e => changeFilter(setMode, e.target.value)}>
            <option value="">All work modes</option>
            <option value="REMOTE">Remote</option>
            <option value="HYBRID">Hybrid</option>
            <option value="ONSITE">Onsite</option>
        </select>
        </div>
      </div>

      {loading && <p role="status">Loading vacancies…</p>}
      {!loading && response.error && <p role="alert">{response.error}{' '}
        <button type="button" onClick={() => { setResponse(null); setRefresh(value => value + 1) }}>Retry</button>
      </p>}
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
