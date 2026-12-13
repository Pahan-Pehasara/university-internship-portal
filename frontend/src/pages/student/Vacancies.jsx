import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../services/api'
import { formatDeadline, workModes } from '../../vacancyPresentation'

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

  function clearFilters() {
    setSkill('')
    setLocation('')
    setMode('')
    setResponse(null)
  }

  return (
    <section className="section-stack" aria-label="Vacancy search">
      <div className="panel vacancy-toolbar">
        <div className="section-heading">
          <h2>Find an internship</h2>
          {!loading && !response.error && (
            <span className="count" role="status">{response.data.length} {response.data.length === 1 ? 'result' : 'results'}</span>
          )}
        </div>
        <div className="filters">
          <label>Skill<input placeholder="e.g. Java" value={skill} onChange={e => changeFilter(setSkill, e.target.value)} /></label>
          <label>Location<input placeholder="e.g. Colombo" value={location} onChange={e => changeFilter(setLocation, e.target.value)} /></label>
          <div>
            <label htmlFor="vacancy-work-mode">Work mode</label>
            <select id="vacancy-work-mode" value={mode} onChange={e => changeFilter(setMode, e.target.value)}>
              <option value="">All work modes</option>
              {Object.entries(workModes).map(([key, value]) => <option key={key} value={key}>{value}</option>)}
            </select>
          </div>
          <button type="button" className="secondary" onClick={clearFilters} disabled={!skill && !location && !mode}>Clear filters</button>
        </div>
      </div>
      {!student && <p className="meta">Sign in as a student to apply.</p>}
      {message && <p className="feedback-success" role="status">{message}</p>}
      {applicationError && <p role="alert">{applicationError}</p>}

      {loading && <p className="empty-state" role="status">Loading vacancies…</p>}
      {!loading && response.error && <p role="alert">{response.error}{' '}
        <button type="button" className="secondary" onClick={() => { setResponse(null); setRefresh(value => value + 1) }}>Retry</button>
      </p>}
      {!loading && !response.error && response.data.length === 0 && <p className="empty-state">No matching vacancies.</p>}

      {response?.data.length > 0 && (
        <div className="card-grid">
          {response.data.map(vacancy => (
            <article className="card vacancy-card" key={vacancy.id}>
              <div className="card-heading"><h3>{vacancy.title}</h3><span className="count">{workModes[vacancy.workMode] ?? vacancy.workMode}</span></div>
              <p className="meta">Company #{vacancy.ownerId} · {vacancy.location}</p>
              <div className="section-stack">
                <p className="vacancy-description">{vacancy.description}</p>
                <p className="meta"><strong>Skills</strong> {vacancy.requiredSkills}</p>
              </div>
              <div className="card-footer">
                <p className="meta">Deadline <time dateTime={vacancy.applicationDeadline}>{formatDeadline(vacancy.applicationDeadline)}</time></p>
                <button type="button" disabled={!student || applyingId !== null} onClick={() => handleApply(vacancy)}>
                  {applyingId === vacancy.id ? 'Submitting…' : 'Apply'}
                </button>
              </div>
            </article>
          ))}
        </div>
      )}
    </section>
  )
}