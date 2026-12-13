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
    <section>
      <h2>Review applicants</h2>
      {error && <p role="alert">{error} <button type="button" onClick={retry}>Retry</button></p>}
      {!vacancies && !error && <p role="status">Loading vacancies…</p>}
      {vacancies?.length === 0 && <p>You have no vacancies to review yet.</p>}
      {vacancies?.length > 0 && (
        <div className="vacancy-picker">
          <label htmlFor="applicant-vacancy">Your vacancy</label>
          <select id="applicant-vacancy" value={vacancyId} onChange={event => setVacancyId(event.target.value)}>
            {vacancies.map(vacancy => <option value={vacancy.id} key={vacancy.id}>{vacancy.title} (#{vacancy.id})</option>)}
          </select>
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
      {applicants?.length === 0 && <p>No applicants for this vacancy yet.</p>}
      {applicants?.map(application => (
        <article className="card" key={application.id}>
          <h3>Application #{application.id}</h3>
          <p>Student #{application.studentId}</p>
          <p>Status <StatusBadge status={application.status} /></p>
          {application.createdAt && <p>Applied {new Date(application.createdAt).toLocaleString()}</p>}
          {actions[application.status]?.map(([action, label]) => (
            <button key={action} type="button" disabled={busyId !== null} onClick={() => review(application.id, action)}>
              {label}
            </button>
          ))}
        </article>
      ))}
    </>
  )
}
