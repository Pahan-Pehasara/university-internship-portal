import StatusBadge from '../../StatusBadge'
import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../services/api'

export default function Applications({ offersOnly = false }) {
  const { student, sessionExpired } = useOutletContext()
  return (
    <>
      {student
        ? <ApplicationList key={`${student.userId}-${offersOnly}`} offersOnly={offersOnly} sessionExpired={sessionExpired} />
        : <p>Sign in as a student to view {offersOnly ? 'offers' : 'applications'}.</p>}
    </>
  )
}

function ApplicationList({ offersOnly, sessionExpired }) {
  const [applications, setApplications] = useState(null)
  const [statusFilter, setStatusFilter] = useState('')
  const [loadError, setLoadError] = useState('')
  const [refresh, setRefresh] = useState(0)
  const [respondingId, setRespondingId] = useState(null)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    const controller = new AbortController()
    request('/api/applications/me', { signal: controller.signal })
      .then(data => {
        if (!controller.signal.aborted) setApplications(data)
      })
      .catch(reason => {
        if (controller.signal.aborted) return
        if (reason.status === 401 || reason.status === 403) sessionExpired()
        else setLoadError(reason.message)
      })
    return () => controller.abort()
  }, [refresh, sessionExpired])

  function retry() {
    setApplications(null)
    setLoadError('')
    setRefresh(value => value + 1)
  }

  async function respond(applicationId, decision) {
    if (respondingId !== null) return
    setRespondingId(applicationId)
    setMessage('')
    setError('')
    try {
      const updated = await request(`/api/placements/offers/${applicationId}/response`, {
        method: 'PATCH',
        body: JSON.stringify({ decision }),
      })
      setApplications(current => current.map(application => application.id === updated.id
        ? { ...application, ...updated }
        : application))
      setMessage(decision === 'ACCEPT' ? 'Offer accepted.' : 'Offer declined.')
    } catch (reason) {
      if (reason.status === 401 || reason.status === 403) sessionExpired()
      else {
        setError(reason.message)
        if (reason.status === 409) retry()
      }
    } finally {
      setRespondingId(null)
    }
  }

  const statuses = [...new Set(applications?.map(application => application.status))]
  const visible = applications?.filter(application => offersOnly
    ? application.status === 'OFFERED'
    : !statusFilter || application.status === statusFilter)
  return (
    <>
      {loadError && <p role="alert">{loadError} <button type="button" onClick={retry}>Retry</button></p>}
      {message && <p className="feedback-success" role="status">{message}</p>}
      {error && <p role="alert">{error}</p>}
      {!applications && !loadError && <p role="status">Loading applications…</p>}
      {applications && (
        <div className="panel">
          <div className="section-heading">
            <h2>{offersOnly ? 'Awaiting your response' : 'Application history'}</h2>
            <span className="count" role="status">{visible.length} {visible.length === 1 ? 'record' : 'records'}</span>
          </div>
          {!offersOnly && statuses.length > 0 && (
            <div className="vacancy-picker">
              <label htmlFor="application-status">Application status</label>
              <select id="application-status" value={statusFilter} onChange={event => setStatusFilter(event.target.value)}>
                <option value="">All statuses</option>
                {statuses.map(status => <option key={status} value={status}>{status.toLowerCase().replaceAll('_', ' ')}</option>)}
              </select>
            </div>
          )}
        </div>
      )}
      {visible?.length === 0 && (
        <p className="empty-state">{offersOnly ? 'No pending offers.'
          : statusFilter ? 'No applications with this status.' : 'You have not applied for any vacancies yet.'}</p>
      )}
      {visible?.length > 0 && (
        <ul className="record-list">
          {visible.map(application => (
            <li key={application.id}>
              <article className="card record-row">
                <div><h3>Application #{application.id}</h3><p className="meta">Vacancy #{application.vacancyId}</p></div>
                <div>{application.createdAt && <p className="meta">Applied <time dateTime={application.createdAt}>{new Date(application.createdAt).toLocaleDateString()}</time></p>}</div>
                <div><StatusBadge status={application.status} /></div>
                {offersOnly && (
                  <div className="actions">
                    <button type="button" disabled={respondingId !== null} onClick={() => respond(application.id, 'ACCEPT')}>Accept</button>
                    <button type="button" className="secondary" disabled={respondingId !== null} onClick={() => respond(application.id, 'DECLINE')}>Decline</button>
                  </div>
                )}
              </article>
            </li>
          ))}
        </ul>
      )}
    </>
  )
}