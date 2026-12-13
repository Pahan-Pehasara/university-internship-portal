import StatusBadge from '../../StatusBadge'
import { useEffect, useState } from 'react'
import { useOutletContext } from 'react-router-dom'
import { request } from '../../services/api'
import { formatDeadline, workModes } from '../../vacancyPresentation'

const vacancyPath = '/api/vacancies'
const initialForm = {
  title: '',
  description: '',
  requiredSkills: '',
  location: '',
  workMode: 'ONSITE',
  applicationDeadline: '',
}
const formFields = [
  { name: 'title', label: 'Title' },
  { name: 'requiredSkills', label: 'Required skills' },
  { name: 'location', label: 'Location' },
  { name: 'workMode', label: 'Work mode' },
  { name: 'description', label: 'Description' },
  { name: 'applicationDeadline', label: 'Application deadline', type: 'date' },
]

export default function Vacancies() {
  const { recruiter, sessionExpired, setApproval } = useOutletContext()
  const [vacancies, setVacancies] = useState([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState('')
  const [refresh, setRefresh] = useState(0)
  const [form, setForm] = useState(initialForm)
  const [editingId, setEditingId] = useState(null)
  const [busy, setBusy] = useState(false)
  const [fieldErrors, setFieldErrors] = useState({})
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const approval = recruiter.recruiterApprovalStatus

  useEffect(() => {
    const controller = new AbortController()
    request(vacancyPath + '/me', { signal: controller.signal })
      .then((data) => {
        if (!controller.signal.aborted) setVacancies(data)
      })
      .catch((reason) => {
        if (controller.signal.aborted) return
        if (reason.status === 401) sessionExpired()
        else setLoadError(reason.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [refresh, sessionExpired])

  function clearFeedback() {
    setMessage('')
    setError('')
    setFieldErrors({})
  }

  function resetForm() {
    setEditingId(null)
    setForm(initialForm)
  }

  function startEditing(vacancy) {
    setEditingId(vacancy.id)
    setForm(Object.fromEntries(Object.keys(initialForm).map((field) => [
      field,
      vacancy[field] ?? initialForm[field],
    ])))
    clearFeedback()
    document.getElementById('vacancy-title')?.focus()
  }

  function failure(reason) {
    if (reason.status === 401) {
      sessionExpired()
      return
    }
    setError(reason.message)
    setFieldErrors(reason.fields ?? {})
  }

  function updateList(vacancy) {
    setVacancies((previous) => previous.some((item) => item.id === vacancy.id)
      ? previous.map((item) => item.id === vacancy.id ? vacancy : item)
      : [vacancy, ...previous])
  }

  async function saveVacancy(event) {
    event.preventDefault()
    if (busy || loading) return
    clearFeedback()
    setBusy(true)
    try {
      const editing = editingId !== null
      const saved = await request(editing ? vacancyPath + '/' + editingId : vacancyPath, {
        method: editing ? 'PUT' : 'POST',
        body: JSON.stringify(form),
      })
      updateList(saved)
      resetForm()
      setMessage(editing ? 'Vacancy updated.' : 'Vacancy saved as a draft.')
    } catch (reason) {
      failure(reason)
    } finally {
      setBusy(false)
    }
  }

  async function refreshApproval() {
    setBusy(true)
    clearFeedback()
    try {
      const current = await request('/api/auth/me')
      if (current.role === 'RECRUITER') setApproval(current.recruiterApprovalStatus)
      else sessionExpired()
    } catch (reason) {
      setApproval(null)
      failure(reason)
    } finally {
      setBusy(false)
    }
  }

  async function changeStatus(vacancy, action) {
    if (busy || (action === 'publish' && approval !== 'APPROVED')) return
    clearFeedback()
    setBusy(true)
    try {
      const saved = await request(vacancyPath + '/' + vacancy.id + '/' + action, { method: 'POST' })
      updateList(saved)
      if (editingId === vacancy.id) resetForm()
      setMessage(action === 'publish' ? 'Vacancy published.' : 'Vacancy closed.')
    } catch (reason) {
      if (action === 'publish' && reason.status === 403) {
        try {
          const current = await request('/api/auth/me')
          setApproval(current.role === 'RECRUITER' ? current.recruiterApprovalStatus : null)
        } catch {
          setApproval(null)
        }
      }
      failure(reason)
    } finally {
      setBusy(false)
    }
  }

  function retry() {
    setLoading(true)
    setLoadError('')
    setRefresh((value) => value + 1)
  }

  return (
    <div className="section-stack">
      <div className="approval-state">
        <div className="card-heading"><h2>Recruiter approval</h2><StatusBadge status={approval ?? 'UNKNOWN'} /></div>
        <p role="status">
          {approval === 'APPROVED'
            ? 'Recruiter approved. You can publish draft vacancies.'
            : approval === 'PENDING'
              ? 'Approval pending. You can save drafts and publish once a coordinator approves your account.'
              : 'Approval status unavailable. Reopen the recruiter workspace to check it.'}
        </p>
        {approval !== 'APPROVED' && (
          <button type="button" disabled={busy} onClick={refreshApproval}>Check approval status</button>
        )}
      </div>
      {error && <p role="alert">{error}</p>}
      {message && <p className="feedback-success" role="status">{message}</p>}
      <div className="split-layout">
        <section className="panel section-stack">
          <h2>{editingId === null ? 'Create vacancy' : 'Edit vacancy'}</h2>
          <form onSubmit={saveVacancy}>
            <fieldset disabled={busy || loading || Boolean(loadError)}>
              {formFields.map(({ name, label, type }) => {
                const id = 'vacancy-' + name
                const onChange = (event) => {
                  setForm({ ...form, [name]: event.target.value })
                  setFieldErrors({ ...fieldErrors, [name]: undefined })
                }
                const props = {
                  id,
                  name,
                  value: form[name],
                  onChange,
                  'aria-invalid': Boolean(fieldErrors[name]),
                  'aria-describedby': fieldErrors[name] ? id + '-error' : undefined,
                }
                return (
                  <div key={name}>
                    <label htmlFor={id}>{label}</label>
                    {name === 'workMode' ? (
                      <select {...props}>
                        {Object.entries(workModes).map(([value, text]) => (
                          <option value={value} key={value}>{text}</option>
                        ))}
                      </select>
                    ) : name === 'description' ? (
                      <textarea {...props} maxLength={2000} required />
                    ) : (
                      <input {...props} type={type ?? 'text'} required />
                    )}
                    {fieldErrors[name] && <p id={id + '-error'}>{fieldErrors[name]}</p>}
                  </div>
                )
              })}
              <button type="submit">{editingId === null ? 'Save draft' : 'Update vacancy'}</button>
              {editingId !== null && (
                <button type="button" className="secondary" onClick={() => { resetForm(); clearFeedback() }}>Cancel edit</button>
              )}
            </fieldset>
          </form>
        </section>
        <section className="section-stack">
          <div className="section-heading">
            <h2>Your vacancies</h2>
            {!loading && !loadError && <span className="count" role="status">{vacancies.length} total</span>}
          </div>
          {loading && <p role="status">Loading vacancies…</p>}
          {loadError && <p role="alert">{loadError} <button onClick={retry}>Retry</button></p>}
          {!loading && !loadError && vacancies.length === 0 && <p className="empty-state">You have no vacancies yet.</p>}
          {vacancies.map((vacancy) => (
            <article className="card" key={vacancy.id}>
              <div className="card-heading"><h3>{vacancy.title}</h3><StatusBadge status={vacancy.status} /></div>
              <p className="meta">{vacancy.location} · {workModes[vacancy.workMode]}</p>
              <p>Skills: {vacancy.requiredSkills}</p>
              <p className="meta">Deadline <time dateTime={vacancy.applicationDeadline}>{formatDeadline(vacancy.applicationDeadline)}</time></p>
              <div className="actions">
                {vacancy.status === 'DRAFT' && (
                  <>
                    <button type="button" disabled={busy} className="secondary" onClick={() => startEditing(vacancy)}>Edit vacancy</button>
                    <button type="button" disabled={busy || approval !== 'APPROVED'} onClick={() => changeStatus(vacancy, 'publish')}>
                      Publish vacancy
                    </button>
                  </>
                )}
                {vacancy.status === 'PUBLISHED' && (
                  <button type="button" disabled={busy} className="danger" onClick={() => changeStatus(vacancy, 'close')}>Close vacancy</button>
                )}
              </div>
            </article>
          ))}
        </section>
      </div>
    </div>
  )
}
