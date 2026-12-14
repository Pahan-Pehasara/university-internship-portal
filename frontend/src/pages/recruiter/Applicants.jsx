import StatusBadge from '../../StatusBadge'
import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../services/api'

const actions = {
  SUBMITTED: [['shortlist', 'Shortlist'], ['reject', 'Reject']],
  SHORTLISTED: [['offer', 'Make offer'], ['reject', 'Reject']],
}

export default function Applicants() {
  const { sessionExpired } = useOutletContext()
  const [vacancies, setVacancies] = useState(null)
  const [vacancyId, setVacancyId] = useState('')
  const [error, setError] = useState('')
  const [refresh, setRefresh] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    request('/api/vacancies/me', { signal: controller.signal })
      .then(data => {
        if (controller.signal.aborted) return
        setVacancies(data)
        setVacancyId(data.length ? String(data[0].id) : '')
      })
      .catch(reason => {
        if (controller.signal.aborted) return
        if (reason.status === 401 || reason.status === 403) sessionExpired()
        else setError(reason.message)
      })
    return () => controller.abort()
  }, [refresh, sessionExpired])

  function retry() {
    setError('')
    setRefresh(value => value + 1)
  }

  return (

    <section className="section-stack">
      {error && <p role="alert">{error} <button type="button" onClick={retry}>Retry</button></p>}
      {!vacancies && !error && <p role="status">Loading vacancies…</p>}
      {vacancies?.length === 0 && <p>You have no vacancies to review yet.</p>}
      {vacancies?.length > 0 && (
        <div className="panel">
          <div className="vacancy-picker">
            <label htmlFor="applicant-vacancy">Your vacancy</label>
            <select id="applicant-vacancy" value={vacancyId} onChange={event => setVacancyId(event.target.value)}>
              {vacancies.map(vacancy => <option value={vacancy.id} key={vacancy.id}>{vacancy.title} (#{vacancy.id})</option>)}
            </select>
          </div>
        </div>
      )}
      {vacancyId && <ApplicantList key={vacancyId} vacancyId={vacancyId} sessionExpired={sessionExpired} />}
    </section>
  )
}

function ApplicantList({ vacancyId, sessionExpired }) {
  const [applicants, setApplicants] = useState(null)
  const [refresh, setRefresh] = useState(0)
  const [loadError, setLoadError] = useState('')
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [busyId, setBusyId] = useState(null)

  useEffect(() => {
    const controller = new AbortController()
    request(`/api/recruiter/vacancies/${vacancyId}/applications`, { signal: controller.signal })
      .then(data => {
        if (!controller.signal.aborted) setApplicants(data)
      })
      .catch(reason => {
        if (controller.signal.aborted) return
        if (reason.status === 401) sessionExpired()
        else setLoadError(reason.message)
      })
    return () => controller.abort()
  }, [vacancyId, refresh, sessionExpired])

  function retry() {
    setLoadError('')
    setApplicants(null)
    setRefresh(value => value + 1)
  }

  async function review(applicationId, action) {
    if (busyId !== null) return
    setBusyId(applicationId)
    setError('')
    setMessage('')
    try {
      const updated = await request(`/api/recruiter/applications/${applicationId}/${action}`, { method: 'POST' })
      setApplicants(current => current.map(item => item.id === updated.id ? updated : item))
      setMessage(`Application #${updated.id} is now ${updated.status.toLowerCase()}.`)
    } catch (reason) {
      if (reason.status === 401) sessionExpired()
      else {
        setError(reason.message)
        if (reason.status === 409) retry()
      }
    } finally {
      setBusyId(null)
    }
  }

  return (
    <>
      {loadError && <p role="alert">{loadError} <button type="button" onClick={retry}>Retry</button></p>}
      {!applicants && !loadError && <p role="status">Loading applicants…</p>}
      {message && <p className="feedback-success" role="status">{message}</p>}
      {error && <p role="alert">{error}</p>}
      {applicants?.length === 0 && <p className="empty-state">No applicants for this vacancy yet.</p>}
      {applicants?.length > 0 && (
        <>
          <div className="section-heading">
            <h2>Applicants</h2>
            <span className="count" role="status">{applicants.length} {applicants.length === 1 ? 'applicant' : 'applicants'}</span>
          </div>
          <ul className="record-list">
            {applicants.map(application => (
              <li key={application.id}>
                <article className="card record-row">
                  <div><h3>Application #{application.id}</h3><p className="meta">Student #{application.studentId}</p></div>
                  <div>{application.createdAt && <p className="meta">Applied <time dateTime={application.createdAt}>{new Date(application.createdAt).toLocaleDateString()}</time></p>}</div>
                  <div><StatusBadge status={application.status} /></div>
                  <div className="actions">
                    {actions[application.status]?.map(([action, label]) => (
                      <button
                        key={action}
                        className={action === 'reject' ? 'danger' : undefined}
                        type="button"
                        disabled={busyId !== null}
                        onClick={() => review(application.id, action)}
                      >
                        {label}
                      </button>
                    ))}
                  </div>
                </article>
              </li>
            ))}
          </ul>
        </>
      )}
    </>
  )
}