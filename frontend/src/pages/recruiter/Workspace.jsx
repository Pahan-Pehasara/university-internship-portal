import { useCallback, useEffect, useState } from 'react'
import { NavLink, Outlet } from 'react-router-dom'
import { request } from '../../services/api'

export default function Workspace() {
  const [recruiter, setRecruiter] = useState(null)
  const [busy, setBusy] = useState(true)
  const [error, setError] = useState('')

  const sessionExpired = useCallback(() => {
    setRecruiter(null)
    setError('Your session expired. Sign in again to continue.')
  }, [])

  const setApproval = useCallback(status => {
    setRecruiter(current => current ? { ...current, recruiterApprovalStatus: status } : current)
  }, [])

  useEffect(() => {
    const abort = new AbortController()
    request('/api/auth/me', { signal: abort.signal })
      .then((user) => {
        if (!abort.signal.aborted && user.role === 'RECRUITER') setRecruiter(user)
      })
      .catch((reason) => {
        if (!abort.signal.aborted && reason.status !== 401) setError(reason.message)
      })
      .finally(() => {
        if (!abort.signal.aborted) setBusy(false)
      })
    return () => abort.abort()
  }, [])

  async function signIn(event) {
    event.preventDefault()
    const form = event.currentTarget
    const credentials = Object.fromEntries(new FormData(form))
    setBusy(true)
    setError('')
    try {
      const user = await request('/api/auth/login', {
        method: 'POST',
        body: JSON.stringify(credentials),
      })
      if (user.role === 'RECRUITER') setRecruiter(user)
      else setError('Sign in with a recruiter account to continue.')
    } catch (reason) {
      setError(reason.status === 401 ? 'The email or password is incorrect.' : reason.message)
    } finally {
      form.reset()
      setBusy(false)
    }
  }

  if (!recruiter) {
    return (
      <section>
        <h1>Recruiter sign-in</h1>
        {error && <p role="alert">{error}</p>}
        <form onSubmit={signIn}>
          <label>Email <input name="email" type="email" autoComplete="username" required disabled={busy} /></label>
          <label>Password <input name="password" type="password" autoComplete="current-password" required disabled={busy} /></label>
          <button disabled={busy}>{busy ? 'Checking sign-in…' : 'Sign in'}</button>
        </form>
      </section>
    )
  }

  return (
    <section>
      <nav aria-label="Recruiter workspace">
        <NavLink to="/recruiter/dashboard">Dashboard</NavLink>
        <NavLink to="/recruiter/vacancies">Manage vacancies</NavLink>
        <NavLink to="/recruiter/applicants">Review applicants</NavLink>
      </nav>
      <Outlet context={{ recruiter, sessionExpired, setApproval }} />
    </section>
  )
}
